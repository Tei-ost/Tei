package com.example.sns.repository;

import com.example.sns.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByAuthorUsernameOrderByCreatedAtDesc(String authorUsername);
    List<Post> findAllByOrderByCreatedAtDesc(); // ← これを追加
}
