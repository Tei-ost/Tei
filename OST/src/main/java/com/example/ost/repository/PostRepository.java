// 投稿（Post）テーブルに関するデータアクセス処理（MyBatis）を定義するリポジトリインターフェース
package com.example.ost.repository;

import com.example.ost.model.Post;
import org.apache.ibatis.annotations.*;

import java.util.List;

// MyBatis用のマッパーインターフェースであることを示すアノテーション
@Mapper
public interface PostRepository {

    /**
     * 投稿一覧を取得するSQL。
     * - 投稿（post）テーブルとユーザー（user）テーブルを結合
     * - 削除されていない投稿（is_deleted = false）のみ取得
     * - 投稿日時の降順（新しい順）で並べ替え
     * @return 投稿リスト（投稿内容＋投稿者表示名）
     */
    @Select("""
        SELECT p.id, p.user_id AS userId, p.content, p.created_at AS createdAt,
               u.user_display_name AS userDisplayName
        FROM post p
        JOIN user u ON p.user_id = u.id
        WHERE p.is_deleted = FALSE
        ORDER BY p.created_at DESC
        """)
    List<Post> findAllPosts();

    /**
     * 新しい投稿をデータベースに挿入する
     * - id は UUIDなどで事前に生成する
     * - user_id は投稿者のID
     * - content は投稿内容
     * @param post 投稿オブジェクト（id, userId, content を含む）
     */
    @Insert("INSERT INTO post (id, user_id, content) VALUES (#{id}, #{userId}, #{content})")
    void insertPost(Post post);

    /**
     * 投稿を論理削除（is_deleted = true）に更新する
     * 実際には削除せず、フラグで非表示にする
     * @param postId 削除対象の投稿ID
     */
    @Update("UPDATE post SET is_deleted = TRUE WHERE id = #{postId}")
    void deletePost(String postId);
}
