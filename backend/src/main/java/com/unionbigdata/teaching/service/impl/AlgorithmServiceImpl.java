package com.unionbigdata.teaching.service.impl;

import com.unionbigdata.teaching.mapper.AlgorithmMapper;
import com.unionbigdata.teaching.service.IAlgorithmService;
import com.unionbigdata.teaching.entity.Algorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.Base64;
@Service
public class AlgorithmServiceImpl implements IAlgorithmService {

    @Autowired
    private AlgorithmMapper algorithmMapper;

    @Override
    public List<Algorithm> selectAlgorithmList(Algorithm algorithm) {
        return algorithmMapper.selectAlgorithmList(algorithm);
    }

    @Override
    public int insertAlgorithm(Algorithm algorithm) {
        algorithm.setCreatedTime(new Timestamp(System.currentTimeMillis()));
        return algorithmMapper.insertAlgorithm(algorithm);
    }

    @Override
    public int updateAlgorithm(Algorithm algorithm) {
        // 1. 查出旧数据 (为了获取旧的文件路径)
        Algorithm oldAlgorithm = algorithmMapper.selectAlgorithmById(algorithm.getAlgorithmId());

        if (oldAlgorithm == null) {
            return 0; // 数据不存在
        }

        String oldName = oldAlgorithm.getAlgorithmName();
        String oldType = oldAlgorithm.getAlgorithmType();

        String newName = algorithm.getAlgorithmName();
        String newType = algorithm.getAlgorithmType();

        // 2. 判断是否需要移动文件夹 (如果名称变了，或者类型变了，路径都会变)
        // 注意：这里要做空值校验，防止 NullPointerException
        boolean nameChanged = newName != null && !newName.equals(oldName);
        boolean typeChanged = newType != null && !newType.equals(oldType);

        if (nameChanged || typeChanged) {
            // 计算旧路径和新路径
            String oldPath = getAlgorithmFolderPath(oldName, oldType);
            String newPath = getAlgorithmFolderPath(newName, newType);

            File oldDir = new File(oldPath);
            File newDir = new File(newPath);

            // 3. 执行移动操作
            if (oldDir.exists()) {
                // 确保新路径的父级目录存在 (比如从 annotation 移到 denoising，denoising 目录可能还不存在)
                if (!newDir.getParentFile().exists()) {
                    newDir.getParentFile().mkdirs();
                }

                // 移动/重命名
                boolean success = oldDir.renameTo(newDir);

                if (success) {
                    System.out.println("【文件夹迁移成功】从: " + oldPath + " -> 移动到: " + newPath);
                } else {
                    // 如果 renameTo 失败 (通常是因为跨磁盘分区，或者文件被占用)
                    // 这里可以抛出异常回滚事务，或者打印错误日志
                    System.err.println("【文件夹迁移失败】请检查文件是否被占用");
                    // 抛出运行时异常，阻止数据库更新，保持一致性
                    throw new RuntimeException("修改失败：无法移动算法文件目录");
                }
            }
        }

        // 4. 更新数据库
        return algorithmMapper.updateAlgorithm(algorithm);
    }

    @Override
    public int deleteAlgorithmById(Long algorithmId) {
        // 1. 先查询出算法信息，获取名称和类型
        Algorithm algorithm = algorithmMapper.selectAlgorithmById(algorithmId);

        if (algorithm != null) {
            // 2. 计算文件夹路径
            String folderPath = getAlgorithmFolderPath(algorithm.getAlgorithmName(), algorithm.getAlgorithmType());
            File folder = new File(folderPath);

            // 3. 如果文件夹存在，递归删除
            if (folder.exists()) {
                boolean deleted = deleteDirectory(folder);
                if (deleted) {
                    System.out.println("【删除成功】文件夹已删除: " + folderPath);
                } else {
                    System.err.println("【删除失败】无法完全删除文件夹: " + folderPath);
                }
            }
        }

        // 4. 删除数据库记录
        return algorithmMapper.deleteAlgorithmById(algorithmId);
    }


