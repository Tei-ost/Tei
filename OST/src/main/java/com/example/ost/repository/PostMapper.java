/**
 * postsテーブルへのアクセスを行うMyBatis Mapper
 */
package com.example.ost.repository;

import com.example.ost.model.Post;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PostMapper {

    // 全投稿取得（ユーザー名などもJOINで取得）
    @Select("SELECT p.id, p.content, p.created_at, p.user_id, u.username, u.user_display_name, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.post_id = p.id) AS likeCount " +
            "FROM post p JOIN user u ON p.user_id = u.id " +
            "WHERE p.is_deleted = false ORDER BY p.created_at DESC")
    @Results(id = "PostResult", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "content", column = "content"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "username", column = "username"),
            @Result(property = "userDisplayName", column = "user_display_name"),
            @Result(property = "likeCount", column = "likeCount")
    })
    List<Post> findAllPosts();

    // 新規投稿作成
    @Insert("INSERT INTO post (id, user_id, content, is_deleted) " +
            "VALUES (UUID(), (SELECT id FROM user WHERE username = #{username}), #{content}, false)")
    void insertPost(@Param("username") String username, @Param("content") String content);

    @Select("SELECT p.id, p.user_id, u.username FROM post p " +
            "JOIN user u ON p.user_id = u.id WHERE p.id = #{id}")
    Post findPostById(String id);

    // 論理削除
    @Update("UPDATE post SET is_deleted = true WHERE id = #{id}")
    void deletePost(String id);

    // いいね追加
    @Insert("INSERT INTO likes (id, post_id, user_id) " +
            "VALUES (UUID(), #{postId}, (SELECT id FROM user WHERE username = #{username}))")
    void addLike(@Param("postId") String postId, @Param("username") String username);

    // いいねした判断
    @Select("SELECT COUNT(*) FROM likes WHERE post_id = #{postId} AND user_id = (SELECT id FROM user WHERE username = #{username})")
    int hasLiked(@Param("postId") String postId, @Param("username") String username);

    // いいね削除
    @Delete("DELETE FROM likes WHERE post_id = #{postId} AND user_id = (SELECT id FROM user WHERE username = #{username})")
    void removeLike(@Param("postId") String postId, @Param("username") String username);
}
