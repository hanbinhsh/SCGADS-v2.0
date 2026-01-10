package com.unionbigdata.teaching.controller;

import com.unionbigdata.teaching.common.Result;
import com.unionbigdata.teaching.entity.EncryptionKeys;
import com.unionbigdata.teaching.entity.TaskFiles;
import com.unionbigdata.teaching.service.IFileService;
import com.unionbigdata.teaching.service.ITaskService;
import com.unionbigdata.teaching.utils.SpringUtils;
import jakarta.xml.bind.DatatypeConverter;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.apache.commons.io.FileUtils;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.ZonedDateTime;
import java.util.*;

import static com.unionbigdata.teaching.utils.FileUtils.getResultLocation;
import static com.unionbigdata.teaching.utils.FileUtils.getUploadLocation;

@RestController
public class FileController {
    @Autowired
    private IFileService filesServer;
    @Autowired
    private ITaskService taskServer;

    @PostMapping("/uploadResult")
    @CrossOrigin(origins = "*")
    public Result uploadResult(@RequestParam("file") MultipartFile file,
                               @RequestParam("taskName") String taskName,
                               @RequestParam("userName") String userName,
                               @RequestParam(value = "taskType", required = false) String taskType,
                               @RequestParam(value = "isPreTrain", required = false, defaultValue = "false") Boolean isPreTrain) throws IOException {

        String fileName = StringUtils.cleanPath(file.getOriginalFilename());

        // 验证文件名有效性
        if (fileName.contains("..")) {
            return Result.error("文件名包含非法路径序列");
        }

        // 文件类型和任务类型验证
        if (!isValidFileForTask(fileName, taskType, isPreTrain)) {
            return Result.error("文件类型与任务类型不匹配: " + fileName);
        }

        // 获取基础结果路径
        String baseResultPath = getResultLocation(userName, taskName);

        // 根据文件类型确定完整文件路径（包含子文件夹）
        String realFilePath = getOrganizedFilePath(baseResultPath, fileName);

        // 确保目录存在
        File targetFile = new File(realFilePath);
        File targetDir = targetFile.getParentFile();
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        // 文件操作
        file.transferTo(targetFile);

        // 记录上传日志
        logFileUpload(userName, taskName, fileName, taskType, isPreTrain);

        return Result.success("文件上传成功: " + fileName);
    }

    /**
     * 根据文件名确定文件应该存放的完整路径
     */
    private String getOrganizedFilePath(String baseResultPath, String fileName) {
        String lowerFileName = fileName.toLowerCase();

        // data_split 文件夹中的文件
        Set<String> dataSplitFiles = Set.of(
            "cell_types.npy", "x_atac_test.npy", "x_atac_train.npy",
            "x_rna_test.npy", "x_rna_train.npy", "y_test.npy", "y_test_str.npy",
            "y_train.npy", "y_train_str.npy"
        );

        // result 文件夹中的文件
        Set<String> resultFiles = Set.of(
            "extract_labels.csv", "pretrain_best.ckpt", "pretrainresult.txt",
            "train_best.ckpt", "trainresult.txt", "trainresult_pred.txt"
        );

        // 根目录文件（可视化相关文件）
        Set<String> rootFiles = Set.of(
            "config_tsne.js", "config_umap.js", "data_tsne.js", "data_umap.js",
            "label_pred_tsne.js", "label_pred_umap.js", "label_tsne.js", "label_umap.js",
            "output.npy"
        );

        // 确保baseResultPath以分隔符结尾
        if (!baseResultPath.endsWith(File.separator)) {
            baseResultPath += File.separator;
        }

        if (dataSplitFiles.contains(lowerFileName)) {
            return baseResultPath + "data_split" + File.separator + fileName;
        } else if (resultFiles.contains(lowerFileName)) {
            return baseResultPath + "result" + File.separator + fileName;
        } else if (rootFiles.contains(lowerFileName)) {
            return baseResultPath + fileName;
        } else {
            // 默认放在根目录
            return baseResultPath + fileName;
        }
    }

    private void logFileUpload(String userName, String taskName, String fileName, String taskType, Boolean isPreTrain) {
        // TODO 记录到数据库
        System.out.printf("File uploaded - User: %s, Task: %s, File: %s, Type: %s, PreTrain: %s%n",
                userName, taskName, fileName, taskType, isPreTrain);
    }

