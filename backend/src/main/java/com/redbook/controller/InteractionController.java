package com.redbook.controller;

import com.redbook.dto.ApiResponse;
import com.redbook.dto.ContentDTO;
import com.redbook.dto.InteractionRequest;
import com.redbook.entity.Interaction;
import com.redbook.service.InteractionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interaction")
public class InteractionController {
    
    @Autowired
    private InteractionService interactionService;
    
    @PostMapping("/like")
    public ApiResponse<Map<String, Object>> toggleLike(HttpServletRequest request, @RequestBody InteractionRequest interactionRequest) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            Map<String, Object> result = interactionService.toggleLike(userId, interactionRequest.getContentId());
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/collect")
    public ApiResponse<Map<String, Object>> toggleCollect(HttpServletRequest request, @RequestBody InteractionRequest interactionRequest) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            Map<String, Object> result = interactionService.toggleCollect(userId, interactionRequest.getContentId());
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/comment")
    public ApiResponse<Interaction> addComment(HttpServletRequest request, @RequestBody InteractionRequest interactionRequest) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            Interaction comment = interactionService.addComment(userId, interactionRequest.getContentId(), interactionRequest.getCommentContent());
            return ApiResponse.success("评论成功", comment);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/comments/{contentId}")
    public ApiResponse<List<Map<String, Object>>> getComments(@PathVariable Long contentId) {
        try {
            List<Map<String, Object>> comments = interactionService.getComments(contentId);
            return ApiResponse.success(comments);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/comment/{commentId}")
    public ApiResponse<Void> deleteComment(HttpServletRequest request, @PathVariable Long commentId) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            interactionService.deleteComment(userId, commentId);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/follow")
    public ApiResponse<Map<String, Object>> toggleFollow(HttpServletRequest request, @RequestBody InteractionRequest interactionRequest) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            Map<String, Object> result = interactionService.toggleFollow(userId, interactionRequest.getFollowedId());
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/following/{userId}")
    public ApiResponse<List<Map<String, Object>>> getFollowingList(@PathVariable Long userId) {
        try {
            List<Map<String, Object>> list = interactionService.getFollowingList(userId);
            return ApiResponse.success(list);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/followers/{userId}")
    public ApiResponse<List<Map<String, Object>>> getFollowerList(@PathVariable Long userId) {
        try {
            List<Map<String, Object>> list = interactionService.getFollowerList(userId);
            return ApiResponse.success(list);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/liked")
    public ApiResponse<List<ContentDTO>> getLikedContents(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            List<ContentDTO> contents = interactionService.getLikedContents(userId);
            return ApiResponse.success(contents);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/collected")
    public ApiResponse<List<ContentDTO>> getCollectedContents(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            List<ContentDTO> contents = interactionService.getCollectedContents(userId);
            return ApiResponse.success(contents);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/comment/like")
    public ApiResponse<Map<String, Object>> toggleCommentLike(HttpServletRequest request, @RequestBody InteractionRequest interactionRequest) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            Map<String, Object> result = interactionService.toggleCommentLike(userId, interactionRequest.getCommentId());
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/comment/reply")
    public ApiResponse<Interaction> replyComment(HttpServletRequest request, @RequestBody InteractionRequest interactionRequest) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            Interaction comment = interactionService.replyComment(userId, interactionRequest.getContentId(), interactionRequest.getCommentContent(), interactionRequest.getParentId());
            return ApiResponse.success("回复成功", comment);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
