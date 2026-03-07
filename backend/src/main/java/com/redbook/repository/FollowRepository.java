package com.redbook.repository;

import com.redbook.entity.Follow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {
    List<Follow> findByUserIdAndStatus(Long userId, Integer status);
    List<Follow> findByFollowedIdAndStatus(Long followedId, Integer status);
    Optional<Follow> findByUserIdAndFollowedId(Long userId, Long followedId);
    boolean existsByUserIdAndFollowedIdAndStatus(Long userId, Long followedId, Integer status);
}
