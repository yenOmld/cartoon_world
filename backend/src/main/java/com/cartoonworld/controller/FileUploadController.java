package com.cartoonworld.controller;

import com.cartoonworld.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
@CrossOrigin
public class FileUploadController {

    @Value("${file.upload.image-path}")
    private String imagePath;

    /**
     * 上传图片
     */
    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 验证文件类型
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return Result.error("文件名不能为空");
            }

            String extension = "";
            int lastDotIndex = originalFilename.lastIndexOf(".");
            if (lastDotIndex > 0) {
                extension = originalFilename.substring(lastDotIndex).toLowerCase();
            }

            if (!extension.matches("\\.(jpg|jpeg|png|gif|webp|bmp)")) {
                return Result.error("只支持图片格式：jpg, jpeg, png, gif, webp, bmp");
            }

            // 创建存储目录
            Path dir = Paths.get(imagePath);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString() + extension;
            Path filePath = dir.resolve(fileName);

            // 保存文件
            file.transferTo(filePath.toFile());

            // 返回访问路径（注意：由于context-path是/api，所以路径需要包含/api）
            String url = "/api/uploads/images/" + fileName;
            return Result.success("上传成功", url);

        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}

