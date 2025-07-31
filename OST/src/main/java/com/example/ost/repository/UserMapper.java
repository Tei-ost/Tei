package com.example.ost.repository;

import com.example.ost.model.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

// このインターフェースが MyBatis のマッパーであることを示すアノテーション
@Mapper
public interface UserMapper {

    /**
     * 指定されたユーザー名からユーザー情報を取得する。
     * @param username ユーザー名
     * @return User オブジェクト（存在しない場合は null）
     */
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    /**
     * 指定されたメールアドレスからユーザー情報を取得する。
     * @param email メールアドレス
     * @return User オブジェクト（存在しない場合は null）
     */
    @Select("SELECT * FROM user WHERE email = #{email}")
    User findByEmail(String email);

    /**
     * 指定された ID に対応するユーザー情報を取得する。
     * @param id ユーザーの UUID
     * @return User オブジェクト
     */
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(String id);

    /**
     * ユーザー名またはメールアドレスからユーザー情報を取得する。
     * （ログイン認証で使用される）
     * @param identifier ユーザー名またはメールアドレス
     * @return User オブジェクト
     */
    @Select("SELECT * FROM user WHERE username = #{identifier} OR email = #{identifier}")
    User findByUsernameOrEmail(@Param("identifier") String identifier);  // ← 追加

    /**
     * 全ユーザーの一覧を取得する。
     * （管理者用の機能などで利用される可能性あり）
     * @return ユーザーのリスト
     */
    @Select("SELECT * FROM user")
    List<User> findAll();

    /**
     * 新規ユーザーを DB に登録する。
     * @param user 挿入対象の User オブジェクト
     */
    @Insert("INSERT INTO user (id, username, user_display_name, email, password, created_at, updated_at, is_deleted) " +
            "VALUES (#{id}, #{username}, #{userDisplayName}, #{email}, #{password}, #{createdAt}, #{updatedAt}, #{deleted})")
    void insert(User user);

    /**
     * 既存のユーザー情報を更新する。
     * @param user 更新対象の User オブジェクト
     */
    @Update("UPDATE user SET username=#{username}, user_display_name=#{userDisplayName}, email=#{email}, " +
            "password=#{password}, updated_at=#{updatedAt}, is_deleted=#{deleted} WHERE id=#{id}")
    void update(User user);
}
