// 管理者（admin）ユーザーに関連するデータベースアクセス処理を行う MyBatis マッパーインターフェース。
// 主に管理者名（admin_name）を用いた認証などで使用される。
package com.example.ost.repository;

import com.example.ost.model.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

// MyBatis のマッパーとして Spring に認識させるアノテーション
@Mapper
public interface AdminMapper {

    /**
     * 管理者名から該当する管理者（Admin）オブジェクトを取得する。
     * 主にログイン認証の際に使用される。
     * @param adminName 管理者のユーザー名（admin_name列）
     * @return 対応する Admin オブジェクト（見つからなければ null）
     */
    @Select("SELECT * FROM admin WHERE admin_name = #{adminName}")
    Admin findByUsername(String adminName);
}
