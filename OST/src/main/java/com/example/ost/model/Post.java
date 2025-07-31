/**
 * postテーブルに対応するエンティティ
 */
package com.example.ost.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Post {

    private String id;
    private String content;
    private LocalDateTime createdAt;
    private String userId;
    private String username;
    private String userDisplayName;
    private boolean ownPost;
    private int likeCount;
}
