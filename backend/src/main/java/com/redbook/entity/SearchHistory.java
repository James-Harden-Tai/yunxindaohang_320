package com.redbook.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "search_history")
public class SearchHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "keyword", length = 50)
    private String keyword;
    
    @Column(name = "search_time")
    private LocalDateTime searchTime;
    
    @PrePersist
    protected void onCreate() {
        searchTime = LocalDateTime.now();
    }
}
