package com.graduation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.model.ArticleComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ArticleCommentMapper extends BaseMapper<ArticleComment> {

    @Select("SELECT c.id, c.article_id as articleId, c.user_id as userId, c.content, c.like_count as likeCount, c.createtime, "
            +
            "u.nickname as userNickName, u.avatar_url as userAvatarUrl " +
            "FROM article_comment c LEFT JOIN user u ON c.user_id = u.id " +
            "WHERE c.article_id = #{articleId} AND c.visible_status = 1 ORDER BY c.createtime ASC")
    List<ArticleComment> selectCommentsByArticleId(@Param("articleId") Integer articleId);
}
