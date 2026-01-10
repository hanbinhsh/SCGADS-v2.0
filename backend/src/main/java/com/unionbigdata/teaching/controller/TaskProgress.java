package com.unionbigdata.teaching.controller;

import com.unionbigdata.teaching.common.Result;
import com.unionbigdata.teaching.entity.Algorithm;
import com.unionbigdata.teaching.entity.Model;
import com.unionbigdata.teaching.entity.Task;
import com.unionbigdata.teaching.entity.TaskFiles;
import com.unionbigdata.teaching.service.*;
import com.unionbigdata.teaching.utils.SpringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.unionbigdata.teaching.controller.FileController.decryptFile;
import static com.unionbigdata.teaching.utils.FileUtils.*;

@RestController
public class TaskProgress {
    private final IModelService modelServer;

    public TaskProgress(IModelService modelServer) {
        this.modelServer = modelServer;
    }

    // 自动任务处理
    @RequestMapping("/predictProgress")
    @CrossOrigin(origins = "*")
    public Result taskProgress(@RequestParam("taskName") String taskName,
                               @RequestParam("userName") String userName) throws IOException {
        // 获取seq文件名
        IFileService filesServer = SpringUtils.getBean(IFileService.class);
        TaskFiles files = filesServer.findFilesByTaskName(taskName);
        // 获取任务
        ITaskService taskServer = SpringUtils.getBean(ITaskService.class);
        Task task = taskServer.findTaskByTaskName(taskName);
        // 获取任务所选训练模型 (预测任务)
        IModelService ModelServer = SpringUtils.getBean(IModelService.class);
        Model model = ModelServer.getModelById(task.getAlgorithmId());
        // 获取所选预训练模型 (预测任务)
        Model PretrainModel;
        if(model.getBaseModel() == -1){ // 如果模型选择了重新预训练，即base_model不为-1
            PretrainModel = model;
        }else{ // 未选择重新预训练, 预训练模型应为base_model, 这里task.getPretrainModelId()的字段应该没有使用
            PretrainModel = ModelServer.getModelById(model.getBaseModel()); // 选中的预训练模型ID
        }
        // 获取任务算法
        IAlgorithmService AlgorithmServer = SpringUtils.getBean(IAlgorithmService.class);
        Algorithm algorithm = AlgorithmServer.selectAlgorithmById(task.getAlgorithmId());
        // 获取用户ID
        IUserService UserServer = SpringUtils.getBean(IUserService.class);
        Long userId = UserServer.findUserByUserName(userName).getUserId();


        String AlgorithmName = algorithm.getAlgorithmName();
        // Python 脚本路径
        String algorithmPath = getAlgorithmLocation();
        String pythonScriptPath = algorithmPath + ((algorithm.getAlgorithmType().equals("single") || algorithm.getAlgorithmType().equals("multi")) ? "annotation" : "denoising")
                + '/' + AlgorithmName + '/';

        // 用户需要注释或训练的文件路径
        String atacPathBD   = getUploadLocation() + files.getScAtacSeqFile();
        String rnaPathBD    = getUploadLocation() + files.getScRnaSeqFile();
        // 解密文件路径
        String atacPath     = getUploadLocation() + "temp/" + files.getScAtacSeqFile();
        String rnaPath      = getUploadLocation() + "temp/" + files.getScRnaSeqFile();

        // 预测结果输出路径
        String outputPath = getResultLocation(userName, taskName);

        // 解密数据 TODO 如果开启了无需加密
        if(!atacPath.isEmpty())
            decryptFile(atacPathBD, atacPath);
        decryptFile(rnaPathBD , rnaPath);

        // 参数解析
        String parameters = task.getParameters();
        // System.out.println(parameters);

        // 约定格式：(annotation/training/denoising):(multi/single/deno)
        String labelPath = "";
        String scriptPath = "";
        String usePretrained = task.isRePretrain() ? "false" : "true";

        // 模型文件
        String checkpointPath = "";
        String pretrainPath = "";

        Long pretrainModelId = (long) -1;


        if(task.getType().split(":")[0].equals("annotation")){ // 注释任务
            /// 注意只有有预训练的算法才会存在预训练模型
            // 读取选择的预训练模型
            if(algorithm.getPretrainModel() == 1){ // 是预训练算法
                // 从选择的预训练模型找到预训练模型路径
                pretrainPath =  PretrainModel.getPretrainModelPath();
            }
            // 读取选择的训练模型
            checkpointPath = model.getModelPath();
            // 设置算法路径
            scriptPath = pythonScriptPath + algorithm.getPredictFilePath();
            // 设置标签映射，设置为训练模型的Extract Label
            labelPath = model.getExtractLabels();
        } else if(task.getType().split(":")[0].equals("training")) { // 训练
            // 仅使用算法文件
            // 重新预训练
            /// 无需格外处理
            // 不重新预训练，读取用户选择的预训练模型
            if(algorithm.getPretrainModel() == 1 && !task.isRePretrain()){
                pretrainPath =  PretrainModel.getPretrainModelPath();
                pretrainModelId = PretrainModel.getModelId();
            }
            // TODO 仅预训练
            // 设置算法路径
            scriptPath = pythonScriptPath + algorithm.getTrainFilePath();
            // 标签路径
            String labelPathBD  = getUploadLocation() + files.getTagFile();
            labelPath = getUploadLocation() + "temp/" + files.getTagFile();
            decryptFile(labelPathBD , labelPath);
        } else { // 降噪
            // TODO 降噪
        }

//        String modelName = "";
//        if(model != null){
//            modelName = model.getModelName();
//            if(model.getBaseModel()!=0){ // 有父模型则说明是用户训练的模型，使用保存的完整路径
//                modelName = ModelServer.getModelById(model.getBaseModel()).getModelName();
//            }
//        }

//        // 需要判断是否有父模型来确定调用的模型地址等信息
//        if(model != null && model.getBaseModel()!=0){ // 有父模型则说明是用户训练的模型，使用保存的完整路径
//            checkpointPath = model.getModelPath();
//            pretrainPath   = model.getPretrainModelPath();
//        }

//        if(task.getType().split(":")[0].equals("annotation")){ // 注释任务
//            // 无标签，改用模型内置标签映射
//            labelPath = pythonScriptPath + model.getExtractLabels();
//            if(model.getBaseModel()!=0){ // 有父模型则说明是用户训练的模型，使用保存的完整路径
//                labelPath = model.getExtractLabels();
//            }
//            scriptPath = pythonScriptPath + algorithm.getPredictFilePath();
//        } else if (task.getType().split(":")[0].equals("training")) { // 训练
//            // 有标签使用标签训练
//            // 需要解密标签 TODO 如果开启了无需加密
//            String labelPathBD  = getUploadLocation() + files.getTagFile();
//            labelPath = getUploadLocation() + "temp/" + files.getTagFile();
//            decryptFile(labelPathBD , labelPath);
//            scriptPath = pythonScriptPath + algorithm.getTrainFilePath();
//        } else { // 降噪
//
//        }

        List<String> command = buildCommand(scriptPath, atacPath, rnaPath, labelPath,
                                            checkpointPath, outputPath, userName, taskName, userId,
                                            task.getType(), parameters, usePretrained, pretrainPath,
                                            String.valueOf(pretrainModelId), algorithm.getAlgorithmId());

        // 启动进程
        System.out.println("任务 " + taskName + " 处理中" + task.getType());
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        Process process = processBuilder.start();

        // TODO 错误信息写入日志
        // 输出错误信息（如果有）
        BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
        String line;
        System.out.println("---- 注释任务 Python 错误输出 ----");
        while ((line = errorReader.readLine()) != null) {
            System.out.println(line);
        }

        // (设置任务为处理中->模型预测->tsne->umap->设置任务为成功)
        //                        ^^^^^^^^^^^^^
        //                Python端调用tsneUmapChartProgress
        // 以上内容在python代码中完成处理

        /// 生成图表和设置任务完成或者失败的代码在python中实现
        /// 由于预测和图表生成是顺序执行，避免重复设置任务状态

        return Result.success();
    }

