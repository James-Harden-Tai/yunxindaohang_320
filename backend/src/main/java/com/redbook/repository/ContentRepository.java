package com.redbook.repository;

import com.redbook.entity.Content;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ContentRepository extends JpaRepository<Content, Long> {
    List<Content> findByUserIdOrderByCreateTimeDesc(Long userId);
    List<Content> findByStatusOrderByCreateTimeDesc(Integer status);
    
    @Query("SELECT c FROM Content c WHERE c.status = 0")
    List<Content> findAllValidContent();
    
    @Query(value = "SELECT * FROM content WHERE status = 0 AND (title REGEXP :keyword OR content REGEXP :keyword OR tags REGEXP :keyword)", nativeQuery = true)
    List<Content> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT COUNT(c) FROM Content c WHERE c.status = 0")
    long countValidContent();
    
    @Query("SELECT c FROM Content c WHERE c.status = 0 ORDER BY c.createTime DESC")
    Page<Content> findAllValidContentPaged(Pageable pageable);
    
    @Query("SELECT c FROM Content c WHERE c.status = 0 AND c.category = :category ORDER BY c.createTime DESC")
    Page<Content> findByCategoryPaged(@Param("category") String category, Pageable pageable);
}
