package com.redbook.service;

import com.redbook.dto.ContentDTO;
import com.redbook.dto.InteractionRequest;
import com.redbook.entity.CommentLike;
import com.redbook.entity.Content;
import com.redbook.entity.Follow;
import com.redbook.entity.Interaction;
import com.redbook.entity.User;
import com.redbook.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InteractionService {
    @Autowired
    private InteractionRepository interactionRepository;
    
    @Autowired
    private ContentRepository contentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FollowRepository followRepository;
    
    @Autowired
    private CommentLikeRepository commentLikeRepository;
    
    @Transactional
    public Map<String, Object> toggleLike(Long userId, Long contentId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("内容不存在"));
        
        Optional<Interaction> existing = interactionRepository
                .findByUserIdAndContentIdAndInterType(userId, contentId, 1);
        
        Map<String, Object> result = new HashMap<>();
        
        if (existing.isPresent()) {
            interactionRepository.delete(existing.get());
            content.setLikeCount(content.getLikeCount() - 1);
            result.put("isLiked", false);
        } else {
            Interaction interaction = new Interaction();
            interaction.setUserId(userId);
            interaction.setContentId(contentId);
            interaction.setInterType(1);
            interactionRepository.save(interaction);
            content.setLikeCount(content.getLikeCount() + 1);
            result.put("isLiked", true);
        }
        
        contentRepository.save(content);
        result.put("likeCount", content.getLikeCount());
        
        return result;
    }
    
    @Transactional
    public Map<String, Object> toggleCollect(Long userId, Long contentId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("内容不存在"));
        
        Optional<Interaction> existing = interactionRepository
                .findByUserIdAndContentIdAndInterType(userId, contentId, 2);
        
        Map<String, Object> result = new HashMap<>();
        
        if (existing.isPresent()) {
            interactionRepository.delete(existing.get());
            content.setCollectCount(content.getCollectCount() - 1);
            result.put("isCollected", false);
        } else {
            Interaction interaction = new Interaction();
            interaction.setUserId(userId);
            interaction.setContentId(contentId);
            interaction.setInterType(2);
            interactionRepository.save(interaction);
            content.setCollectCount(content.getCollectCount() + 1);
            result.put("isCollected", true);
        }
        
        contentRepository.save(content);
        result.put("collectCount", content.getCollectCount());
        
        return result;
    }
    
    @Transactional
    public Interaction addComment(Long userId, Long contentId, String commentContent) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("内容不存在"));
        
        Interaction comment = new Interaction();
        comment.setUserId(userId);
        comment.setContentId(contentId);
        comment.setInterType(3);
        comment.setCommentContent(commentContent);
        
        Interaction saved = interactionRepository.save(comment);
        
        content.setCommentCount(content.getCommentCount() + 1);
        contentRepository.save(content);
        
        return saved;
    }
    
    public List<Map<String, Object>> getComments(Long contentId) {
        List<Interaction> comments = interactionRepository.findByContentIdAndInterType(contentId, 3);
        
        return comments.stream().map(comment -> {
            Map<String, Object> map = new HashMap<>();
            map.put("interId", comment.getInterId());
            map.put("contentId", comment.getContentId());
            map.put("commentContent", comment.getCommentContent());
            map.put("createTime", comment.getCreateTime());
            map.put("likeCount", comment.getLikeCount() != null ? comment.getLikeCount() : 0);
            map.put("parentId", comment.getParentId());
            
            userRepository.findById(comment.getUserId()).ifPresent(user -> {
                map.put("userId", user.getUserId());
                map.put("nickname", user.getNickname());
                map.put("avatar", user.getAvatar());
            });
            
            return map;
        }).collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        Interaction comment = interactionRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除");
        }
        
        Content content = contentRepository.findById(comment.getContentId())
                .orElseThrow(() -> new RuntimeException("内容不存在"));
        
        content.setCommentCount(content.getCommentCount() - 1);
        contentRepository.save(content);
        
        interactionRepository.delete(comment);
    }
    
    @Transactional
    public Map<String, Object> toggleFollow(Long userId, Long followedId) {
        if (userId.equals(followedId)) {
            throw new RuntimeException("不能关注自己");
        }
        
        User followedUser = userRepository.findById(followedId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Optional<Follow> existing = followRepository.findByUserIdAndFollowedId(userId, followedId);
        
        Map<String, Object> result = new HashMap<>();
        
        if (existing.isPresent()) {
            Follow follow = existing.get();
            if (follow.getStatus() == 0) {
                follow.setStatus(1);
                result.put("isFollowing", false);
            } else {
                follow.setStatus(0);
                result.put("isFollowing", true);
            }
            followRepository.save(follow);
        } else {
            Follow follow = new Follow();
            follow.setUserId(userId);
            follow.setFollowedId(followedId);
            follow.setStatus(0);
            followRepository.save(follow);
            result.put("isFollowing", true);
        }
        
        return result;
    }
    
    public boolean isFollowing(Long userId, Long followedId) {
        return followRepository.existsByUserIdAndFollowedIdAndStatus(userId, followedId, 0);
    }
    
    public List<Map<String, Object>> getFollowingList(Long userId) {
        List<Follow> follows = followRepository.findByUserIdAndStatus(userId, 0);
        
        return follows.stream().map(follow -> {
            Map<String, Object> map = new HashMap<>();
            userRepository.findById(follow.getFollowedId()).ifPresent(user -> {
                map.put("userId", user.getUserId());
                map.put("nickname", user.getNickname());
                map.put("avatar", user.getAvatar());
                map.put("intro", user.getIntro());
            });
            return map;
        }).collect(Collectors.toList());
    }
    
    public List<Map<String, Object>> getFollowerList(Long userId) {
        List<Follow> follows = followRepository.findByFollowedIdAndStatus(userId, 0);
        
        return follows.stream().map(follow -> {
            Map<String, Object> map = new HashMap<>();
            userRepository.findById(follow.getUserId()).ifPresent(user -> {
                map.put("userId", user.getUserId());
                map.put("nickname", user.getNickname());
                map.put("avatar", user.getAvatar());
                map.put("intro", user.getIntro());
            });
            return map;
        }).collect(Collectors.toList());
    }
    
    public List<ContentDTO> getLikedContents(Long userId) {
        List<Interaction> likes = interactionRepository.findByUserIdAndInterType(userId, 1);
        
        return likes.stream().map(like -> {
            Content content = contentRepository.findById(like.getContentId())
                    .orElse(null);
            if (content != null && content.getStatus() == 0) {
                ContentDTO dto = new ContentDTO();
                dto.setContentId(content.getContentId());
                dto.setTitle(content.getTitle());
                dto.setCoverUrl(content.getCoverUrl());
                dto.setLikeCount(content.getLikeCount());
                dto.setCollectCount(content.getCollectCount());
                dto.setCommentCount(content.getCommentCount());
                dto.setContentType(content.getContentType());
                dto.setCreateTime(content.getCreateTime().toString());
                
                userRepository.findById(content.getUserId()).ifPresent(user -> {
                    dto.setNickname(user.getNickname());
                    dto.setAvatar(user.getAvatar());
                });
                
                dto.setIsLiked(true);
                dto.setIsCollected(false);
                
                return dto;
            }
            return null;
        }).filter(dto -> dto != null).collect(Collectors.toList());
    }
    
    public List<ContentDTO> getCollectedContents(Long userId) {
        List<Interaction> collects = interactionRepository.findByUserIdAndInterType(userId, 2);
        
        return collects.stream().map(collect -> {
            Content content = contentRepository.findById(collect.getContentId())
                    .orElse(null);
            if (content != null && content.getStatus() == 0) {
                ContentDTO dto = new ContentDTO();
                dto.setContentId(content.getContentId());
                dto.setTitle(content.getTitle());
                dto.setCoverUrl(content.getCoverUrl());
                dto.setLikeCount(content.getLikeCount());
                dto.setCollectCount(content.getCollectCount());
                dto.setCommentCount(content.getCommentCount());
                dto.setContentType(content.getContentType());
                dto.setCreateTime(content.getCreateTime().toString());
                
                userRepository.findById(content.getUserId()).ifPresent(user -> {
                    dto.setNickname(user.getNickname());
                    dto.setAvatar(user.getAvatar());
                });
                
                dto.setIsLiked(false);
                dto.setIsCollected(true);
                
                return dto;
            }
            return null;
        }).filter(dto -> dto != null).collect(Collectors.toList());
    }
    
    @Transactional
    public Map<String, Object> toggleCommentLike(Long userId, Long commentId) {
        Interaction comment = interactionRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        
        Optional<CommentLike> existing = commentLikeRepository.findByUserIdAndCommentId(userId, commentId);
        
        Map<String, Object> result = new HashMap<>();
        
        if (existing.isPresent()) {
            commentLikeRepository.delete(existing.get());
            comment.setLikeCount(comment.getLikeCount() - 1);
            result.put("isLiked", false);
        } else {
            CommentLike like = new CommentLike();
            like.setUserId(userId);
            like.setCommentId(commentId);
            commentLikeRepository.save(like);
            comment.setLikeCount(comment.getLikeCount() + 1);
            result.put("isLiked", true);
        }
        
        interactionRepository.save(comment);
        result.put("likeCount", comment.getLikeCount());
        
        return result;
    }
    
    @Transactional
    public Interaction replyComment(Long userId, Long contentId, String commentContent, Long parentId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("内容不存在"));
        
        Interaction comment = new Interaction();
        comment.setUserId(userId);
        comment.setContentId(contentId);
        comment.setInterType(3);
        comment.setCommentContent(commentContent);
        comment.setParentId(parentId);
        
        Interaction saved = interactionRepository.save(comment);
        
        content.setCommentCount(content.getCommentCount() + 1);
        contentRepository.save(content);
        
        return saved;
    }
}