    private boolean isValidFileForTask(String fileName, String taskType, Boolean isPreTrain) {
        if (fileName == null || taskType == null) {
            return true; // 如果没有提供类型信息，跳过验证
        }

        String lowerFileName = fileName.toLowerCase();

        // 通用可视化文件
        Set<String> visualizationFiles = Set.of(
            "config_tsne.js", "config_umap.js", "data_tsne.js", "data_umap.js",
            "label_pred_tsne.js", "label_pred_umap.js", "label_tsne.js", "label_umap.js",
            "output.npy"
        );

        // 注释任务文件
        Set<String> annotationFiles = Set.of(
            "data_tsne.js", "data_umap.js", "config_tsne.js", "config_umap.js",
            "label_pred_tsne.js", "label_pred_umap.js", "output.npy"
        );

        // 训练任务基础文件
        Set<String> trainingBaseFiles = Set.of(
            "extract_labels.csv", "train_best.ckpt", "trainresult.txt", "trainresult_pred.txt"
        );

        // 预训练专有文件
        Set<String> pretrainFiles = Set.of(
            "pretrain_best.ckpt", "pretrainresult.txt"
        );

        // data_split 文件夹中的可选文件
        Set<String> dataSplitFiles = Set.of(
            "cell_types.npy", "x_atac_test.npy", "x_atac_train.npy",
            "x_rna_test.npy", "x_rna_train.npy", "y_test.npy", "y_test_str.npy",
            "y_train.npy", "y_train_str.npy"
        );

        switch (taskType.toLowerCase()) {
            case "annotation":
                return annotationFiles.contains(lowerFileName);

            case "training":
                Set<String> validTrainingFiles = new HashSet<>();
                validTrainingFiles.addAll(trainingBaseFiles);
                validTrainingFiles.addAll(visualizationFiles);
                validTrainingFiles.addAll(dataSplitFiles);

                if (isPreTrain != null && isPreTrain) {
                    validTrainingFiles.addAll(pretrainFiles);
                }

                return validTrainingFiles.contains(lowerFileName);

            default:
                return true; // 未知任务类型，允许所有文件
        }
    }

    @RequestMapping("/downloadResult")
    @CrossOrigin(origins = "*")  // 跨域
    public ResponseEntity<byte[]> downloadResult(@RequestParam("taskName") String taskName,
                                                 @RequestParam("type") String type,
                                                 @RequestParam("userName") String userName) throws IOException {
        userName = taskServer.findUserNameByTaskName(taskName);
        // 调用业务层接口的方法
        //Scmoannoresult result = filesServer.findResultByTaskName(taskName);
        ResponseEntity.BodyBuilder builder = ResponseEntity.ok();  // 设置响应对象为二进制流
        builder.contentType(MediaType.APPLICATION_OCTET_STREAM);
        String fileName = URLEncoder.encode(taskName,"UTF-8");  // 设置下载的文件名
        builder.header("Access-Control-Expose-Headers", "Content-Disposition");
        builder.header("Content-Disposition", "attachment;filename*=UTF-8''" + fileName);
        builder.header("Accept-Ranges", "bytes");

        String filePaths = getResultLocation(userName, taskName)+ type + ".js";
        File dFile = new File(filePaths);
        return builder.body(FileUtils.readFileToByteArray(dFile));
    }

    @RequestMapping("/downloadTrainResult")
    @CrossOrigin(origins = "*")  // 跨域
    public ResponseEntity<byte[]> downloadTrainResult(@RequestParam("taskName") String taskName,
                                                      @RequestParam("type") String type,
                                                      @RequestParam("userName") String userName) throws IOException {
        userName = taskServer.findUserNameByTaskName(taskName);
        // 调用业务层接口的方法
        //Scmoannoresult result = filesServer.findResultByTaskName(taskName);
        ResponseEntity.BodyBuilder builder = ResponseEntity.ok();  // 设置响应对象为二进制流
        builder.contentType(MediaType.APPLICATION_OCTET_STREAM);
        String fileName = URLEncoder.encode(taskName,"UTF-8");  // 设置下载的文件名
        builder.header("Access-Control-Expose-Headers", "Content-Disposition");
        builder.header("Content-Disposition", "attachment;filename*=UTF-8''" + fileName);
        builder.header("Accept-Ranges", "bytes");

        String filePaths = getResultLocation(userName, taskName) + "result/" + type + ".txt";
        File dFile = new File(filePaths);
        return builder.body(FileUtils.readFileToByteArray(dFile));
    }

