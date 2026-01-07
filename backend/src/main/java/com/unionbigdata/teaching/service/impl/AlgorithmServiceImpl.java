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
        return algorithmMapper.updateAlgorithm(algorithm);
    }

    @Override
    public int deleteAlgorithmById(Long algorithmId) {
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
}