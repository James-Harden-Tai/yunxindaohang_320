package com.redbook.service;

import com.redbook.dto.ContentDTO;
import com.redbook.entity.Content;
import com.redbook.entity.SearchHistory;
import com.redbook.repository.ContentRepository;
import com.redbook.repository.SearchHistoryRepository;
import com.redbook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

@Service
public class SearchService {
    @Autowired
    private ContentRepository contentRepository;
    
    @Autowired
    private SearchHistoryRepository searchHistoryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public List<ContentDTO> search(Long userId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        keyword = keyword.trim();
        
        if (userId != null) {
            SearchHistory history = new SearchHistory();
            history.setUserId(userId);
            history.setKeyword(keyword);
            searchHistoryRepository.save(history);
        }
        
        String regexPattern = buildRegexPattern(keyword);
        
        List<Content> allValid = contentRepository.findAllValidContent();
        
        List<ContentMatch> matched = new ArrayList<>();
        Pattern pattern = Pattern.compile(regexPattern, Pattern.CASE_INSENSITIVE);
        
        for (Content content : allValid) {
            int score = calculateMatchScore(content, pattern);
            if (score > 0) {
                matched.add(new ContentMatch(content, score));
            }
        }
        
        matched.sort((a, b) -> b.score - a.score);
        
        return matched.stream()
                .map(cm -> convertToDTO(cm.content, userId))
                .collect(Collectors.toList());
    }
    
    private String buildRegexPattern(String keyword) {
        StringBuilder sb = new StringBuilder();
        for (char c : keyword.toCharArray()) {
            if (isRegexSpecialChar(c)) {
                sb.append("\\").append(c);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
    
    private boolean isRegexSpecialChar(char c) {
        return ".\\*+?[^]$(){}|".indexOf(c) >= 0;
    }
    
    private int calculateMatchScore(Content content, Pattern pattern) {
        int score = 0;
        
        String title = content.getTitle();
        String contentText = content.getContent();
        String tags = content.getTags();
        
        if (title != null && pattern.matcher(title).find()) {
            score += 100;
            if (pattern.matcher(title).matches()) {
                score += 50;
            }
        }
        
        if (tags != null && pattern.matcher(tags).find()) {
            score += 80;
        }
        
        if (contentText != null && pattern.matcher(contentText).find()) {
            score += 50;
        }
        
        return score;
    }
    
    public List<String> getSearchHistory(Long userId) {
        return searchHistoryRepository.findTop10ByUserIdOrderBySearchTimeDesc(userId)
                .stream()
                .map(SearchHistory::getKeyword)
                .collect(Collectors.toList());
    }
    
    public void clearSearchHistory(Long userId) {
        searchHistoryRepository.deleteByUserId(userId);
    }
    
    private static class ContentMatch {
        Content content;
        int score;
        
        ContentMatch(Content content, int score) {
            this.content = content;
            this.score = score;
        }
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
        
        userRepository.findById(content.getUserId()).ifPresent(user -> {
            dto.setNickname(user.getNickname());
            dto.setAvatar(user.getAvatar());
        });
        
        dto.setIsLiked(false);
        dto.setIsCollected(false);
        
        return dto;
    }
}