    /**
     * 上传单个任务文件（物理上传）
     * 只有当 checkAndLinkFile 返回“不存在”时，前端才会调用此接口。
     */
    @PostMapping("/uploadOneFile")
    @CrossOrigin(origins = "*")
    public Result uploadOneFile(@RequestParam("file") MultipartFile file,
                                @RequestParam("taskName") String taskName,
                                @RequestParam("fileType") String fileType,
                                @RequestParam("hash") String hash) throws IOException {

        // --- 双重检查 (可选，为了健壮性) ---
        // 再次检查 Hash，防止并发上传时重复写入
        String existingFileName = filesServer.findFileByHash(hash);
        if (existingFileName != null) {
            System.out.println("【物理上传】发现文件实际上已存在（并发上传或重试），转为秒传逻辑: " + existingFileName);
            filesServer.updateFileHashNum(existingFileName, 1);
            if (Objects.equals(fileType, "scRNASeqFile")) filesServer.updateFiles1(existingFileName, taskName);
            else if (Objects.equals(fileType, "scATACSeqFile")) filesServer.updateFiles2(existingFileName, taskName);
            else if (Objects.equals(fileType, "tagFile")) filesServer.updateFiles3(existingFileName, taskName);
            return Result.success("秒传成功");
        }
        // ----------------------------------

        // ============ 新文件保存逻辑 ============
        String fileName = file.getOriginalFilename();
        String contentType = file.getContentType();
        // String name = file.getName();
        // System.out.println(name + " " + fileName + " " + contentType);

        // 生成唯一文件名
        String randomFileName = UUID.randomUUID().toString();
        int suffixIndex = fileName.lastIndexOf(".");
        if (suffixIndex > 0) {
            randomFileName = randomFileName + fileName.substring(suffixIndex);
        }
        String realFilePath = getUploadLocation() + randomFileName;

        // 1. 记录 Hash 和新文件名
        filesServer.insertFileHash(hash, randomFileName);

        // 2. 关联任务文件
        if (Objects.equals(fileType, "scRNASeqFile")) {
            filesServer.updateFiles1(randomFileName, taskName);
        } else if (Objects.equals(fileType, "scATACSeqFile")) {
            filesServer.updateFiles2(randomFileName, taskName);
        } else if (Objects.equals(fileType, "tagFile")) {
            filesServer.updateFiles3(randomFileName, taskName);
        }

        // 3. 物理写入磁盘
        File dest = new File(realFilePath);
        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }
        file.transferTo(dest);

