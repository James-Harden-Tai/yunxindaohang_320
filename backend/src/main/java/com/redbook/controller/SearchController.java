package com.redbook.controller;

import com.redbook.dto.ApiResponse;
import com.redbook.dto.ContentDTO;
import com.redbook.service.SearchService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    
    @Autowired
    private SearchService searchService;
    
    @GetMapping
    public ApiResponse<List<ContentDTO>> search(HttpServletRequest request, @RequestParam String keyword) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            List<ContentDTO> results = searchService.search(userId, keyword);
            return ApiResponse.success(results);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/history")
    public ApiResponse<List<String>> getSearchHistory(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            List<String> history = searchService.getSearchHistory(userId);
            return ApiResponse.success(history);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/history/clear")
    public ApiResponse<Void> clearSearchHistory(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            searchService.clearSearchHistory(userId);
            return ApiResponse.success("清空成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
