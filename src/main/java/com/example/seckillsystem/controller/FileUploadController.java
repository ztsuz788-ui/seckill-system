package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class FileUploadController {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".webp");

    /**
     * 上传商品图片
     */
    @PostMapping("/upload")
    public Result uploadImage(@RequestParam("file") MultipartFile file) {

        // 1. 检查文件是否为空
        if (file == null || file.isEmpty()) {
            return Result.fail("请选择要上传的图片");
        }

        // 2. 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            return Result.fail("图片大小不能超过5MB");
        }

        // 3. 获取文件扩展名
        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || !originalFilename.contains(".")) {
            return Result.fail("图片文件名不合法");
        }

        String extension = originalFilename.substring(
                originalFilename.lastIndexOf(".")
        ).toLowerCase();

        // 4. 检查文件扩展名
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            return Result.fail("只支持 JPG、JPEG、PNG、WEBP 格式");
        }

        // 5. 检查 Content-Type
        String contentType = file.getContentType();

        boolean validContentType =
                ("image/jpeg".equalsIgnoreCase(contentType)
                        && (".jpg".equals(extension) || ".jpeg".equals(extension)))
                        || ("image/png".equalsIgnoreCase(contentType)
                        && ".png".equals(extension))
                        || ("image/webp".equalsIgnoreCase(contentType)
                        && ".webp".equals(extension));

        if (!validContentType) {
            return Result.fail("图片文件类型不正确");
        }

        try {
            // 6. 创建上传目录
            Path uploadPath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(uploadPath);

            // 7. 使用 UUID 生成新文件名，避免重名
            String newFilename = UUID.randomUUID() + extension;

            // 8. 保存文件
            Path targetPath = uploadPath.resolve(newFilename).normalize();

            if (!targetPath.startsWith(uploadPath)) {
                return Result.fail("文件路径不合法");
            }

            file.transferTo(targetPath.toFile());

            // 9. 返回图片访问地址
            String imageUrl = "/uploads/" + newFilename;

            return Result.success(imageUrl);

        } catch (IOException e) {
            e.printStackTrace();
            return Result.fail("图片上传失败");
        }
    }
}