        return Result.success("上传成功");
    }

    @PostMapping("/getEncryptionKeys")
    @CrossOrigin(origins = "*")
    public ResponseEntity<?> getEncryptionKeys() {
        // 从数据库中获取密钥和IV
        EncryptionKeys encryptionKeys = filesServer.getEncryptionKeys(1);

        // 直接返回Hex字符串
        Map<String, String> keys = new HashMap<>();

        keys.put("aesKeyHex", encryptionKeys.getAesKey()); // 示例: "a3e4f5d6789c12b4567890abcdef1234"
        keys.put("ivHex", encryptionKeys.getIv());         // 示例: "112233445566778899aabbcc"

        return ResponseEntity.ok(keys);
    }

    @PostMapping("/fileHash")
    @CrossOrigin(origins = "*")
    public Result fileHash(@RequestBody Map<String, String> map) throws IOException {
        String fileName = filesServer.findFileByHash(map.get("hash"));
        if (fileName != null) {
            filesServer.updateFileHashNum(fileName, 1);
            if(Objects.equals(map.get("fileType"), "scRNASeqFile")){
                filesServer.updateFiles1(fileName, map.get("taskName"));
            }
            else if(Objects.equals(map.get("fileType"), "scATACSeqFile")){
                filesServer.updateFiles2(fileName, map.get("taskName"));
            }
            else if(Objects.equals(map.get("fileType"), "tagFile")){
                filesServer.updateFiles3(fileName, map.get("taskName"));
            }
            return Result.error("文件已存在");
        }
        return Result.success();
    }

    @RequestMapping("/insertFile")
    @CrossOrigin(origins = "*")
    public Result insertFile(@RequestBody Map<String,String> map) {
        TaskFiles files = new TaskFiles();
        files.setTaskName(map.get("taskName"));
        filesServer.insertFiles(files);
        return Result.success();
    }

    @GetMapping("/downloadTask")
    @CrossOrigin(origins = "*")
    public ResponseEntity<byte[]> downloadTask(@RequestParam("taskName") String taskName) throws Exception {
        String userName = taskServer.findUserNameByTaskName(taskName);
        // 获取文件存储路径
        String baseDir = getResultLocation(userName, taskName);
        Path basePath = Paths.get(baseDir).normalize(); // 规范化路径，防止路径遍历
        // 检查目标目录是否存在
        // 检查目录是否存在
        if (!Files.exists(basePath)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("目录不存在".getBytes(StandardCharsets.UTF_8));
        }

        // 创建内存ZIP
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipArchiveOutputStream zaos = new ZipArchiveOutputStream(baos)) {
            // 递归处理目录
            Files.walk(basePath)
                    .filter(path -> !path.equals(basePath)) // 排除根目录本身
                    .forEach(path -> {
                        try {
                            // 计算相对路径（用于ZIP中的条目名称）
                            String relativePath = basePath.relativize(path).toString();

                            if (Files.isDirectory(path)) {
                                // 处理目录
                                zaos.putArchiveEntry(new ZipArchiveEntry(relativePath + "/"));
                                zaos.closeArchiveEntry();
                            } else {
                                // 如果是文件，读取并添加到ZIP
                                ZipArchiveEntry entry = new ZipArchiveEntry(relativePath);
                                zaos.putArchiveEntry(entry);
                                zaos.write(Files.readAllBytes(path));
                                zaos.closeArchiveEntry();
                            }
                        } catch (Exception e) {
                            throw new RuntimeException("处理文件失败: " + path, e);
                        }
                    });
            zaos.finish();
            // 返回ZIP文件
            return ResponseEntity.ok()
                    .header("Content-Type", "application/zip")
                    .header("Content-Disposition",
                            "attachment; filename=\"" + URLEncoder.encode(taskName, "UTF-8") + ".zip\"")
                    .body(baos.toByteArray());

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(("文件打包失败: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }

    @GetMapping("/download")
    @CrossOrigin(origins = "*")
    public ResponseEntity<byte[]> download(@RequestParam String taskName) throws Exception {
        // 1. 验证任务文件是否存在
        TaskFiles fileRecord = filesServer.findFileByTaskName(taskName);
        if (fileRecord == null) {
            return ResponseEntity.notFound().build();
        }
        // 2. 构建安全文件路径（与上传逻辑一致）
        String baseDir = getUploadLocation(); // 使用相同的路径获取方法
        String[] storedFileNames = {
                fileRecord.getScRnaSeqFile(),
                fileRecord.getScAtacSeqFile(),
                fileRecord.getTagFile()
        };

        // 3. 获取加密密钥（Hex格式直接转换）
        EncryptionKeys keys = filesServer.getEncryptionKeys(1);
        byte[] aesKey = DatatypeConverter.parseHexBinary(keys.getAesKey());  // Hex转字节
        byte[] iv = DatatypeConverter.parseHexBinary(keys.getIv());          // Hex转字节
        // 调试输出（可选）
//        System.out.println("解密密钥(Hex): " + keys.getAesKey());
//        System.out.println("解密IV(Hex): " + keys.getIv());

        // 4. 创建内存ZIP
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipArchiveOutputStream zaos = new ZipArchiveOutputStream(baos)) {

            for (String storedName : storedFileNames) {
                Path filePath = Paths.get(baseDir, storedName);////
                // 读取加密文件（与上传时存储的格式完全一致）
                byte[] encrypted = Files.readAllBytes(filePath);
                // 解密（使用前端相同的算法参数）
                byte[] decrypted = decrypt(encrypted, aesKey, iv);
                // 恢复原始文件名逻辑（与上传时一致）
                String originalFileName = storedName.contains(".") ?
                        storedName.substring(0, storedName.lastIndexOf('.')) +
                                filePath.getFileName().toString().substring(filePath.getFileName().toString().lastIndexOf('.')) :
                        storedName;
                // 写入ZIP（保持原始文件名）
                ZipArchiveEntry entry = new ZipArchiveEntry(originalFileName);
                zaos.putArchiveEntry(entry);
                zaos.write(decrypted);
                zaos.closeArchiveEntry();
            }
            zaos.finish();
            // 5. 返回标准ZIP响应
            return ResponseEntity.ok()
                    .header("Content-Type", "application/zip")
                    .header("Content-Disposition", "attachment; filename=" + taskName + ".zip")
                    .body(baos.toByteArray());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(("下载失败: " + e.getMessage()).getBytes());
        }
    }

    // 解密方法
    private static byte[] decrypt(byte[] encryptedData, byte[] key, byte[] iv) throws Exception {
        // 密钥必须为16/24/32字节
        if (key.length != 16 && key.length != 24 && key.length != 32) {
            throw new IllegalArgumentException(
                    "无效的AES密钥长度: " + key.length + "字节 (需16/24/32字节)\n" +
                            "实际密钥: " + bytesToHex(key)
            );
        }
        // IV必须为12字节（GCM标准）
        if (iv.length != 12) {
            throw new IllegalArgumentException(
                    "无效的IV长度: " + iv.length + "字节 (需12字节)\n" +
                            "实际IV: " + bytesToHex(iv)
            );
        }
        // 调试输出
//        System.out.println("输入数据长度: " + encryptedData.length + " bytes");
//        System.out.println("[解密输入] 密钥: " + bytesToHex(key));
//        System.out.println("[解密输入] IV: " + bytesToHex(iv));
//        System.out.println("[解密输入] 数据头: " + bytesToHex(Arrays.copyOfRange(encryptedData, 0, Math.min(16, encryptedData.length))));
        try {
            // ...原有解密逻辑...
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE,
                    new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(128, iv));

            byte[] decrypted = cipher.doFinal(encryptedData);

            // 4. 验证解密结果
            System.out.println("[解密成功] 输出长度: " + decrypted.length + " bytes");
            if (decrypted.length > 0) {
                System.out.println("[解密成功] 数据头: " + bytesToHex(Arrays.copyOfRange(decrypted, 0, Math.min(16, decrypted.length))));
            }



            return decrypted;
        } catch (AEADBadTagException e) {
            System.err.println("[解密失败] 认证标签不匹配：" + e.getMessage());
            throw new SecurityException("解密失败：密钥/IV不正确或数据被篡改", e);
        } catch (Exception e) {
            System.err.println("[解密失败] 其他错误：" + e.getClass().getSimpleName() + ": " + e.getMessage());
            throw e;
        }
    }
    // 辅助方法：字节数组转Hex
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }



    /**
     * 解密加密文件并保存为新文件
     *
     * @param encryptedFilePath 加密文件路径（绝对路径）
     * @param decryptedFilePath 解密后文件保存路径（绝对路径）
     */

    public static void decryptFile(String encryptedFilePath, String decryptedFilePath) {
        try {
            IFileService filesServer = SpringUtils.getBean(IFileService.class);
            // 检查解密目录是否存在，不存在则创建
            File decryptedFile = new File(decryptedFilePath);
            File parentDir = decryptedFile.getParentFile();
            if (!parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created) {
                    System.err.println("无法创建目录: " + parentDir.getAbsolutePath());
                    return;
                }
            }


            // 读取加密文件内容
            byte[] encryptedData = Files.readAllBytes(Paths.get(encryptedFilePath));


            EncryptionKeys keys = filesServer.getEncryptionKeys(1);
            byte[] aesKey = DatatypeConverter.parseHexBinary(keys.getAesKey());  // Hex转字节
            byte[] iv = DatatypeConverter.parseHexBinary(keys.getIv());          // Hex转字节



            // 执行解密操作
            byte[] decryptedData = decrypt(encryptedData, aesKey, iv);


            // 写入解密后的数据到文件
            Files.write(Paths.get(decryptedFilePath), decryptedData);
        } catch (Exception e) {
            System.err.println("解密文件失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 秒传预检查接口
     * 前端计算Hash后调用此接口。
     * 如果文件已存在：后端增加引用计数，关联任务，返回成功（前端跳过上传）。
     * 如果文件不存在：返回错误或特定状态码（前端继续加密上传）。
     */
    @PostMapping("/checkAndLinkFile")
    @CrossOrigin(origins = "*")
    public Result checkAndLinkFile(@RequestParam("taskName") String taskName,
                                   @RequestParam("fileType") String fileType,
                                   @RequestParam("hash") String hash) {

        // 1. 检查 Hash 是否存在
        String existingFileName = filesServer.findFileByHash(hash);

        if (existingFileName != null) {
            // ============ 文件已存在 (执行秒传逻辑) ============
            System.out.println("【秒传预检】Hash命中: " + hash + " -> " + existingFileName);

            // 2. 增加引用计数 (+1)
            filesServer.updateFileHashNum(existingFileName, 1);

            // 3. 关联到当前任务
            if (Objects.equals(fileType, "scRNASeqFile")) {
                filesServer.updateFiles1(existingFileName, taskName);
            } else if (Objects.equals(fileType, "scATACSeqFile")) {
                filesServer.updateFiles2(existingFileName, taskName);
            } else if (Objects.equals(fileType, "tagFile")) {
                filesServer.updateFiles3(existingFileName, taskName);
            }

            // 返回成功 (code=200)，告诉前端文件已存在，无需上传
            return Result.success("秒传成功");
        } else {
            // ============ 文件不存在 ============
            // 返回失败 (code=404 或其他)，告诉前端需要上传文件
            return Result.error("文件不存在，请上传");
        }
    }

}