    // 数据清洗任务处理

    // 模型训练任务处理

    /// 以下方法不在前端调用 ///

    @RequestMapping("/tsneUmapChartProgress")
    @CrossOrigin(origins = "*")
    public Result chartProgress(@RequestParam("type") String type,
                                @RequestParam("taskName") String taskName,
                                @RequestParam("userName") String userName,
                                @RequestParam("seq_dir") String seq_dir,
                                @RequestParam("label_dir") String label_dir,
                                @RequestParam("outputnpyPath") String outputnpyPath) throws IOException {
        // 确定是否有真实标签
        String typePrefix = type != null && type.contains(":") ? type.split(":")[0] : "";
        String hasLabels = "training".equalsIgnoreCase(typePrefix) ? "true" : "false";
        // Python 脚本路径
        String baseDir = System.getProperty("user.dir"); // 获取当前项目的根目录
        String pythonScriptPath = baseDir + "/algorithm/visualization/dimension_reduction/dimension_reduction.py";
        String outputPath = baseDir + "/temp/Result/" + userName + '/' + taskName + '/';
        // 构造 ProcessBuilder
        ProcessBuilder processBuilder = new ProcessBuilder(
                "python", pythonScriptPath,
                userName,
                taskName,
                hasLabels,
                outputnpyPath,
                outputPath,
                label_dir,
                seq_dir
        );
        // 启动进程
        Process process = processBuilder.start();
        System.out.println("生成降维图任务 " + taskName + " 处理中");
//        // 输出错误信息（如果有）
//        BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
//        String line;
//        System.out.println("---- 降维图生成任务 Python 错误输出 ----");
//        while ((line = errorReader.readLine()) != null) {
//            System.out.println(line);
//        }
        return Result.success();
    }

