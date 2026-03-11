package com.graduation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.model.Article;
import com.graduation.vo.ArticleVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

        @Select("SELECT a.id, a.title, a.cover_image as coverImage, a.view_count as viewCount, " +
                        "a.like_count as likeCount, a.collect_count as collectCount, a.createtime, a.user_id as userId, "
                        +
                        "u.nickname as userNickName, u.avatar_url as userAvatarUrl " +
                        "FROM article a LEFT JOIN user u ON a.user_id = u.id " +
                        "WHERE a.status = 0 ORDER BY a.createtime DESC")
        IPage<ArticleVo> selectArticleFeed(Page<?> page);

        @Select("SELECT a.id, a.title, a.cover_image as coverImage, a.content, a.view_count as viewCount, " +
                        "a.like_count as likeCount, a.collect_count as collectCount, a.createtime, a.user_id as userId, "
                        +
                        "u.nickname as userNickName, u.avatar_url as userAvatarUrl " +
                        "FROM article a LEFT JOIN user u ON a.user_id = u.id " +
                        "WHERE a.id = #{articleId} AND a.status = 0")
        ArticleVo selectArticleDetail(@Param("articleId") Integer articleId);

        @Update("UPDATE article SET view_count = view_count + #{delta} WHERE id = #{articleId}")
        int updateViewCount(@Param("articleId") Integer articleId, @Param("delta") int delta);

        @Update("UPDATE article SET like_count = like_count + #{delta} WHERE id = #{articleId}")
        int updateLikeCount(@Param("articleId") Integer articleId, @Param("delta") int delta);

        @Update("UPDATE article SET collect_count = collect_count + #{delta} WHERE id = #{articleId}")
        int updateCollectCount(@Param("articleId") Integer articleId, @Param("delta") int delta);

        @Select("SELECT a.id, a.title, a.cover_image as coverImage, a.view_count as viewCount, " +
                        "a.like_count as likeCount, a.collect_count as collectCount, a.createtime, a.user_id as userId, "
                        +
                        "u.nickname as userNickName, u.avatar_url as userAvatarUrl " +
                        "FROM article a LEFT JOIN user u ON a.user_id = u.id " +
                        "WHERE a.user_id = #{userId} AND a.status = 0 ORDER BY a.createtime DESC")
        IPage<ArticleVo> selectArticlesByUserId(Page<?> page, @Param("userId") Integer userId);
}
