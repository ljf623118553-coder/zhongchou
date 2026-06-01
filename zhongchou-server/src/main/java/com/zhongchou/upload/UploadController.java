package com.zhongchou.upload;

import com.zhongchou.common.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class UploadController {

    @Value("${upload.path:/code/zhongchou/uploads}")
    private String uploadPath;

    @Value("${upload.url-prefix:/api/uploads}")
    private String urlPrefix;

    @PostMapping("/image")
    public ApiResponse<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的文件");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        String ext = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        if (!ext.matches("\\.(jpg|jpeg|png|gif|webp|bmp)$")) {
            throw new IllegalArgumentException("只支持 jpg/jpeg/png/gif/webp/bmp 格式的图片");
        }

        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

        // 确保目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件
        File dest = new File(dir, fileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new IllegalArgumentException("文件上传失败: " + e.getMessage());
        }

        // 返回可访问的URL
        String url = urlPrefix + "/" + fileName;
        return ApiResponse.success(url);
    }
}
