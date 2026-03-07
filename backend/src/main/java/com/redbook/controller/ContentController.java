package com.redbook.controller;

import com.redbook.dto.ApiResponse;
import com.redbook.dto.ContentDTO;
import com.redbook.dto.ContentPublishRequest;
import com.redbook.entity.Content;
import com.redbook.service.ContentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/content")
public class ContentController {
    
    @Autowired
    private ContentService contentService;
    
    @GetMapping("/recommend")
    public ApiResponse<List<ContentDTO>> getRecommend(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            List<ContentDTO> contents = contentService.getRandomRecommend(userId);
            return ApiResponse.success(contents);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/paged")
    public ApiResponse<Map<String, Object>> getPagedRecommend(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            Map<String, Object> result = contentService.getPagedRecommend(userId, page, size);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/category/{category}")
    public ApiResponse<Map<String, Object>> getByCategory(
            HttpServletRequest request,
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            Map<String, Object> result = contentService.getPagedByCategory(category, userId, page, size);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/publish")
    public ApiResponse<Content> publish(HttpServletRequest request, @RequestBody ContentPublishRequest publishRequest) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            Content content = contentService.publish(userId, publishRequest);
            return ApiResponse.success("发布成功", content);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/my")
    public ApiResponse<List<ContentDTO>> getMyContents(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            List<ContentDTO> contents = contentService.getMyContents(userId);
            return ApiResponse.success(contents);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/{contentId}")
    public ApiResponse<ContentDTO> getContent(HttpServletRequest request, @PathVariable Long contentId) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            ContentDTO content = contentService.getContentById(contentId, userId);
            return ApiResponse.success(content);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/delete/{contentId}")
    public ApiResponse<Void> deleteContent(HttpServletRequest request, @PathVariable Long contentId) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            contentService.deleteContent(userId, contentId);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PutMapping("/update/{contentId}")
    public ApiResponse<ContentDTO> updateContent(HttpServletRequest request, @PathVariable Long contentId, @RequestBody ContentPublishRequest publishRequest) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            Content content = contentService.updateContent(userId, contentId, publishRequest);
            ContentDTO dto = contentService.getContentById(contentId, userId);
            return ApiResponse.success("修改成功", dto);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error(e.getMessage());
        }
    }
}
