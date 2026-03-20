package com.redbook.service;

import com.redbook.dto.ContentDTO;
import com.redbook.dto.ContentPublishRequest;
import com.redbook.entity.Content;
import com.redbook.entity.User;
import com.redbook.repository.ContentRepository;
import com.redbook.repository.InteractionRepository;
import com.redbook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ContentService {
    @Autowired
    private ContentRepository contentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private InteractionRepository interactionRepository;
    
    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String VALID_CONTENT_IDS_KEY = "valid_content_ids";
    private static final int PAGE_SIZE = 50;
        private static final Set<String> VALID_CATEGORIES = Set.of(
            "recommend", "fashion", "food", "beauty", "movie",
            "work", "emotion", "home", "game", "travel", "fitness"
        );
    
    @Transactional
    public Content publish(Long userId, ContentPublishRequest request) {
        Content content = new Content();
        content.setUserId(userId);
        content.setTitle(request.getTitle());
        content.setContent(request.getContent());
        content.setTags(request.getTags());
        content.setCategory(normalizeCategory(request.getCategory()));
        content.setContentType(request.getContentType());
        content.setFileUrl(request.getFileUrl());
        content.setCoverUrl(request.getCoverUrl());
        content.setStatus(0);
        
        Content saved = contentRepository.save(content);
        
        clearRedisCache();
        
        return saved;
    }
    
    private void clearRedisCache() {
        if (redisTemplate != null) {
            try {
                redisTemplate.delete(VALID_CONTENT_IDS_KEY);
            } catch (Exception e) {
            }
        }
    }
    
    public List<ContentDTO> getRandomRecommend(Long currentUserId) {
        List<Long> validIds = getValidContentIds();
        
        if (validIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        Collections.shuffle(validIds);
        
        int size = Math.min(10, validIds.size());
        List<Long> selectedIds = validIds.subList(0, size);
        
        List<Content> contents = contentRepository.findAllById(selectedIds);
        
        return contents.stream()
                .map(c -> convertToDTO(c, currentUserId))
                .collect(Collectors.toList());
    }
    
    public Map<String, Object> getPagedRecommend(Long currentUserId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Content> contentPage = contentRepository.findAllValidContentPaged(pageable);
        
        List<ContentDTO> contents = contentPage.getContent().stream()
                .map(c -> convertToDTO(c, currentUserId))
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("contents", contents);
        result.put("totalElements", contentPage.getTotalElements());
        result.put("totalPages", contentPage.getTotalPages());
        result.put("currentPage", contentPage.getNumber());
        result.put("hasNext", contentPage.hasNext());
        
        return result;
    }
    
    public Map<String, Object> getPagedByCategory(String category, Long currentUserId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Content> contentPage;
        
        if ("recommend".equals(category)) {
            contentPage = contentRepository.findAllValidContentPaged(pageable);
        } else {
            contentPage = contentRepository.findByCategoryPaged(category, pageable);
        }
        
        List<ContentDTO> contents = contentPage.getContent().stream()
                .map(c -> convertToDTO(c, currentUserId))
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("contents", contents);
        result.put("totalElements", contentPage.getTotalElements());
        result.put("totalPages", contentPage.getTotalPages());
        result.put("currentPage", contentPage.getNumber());
        result.put("hasNext", contentPage.hasNext());
        
        return result;
    }
    
    @SuppressWarnings("unchecked")
    private List<Long> getValidContentIds() {
        if (redisTemplate != null) {
            try {
                List<Object> cachedIds = redisTemplate.opsForList().range(VALID_CONTENT_IDS_KEY, 0, -1);
                
                if (cachedIds != null && !cachedIds.isEmpty()) {
                    return cachedIds.stream()
                            .map(obj -> (Long) obj)
                            .collect(Collectors.toList());
                }
            } catch (Exception e) {
            }
        }
        
        List<Content> validContents = contentRepository.findAllValidContent();
        List<Long> ids = validContents.stream()
                .map(Content::getContentId)
                .collect(Collectors.toList());
        
        if (!ids.isEmpty() && redisTemplate != null) {
            try {
                redisTemplate.opsForList().rightPushAll(VALID_CONTENT_IDS_KEY, ids.toArray());
                redisTemplate.expire(VALID_CONTENT_IDS_KEY, 10, TimeUnit.MINUTES);
            } catch (Exception e) {
            }
        }
        
        return ids;
    }
    
    public List<ContentDTO> getMyContents(Long userId) {
        List<Content> contents = contentRepository.findByUserIdOrderByCreateTimeDesc(userId);
        return contents.stream()
                .map(c -> convertToDTO(c, userId))
                .collect(Collectors.toList());
    }
    
    public ContentDTO getContentById(Long contentId, Long currentUserId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("内容不存在"));
        return convertToDTO(content, currentUserId);
    }
    
    @Transactional
    public void deleteContent(Long userId, Long contentId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("内容不存在"));
        
        if (!content.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除");
        }
        
        content.setStatus(2);
        contentRepository.save(content);
        
        clearRedisCache();
    }
    
    @Transactional
    public Content updateContent(Long userId, Long contentId, ContentPublishRequest request) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("内容不存在"));
        
        if (!content.getUserId().equals(userId)) {
            throw new RuntimeException("无权修改");
        }
        
        content.setTitle(request.getTitle());
        content.setContent(request.getContent());
        content.setTags(request.getTags());
        content.setCategory(normalizeCategory(request.getCategory()));
        content.setFileUrl(request.getFileUrl());
        content.setCoverUrl(request.getCoverUrl());
        if (request.getContentType() != null) {
            content.setContentType(request.getContentType());
        }
        
        Content saved = contentRepository.save(content);
        clearRedisCache();
        
        return saved;
    }

    private String normalizeCategory(String category) {
        if (category == null || category.isBlank()) {
            return "recommend";
        }
        String normalized = category.trim().toLowerCase(Locale.ROOT);
        return VALID_CATEGORIES.contains(normalized) ? normalized : "recommend";
    }
    
    private ContentDTO convertToDTO(Content content, Long currentUserId) {
        ContentDTO dto = new ContentDTO();
        dto.setContentId(content.getContentId());
        dto.setUserId(content.getUserId());
        dto.setTitle(content.getTitle());
        dto.setContent(content.getContent());
        dto.setTags(content.getTags());
        dto.setContentType(content.getContentType());
        dto.setFileUrl(content.getFileUrl());
        dto.setCoverUrl(content.getCoverUrl());
        dto.setLikeCount(content.getLikeCount());
        dto.setCollectCount(content.getCollectCount());
        dto.setCommentCount(content.getCommentCount());
        dto.setCreateTime(content.getCreateTime().toString());
        dto.setCategory(content.getCategory());
        
        Optional<User> userOpt = userRepository.findById(content.getUserId());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            dto.setNickname(user.getNickname());
            dto.setAvatar(user.getAvatar());
        }
        
        if (currentUserId != null) {
            dto.setIsLiked(interactionRepository.existsByUserIdAndContentIdAndInterType(
                    currentUserId, content.getContentId(), 1));
            dto.setIsCollected(interactionRepository.existsByUserIdAndContentIdAndInterType(
                    currentUserId, content.getContentId(), 2));
        } else {
            dto.setIsLiked(false);
            dto.setIsCollected(false);
        }
        
        return dto;
    }
}
