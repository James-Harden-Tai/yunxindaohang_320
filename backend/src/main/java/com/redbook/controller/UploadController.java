package com.redbook.controller;

import com.redbook.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {
    
    private static final Logger logger = LoggerFactory.getLogger(UploadController.class);
    
    @Value("${file.upload-path}")
    private String uploadPath;
    
    @PostMapping("/image")
    public ApiResponse<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        logger.info("开始上传图片，文件名: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());
        
        try {
            if (file.isEmpty()) {
                logger.warn("上传失败：文件为空");
                return ApiResponse.error("文件不能为空");
            }
            
            String contentType = file.getContentType();
            logger.info("文件类型: {}", contentType);
            
            if (contentType == null || !contentType.startsWith("image/")) {
                logger.warn("上传失败：文件类型不支持 - {}", contentType);
                return ApiResponse.error("只能上传图片文件");
            }
            
            if (file.getSize() > 5 * 1024 * 1024) {
                logger.warn("上传失败：文件过大 - {} bytes", file.getSize());
                return ApiResponse.error("图片大小不能超过5MB");
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;
            
            String imagePath = uploadPath + "images/";
            File dir = new File(imagePath);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                logger.info("创建目录: {}, 结果: {}", dir.getAbsolutePath(), created);
            }
            
            File destFile = new File(dir, filename);
            logger.info("保存文件到: {}", destFile.getAbsolutePath());
            
            file.transferTo(destFile.getAbsoluteFile());
            
            Map<String, String> result = new HashMap<>();
            result.put("url", "/uploads/images/" + filename);
            logger.info("上传成功: {}", result.get("url"));
            return ApiResponse.success("上传成功", result);
        } catch (IOException e) {
            logger.error("上传失败", e);
            return ApiResponse.error("上传失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("上传异常", e);
            return ApiResponse.error("上传异常: " + e.getMessage());
        }
    }
    
    @PostMapping("/video")
    public ApiResponse<Map<String, String>> uploadVideo(@RequestParam("file") MultipartFile file) {
        logger.info("开始上传视频，文件名: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());
        
        try {
            if (file.isEmpty()) {
                logger.warn("上传失败：文件为空");
                return ApiResponse.error("文件不能为空");
            }
            
            String contentType = file.getContentType();
            logger.info("文件类型: {}", contentType);
            
            if (contentType == null || !contentType.startsWith("video/")) {
                logger.warn("上传失败：文件类型不支持 - {}", contentType);
                return ApiResponse.error("只能上传视频文件");
            }
            
            if (file.getSize() > 50 * 1024 * 1024) {
                logger.warn("上传失败：文件过大 - {} bytes", file.getSize());
                return ApiResponse.error("视频大小不能超过50MB");
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".mp4";
            String filename = UUID.randomUUID().toString() + extension;
            
            String videoPath = uploadPath + "videos/";
            File dir = new File(videoPath);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                logger.info("创建目录: {}, 结果: {}", dir.getAbsolutePath(), created);
            }
            
            File destFile = new File(dir, filename);
            logger.info("保存文件到: {}", destFile.getAbsolutePath());
            
            file.transferTo(destFile.getAbsoluteFile());
            
            Map<String, String> result = new HashMap<>();
            result.put("url", "/uploads/videos/" + filename);
            logger.info("上传成功: {}", result.get("url"));
            return ApiResponse.success("上传成功", result);
        } catch (IOException e) {
            logger.error("上传失败", e);
            return ApiResponse.error("上传失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("上传异常", e);
            return ApiResponse.error("上传异常: " + e.getMessage());
        }
    }
}