    @Override
    public void uploadAndUnzipPackage(MultipartFile file, String algorithmName, String algorithmType) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new Exception("File is empty");
        }

        String projectRoot = getBackendRootPath();
        System.out.println("【算法上传】定位到项目根目录: " + projectRoot);

        String subPath;
        String typeLower = algorithmType.trim().toLowerCase();

        if (typeLower.contains("single") || typeLower.contains("multi")) {
            subPath = "algorithm" + File.separator + "annotation";
        } else if (typeLower.contains("deno")) {
            subPath = "algorithm" + File.separator + "denoising";
        } else {
            subPath = "algorithm" + File.separator + "others";
        }

        String cleanName = algorithmName.trim();
        String finalPath = Paths.get(projectRoot, subPath, cleanName).toString();
        File targetDir = new File(finalPath);

        if (!targetDir.exists()) {
            boolean created = targetDir.mkdirs();
            if (!created) {
                throw new IOException("无法创建目录: " + finalPath);
            }
        }

        try {
            unzipFile(file.getInputStream(), targetDir, Charset.forName("GBK"));
        } catch (IllegalArgumentException e) {
            System.out.println("GBK解压失败，尝试UTF-8...");
            unzipFile(file.getInputStream(), targetDir, StandardCharsets.UTF_8);
        }

        System.out.println("【算法上传】解压成功至: " + finalPath);
    }

    private String getBackendRootPath() {
        String userDir = System.getProperty("user.dir");
        if (userDir.contains("backend")) {
            int index = userDir.indexOf("backend");
            return userDir.substring(0, index + "backend".length());
        }
        File current = new File(userDir);
        while (current != null) {
            if (current.getName().equalsIgnoreCase("backend")) {
                return current.getAbsolutePath();
            }
            current = current.getParentFile();
        }
        return userDir;
    }

    private void unzipFile(InputStream inputStream, File targetDir, Charset charset) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(inputStream, charset)) {
            ZipEntry zipEntry = zis.getNextEntry();
            while (zipEntry != null) {
                if (!zipEntry.getName().contains("__MACOSX")) {
                    File destFile = new File(targetDir, zipEntry.getName());
                    String destDirPath = targetDir.getCanonicalPath();
                    String destFilePath = destFile.getCanonicalPath();

                    if (!destFilePath.startsWith(destDirPath + File.separator)) {
                        throw new IOException("Zip slip detected: " + zipEntry.getName());
                    }

                    if (zipEntry.isDirectory()) {
                        destFile.mkdirs();
                    } else {
                        File parent = destFile.getParentFile();
                        if (!parent.exists()) parent.mkdirs();
                        try (FileOutputStream fos = new FileOutputStream(destFile)) {
                            byte[] buffer = new byte[1024];
                            int len;
                            while ((len = zis.read(buffer)) > 0) fos.write(buffer, 0, len);
                        }
                    }
                }
                zipEntry = zis.getNextEntry();
            }
        }
    }

    /**
     * 【新增】统一获取算法文件夹的绝对路径
     */
    private String getAlgorithmFolderPath(String name, String type) {
        String projectRoot = getBackendRootPath();
        String subPath;
        String typeLower = (type == null) ? "" : type.trim().toLowerCase();

        if (typeLower.contains("single") || typeLower.contains("multi")) {
            subPath = "algorithm" + File.separator + "annotation";
        } else if (typeLower.contains("deno")) {
            subPath = "algorithm" + File.separator + "denoising";
        } else {
            subPath = "algorithm" + File.separator + "others";
        }

        String cleanName = (name == null) ? "unknown" : name.trim();
        return Paths.get(projectRoot, subPath, cleanName).toString();
    }

    /**
     * 【新增】递归删除文件夹
     */
    private boolean deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    boolean success = deleteDirectory(child);
                    if (!success) return false;
                }
            }
        }
        // 删除空文件夹或文件
        return dir.delete();
    }

    @Override
    public String getAlgorithmFigure(Long algorithmId) {
        // 1. 查询算法信息
        Algorithm algorithm = algorithmMapper.selectAlgorithmById(algorithmId);

        if (algorithm == null || algorithm.getFigurePath() == null) {
            return null;
        }

        // 2. 拼接文件路径
        // 逻辑：backend/algorithm/{type}/{name}/figs/{figureName}
        String projectRoot = getBackendRootPath(); // 复用之前的获取根目录方法
        String subPath;
        String typeLower = algorithm.getAlgorithmType().trim().toLowerCase();

        if (typeLower.contains("single") || typeLower.contains("multi")) {
            subPath = "algorithm" + File.separator + "annotation";
        } else if (typeLower.contains("deno")) {
            subPath = "algorithm" + File.separator + "denoising";
        } else {
            subPath = "algorithm" + File.separator + "others";
        }

        String algoName = algorithm.getAlgorithmName().trim();
        String figName = algorithm.getFigurePath().trim();

        // 【关键】路径拼接，包含 figs 目录
        String fullPath = Paths.get(projectRoot, subPath, algoName, "figs", figName).toString();
        File file = new File(fullPath);

        System.out.println(algorithmId);
        System.out.println(fullPath);

        // 3. 读取文件并转 Base64
        if (file.exists() && file.isFile()) {
            try {
                byte[] fileContent = java.nio.file.Files.readAllBytes(file.toPath());
                return java.util.Base64.getEncoder().encodeToString(fileContent);
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        } else {
            System.err.println("图片文件不存在: " + fullPath);
            return null;
        }
    }

    @Override
    public Algorithm selectAlgorithmById(Long algorithmId) {
        return algorithmMapper.selectAlgorithmById(algorithmId);
    }

}