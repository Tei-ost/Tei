/**
 * 投稿関連のビジネスロジック
 * 投稿一覧取得、いいね、投稿削除などを担当
 */
package com.example.ost.service;

import com.example.ost.model.Post;
import com.example.ost.repository.PostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostMapper postMapper;

    //全投稿を取得（トップページ表示用）
    public List<Post> getAllPostsWithOwner(String username) {
        List<Post> posts = postMapper.findAllPosts();
        for (Post post : posts) {
            post.setOwnPost(post.getUsername().equals(username));
        }
        return posts;
    }

    //投稿の新規作成
    public void createPost(String username, String content) {
        postMapper.insertPost(username, content);
    }

    //投稿削除（論理削除）
    public void deletePost(String username, String postId) {
        Post post = postMapper.findPostById(postId);
        if (post != null && post.getUsername().equals(username)) {
            postMapper.deletePost(postId);
        }
    }

    // いいねのトグル（押すと追加、もう一度押すと削除）
    public void toggleLike(String username, String postId) {
        int liked = postMapper.hasLiked(postId, username);
        if (liked > 0) {
            postMapper.removeLike(postId, username); // いいね取り消し
        } else {
            postMapper.addLike(postId, username);    // いいね追加
        }
    }
}
