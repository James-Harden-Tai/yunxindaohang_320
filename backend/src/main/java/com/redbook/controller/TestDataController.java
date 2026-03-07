package com.redbook.controller;

import com.redbook.dto.ApiResponse;
import com.redbook.entity.Content;
import com.redbook.entity.User;
import com.redbook.repository.ContentRepository;
import com.redbook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/test")
public class TestDataController {
    
    @Autowired
    private ContentRepository contentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private static final String[] TITLES = {
        "今日穿搭分享", "美食探店记录", "旅行日记", "护肤心得", "健身打卡",
        "读书笔记", "电影推荐", "音乐分享", "生活小技巧", "职场感悟",
        "周末日常", "咖啡探店", "甜品制作", "家居装饰", "数码测评",
        "游戏推荐", "宠物日常", "手工DIY", "摄影作品", "穿搭灵感",
        "早餐打卡", "午餐记录", "晚餐分享", "夜宵推荐", "下午茶时光",
        "晨间护肤", "晚间护肤", "化妆教程", "发型分享", "美甲设计",
        "春季穿搭", "夏季穿搭", "秋季穿搭", "冬季穿搭", "约会穿搭",
        "通勤穿搭", "休闲穿搭", "运动穿搭", "度假穿搭", "派对穿搭",
        "口红试色", "眼影教程", "腮红推荐", "粉底测评", "眉妆教程",
        "减肥食谱", "增肌食谱", "健康饮食", "零食推荐", "饮品制作"
    };
    
    private static final String[] CONTENTS = {
        "今天给大家分享一下我的日常，希望对大家有帮助~",
        "最近发现了一个超棒的地方，强烈推荐给大家！",
        "记录一下今天的生活，感觉特别充实~",
        "分享一些我的小心得，希望对你们有用~",
        "周末的时光总是过得特别快，好好享受~",
        "今天尝试了一个新东西，感觉还不错~",
        "推荐一些我觉得特别好用的东西~",
        "分享一下我的日常习惯，坚持了很久~",
        "最近迷上了这个，根本停不下来~",
        "给大家安利一个我最近发现的好物~",
        "今天的收获满满，记录一下~",
        "分享一下我的心得体会~",
        "这个真的太棒了，必须分享给大家~",
        "最近的状态特别好，分享一下~",
        "今天学到了新东西，记录一下~"
    };
    
    private static final String[] CATEGORIES = {
        "recommend", "fashion", "food", "beauty", "movie", 
        "work", "emotion", "home", "game", "travel", "fitness"
    };
    
    private static final String[] TAGS = {
        "穿搭", "美食", "旅行", "护肤", "健身", "读书", "电影", "音乐",
        "生活", "职场", "周末", "咖啡", "甜品", "家居", "数码", "游戏",
        "宠物", "手工", "摄影", "日常", "打卡", "推荐", "分享", "教程"
    };
    
    @PostMapping("/generate")
    public ApiResponse<Map<String, Object>> generateTestData() {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            return ApiResponse.error("请先创建用户");
        }
        
        Random random = new Random();
        List<Content> contents = new ArrayList<>();
        
        for (int i = 0; i < 100; i++) {
            Content content = new Content();
            content.setUserId(users.get(random.nextInt(users.size())).getUserId());
            content.setTitle(TITLES[random.nextInt(TITLES.length)] + " " + (i + 1));
            content.setContent(CONTENTS[random.nextInt(CONTENTS.length)]);
            
            int tagCount = random.nextInt(3) + 1;
            Set<String> contentTags = new HashSet<>();
            for (int j = 0; j < tagCount; j++) {
                contentTags.add(TAGS[random.nextInt(TAGS.length)]);
            }
            content.setTags(String.join(",", contentTags));
            
            content.setContentType(1);
            content.setCategory(CATEGORIES[random.nextInt(CATEGORIES.length)]);
            
            content.setLikeCount(random.nextInt(500));
            content.setCollectCount(random.nextInt(200));
            content.setCommentCount(random.nextInt(100));
            content.setStatus(0);
            
            contents.add(content);
        }
        
        List<Content> savedContents = contentRepository.saveAll(contents);
        
        Map<String, Object> result = new HashMap<>();
        result.put("generated", savedContents.size());
        result.put("message", "成功生成" + savedContents.size() + "条测试数据");
        
        return ApiResponse.success(result);
    }
}
