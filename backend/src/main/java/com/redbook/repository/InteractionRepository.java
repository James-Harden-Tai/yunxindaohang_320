package com.redbook.repository;

import com.redbook.entity.Interaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InteractionRepository extends JpaRepository<Interaction, Long> {
    List<Interaction> findByUserIdAndInterType(Long userId, Integer interType);
    List<Interaction> findByContentIdAndInterType(Long contentId, Integer interType);
    Optional<Interaction> findByUserIdAndContentIdAndInterType(Long userId, Long contentId, Integer interType);
    boolean existsByUserIdAndContentIdAndInterType(Long userId, Long contentId, Integer interType);
}
