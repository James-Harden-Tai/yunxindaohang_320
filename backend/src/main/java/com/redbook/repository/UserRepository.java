package com.redbook.repository;

import com.redbook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhone(String phone);
    Optional<User> findByNickname(String nickname);
    boolean existsByPhone(String phone);
    boolean existsByNickname(String nickname);
}
