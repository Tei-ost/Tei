// 「いいね」機能に関連するデータベース操作を行う MyBatis のマッパーインターフェース。
// likes テーブルに対して、追加・削除・存在確認・件数取得などを行う。
package com.example.ost.repository;

import org.apache.ibatis.annotations.*;

// MyBatisのマッパーであることを示すアノテーション
@Mapper
public interface LikesRepository {

    // いいね
    @Insert("INSERT INTO likes (post_id, user_id) VALUES (#{postId}, #{userId})")
    void insertLike(@Param("postId") String postId, @Param("userId") String userId);

    // 指定された投稿に対する「いいね」を削除する（＝取り消す）
    @Delete("DELETE FROM likes WHERE post_id = #{postId} AND user_id = #{userId}")
    void deleteLike(@Param("postId") String postId, @Param("userId") String userId);

    // 指定された投稿IDとユーザーIDの「いいね」状態を確認する。
    @Select("SELECT COUNT(*) FROM likes WHERE post_id = #{postId} AND user_id = #{userId}")
    int existsLike(@Param("postId") String postId, @Param("userId") String userId);

    // 指定された投稿に対する「いいね」件数を取得する。
    @Select("SELECT COUNT(*) FROM likes WHERE post_id = #{postId}")
    int countLikes(@Param("postId") String postId);
}
