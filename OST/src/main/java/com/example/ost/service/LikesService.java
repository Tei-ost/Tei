// 投稿への「いいね」機能を提供するサービスクラス。
// LikesRepository（MyBatis）を利用して、データベースとのやりとりを行う。
package com.example.ost.service;

import com.example.ost.repository.LikesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// このクラスがSpringのサービスコンポーネントであることを示す
@Service
public class LikesService {

    @Autowired
    private LikesRepository likesRepository;

    /**
     * 指定された投稿に対する「いいね」の状態をトグル（ON/OFF）するメソッド。
     * - 既に「いいね」している場合：取り消す（delete）
     * - まだ「いいね」していない場合：登録する（insert）
     * @param postId 対象の投稿ID
     * @param userId 操作を行うユーザーID
     */
    public void toggleLike(String postId, String userId) {
        // 既に「いいね」されているか確認（1以上の場合は存在）
        if (likesRepository.existsLike(postId, userId) > 0) {
            // 「いいね」済みなら削除
            likesRepository.deleteLike(postId, userId);
        } else {
            // 「いいね」されていなければ新規追加
            likesRepository.insertLike(postId, userId);
        }
    }

    /**
     * 指定された投稿の「いいね」数をカウントして返す。
     * @param postId 対象の投稿ID
     * @return 「いいね」件数（int型）
     */
    public int countLikes(String postId) {
        return likesRepository.countLikes(postId);
    }
}