    // 任务处理完成
    @RequestMapping("/complete")
    @CrossOrigin(origins = "*")
    public Result<String> complete(@RequestParam String info) {
        System.out.println(info);
        return Result.success();
    }

    // TODO 删除解密文件
    public Result<String> deleteTempFiles(){
        return Result.success();
    }

    // 构造命令表
    private List<String> buildCommand(String scriptPath, String atacPath, String rnaPath, String labelPath,
                                      String checkpointPath, String outputPath, String userName, String taskName, Long user_id,
                                      String taskType, String parameters, String usePretrained, String pretrainPath, String base_model, Long algorithmId) {
        List<String> command = new ArrayList<>(Arrays.asList(
            "python", scriptPath,
            "--atac_path", atacPath,
            "--rna_path", rnaPath,
            "--label_path", labelPath,
            "--checkpoint", checkpointPath,
            "--output_path", outputPath,
            "--user_name", userName,
            "--task_name", taskName,
            "--task_type", taskType,
            "--base_model", base_model,             // 如果不预训练，选择的预训练模型ID
            "--user_id", user_id.toString(),
            "--algorithmId", algorithmId.toString()
        ));

        if ("true".equalsIgnoreCase(usePretrained)&&taskType.split(":")[0].equals("training")) { // 预训练参数
            command.add("--use_pretrained");
            if (pretrainPath != null && !pretrainPath.trim().isEmpty()) {
                command.add("--pretrain_path");
                command.add(pretrainPath);
            }
        }

        if(taskType.split(":")[0].equals("training")){ // 训练参数
            System.out.println("加入了参数：");
            System.out.println(parameters);
            command.add("--parameters");
            command.add(parameters);
        }

        if (parameters != null && !parameters.trim().isEmpty()) {
            for (String pair : parameters.split(",")) {
                String[] kv = pair.split(":", 2);
                if (kv.length == 2) {
                    String key = kv[0].trim();
                    String value = kv[1].trim();
                    if (!key.isEmpty() && !value.isEmpty()) {
                        command.add("--" + key);
                        command.add(value);
                    }
                }
            }
        }
        return command;
    }
}
