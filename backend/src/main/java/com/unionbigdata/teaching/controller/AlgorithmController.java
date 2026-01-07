package com.unionbigdata.teaching.controller;

import com.unionbigdata.teaching.common.Result; // 导入你的 Result 类
import com.unionbigdata.teaching.entity.Algorithm;
import com.unionbigdata.teaching.service.IAlgorithmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/algorithm")
public class AlgorithmController {

    @Autowired
    private IAlgorithmService algorithmService;

    /**
     * 查询所有算法
     * 使用 Result.success(data) -> code: 200
     */
    @GetMapping("/findAll")
    public Result<List<Algorithm>> list(Algorithm algorithm) {
        List<Algorithm> list = algorithmService.selectAlgorithmList(algorithm);
        return Result.success(list);
    }

    /**
     * 添加算法 (保存元数据)
     * 使用 Result.success() -> code: 1
     */
    @PostMapping("/add")
    public Result<?> add(@ModelAttribute Algorithm algorithm) {
        int rows = algorithmService.insertAlgorithm(algorithm);
        return rows > 0 ? Result.success() : Result.error("添加失败");
    }

    /**
     * 上传并解压算法包
     */
    @PostMapping("/uploadPackage")
    public Result<?> uploadPackage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("modelName") String modelName,
            @RequestParam("modelType") String modelType
    ) {
        try {
            algorithmService.uploadAndUnzipPackage(file, modelName, modelType);
            // 操作成功，返回 code: 1
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            // 操作失败，返回 code: 404, msg: 错误信息
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    /**
     * 修改算法
     */
    @PostMapping("/update")
    public Result<?> edit(@ModelAttribute Algorithm algorithm) {
        int rows = algorithmService.updateAlgorithm(algorithm);
        return rows > 0 ? Result.success() : Result.error("修改失败");
    }

    /**
     * 删除算法
     */
    @DeleteMapping("/delete")
    public Result<?> remove(@RequestParam("algorithmId") Long algorithmId) {
        int rows = algorithmService.deleteAlgorithmById(algorithmId);
        return rows > 0 ? Result.success() : Result.error("删除失败");
    }

    @GetMapping("/getFigure")
    public Result<String> getFigure(@RequestParam("algorithmId") Long algorithmId) {
        try {
            String base64Img = algorithmService.getAlgorithmFigure(algorithmId);
            if (base64Img != null) {
                return Result.success(base64Img);
            } else {
                return Result.error("图片未找到或无法读取");
            }
        } catch (Exception e) {
            return Result.error("读取图片失败: " + e.getMessage());
        }
    }

}