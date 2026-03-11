package com.graduation.mapper;

import com.graduation.vo.AdminAnswerItemVo;
import com.graduation.vo.AdminArticleCommentItemVo;
import com.graduation.vo.AdminArticleItemVo;
import com.graduation.vo.AdminCommentItemVo;
import com.graduation.vo.AdminQuestionItemVo;
import com.graduation.vo.AdminUserItemVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AdminMapper {

    @Select({
            "<script>",
            "SELECT u.id, u.username, u.nickname, u.avatar_url AS avatarUrl, u.type, u.enabled, u.locked,",
            "u.classroom_id AS classroomId, u.createtime, GROUP_CONCAT(DISTINCT r.name) AS roleNames",
            "FROM user u",
            "LEFT JOIN user_role ur ON ur.user_id = u.id",
            "LEFT JOIN role r ON r.id = ur.role_id",
            "WHERE 1=1",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND (u.username LIKE CONCAT('%', #{keyword}, '%') OR u.nickname LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "<if test='role != null and role != \"\"'>",
            "AND EXISTS (SELECT 1 FROM user_role ur2 INNER JOIN role r2 ON r2.id = ur2.role_id WHERE ur2.user_id = u.id AND r2.name = #{role})",
            "</if>",
            "<if test='enabled != null'>",
            "AND u.enabled = #{enabled}",
            "</if>",
            "<if test='locked != null'>",
            "AND u.locked = #{locked}",
            "</if>",
            "GROUP BY u.id",
            "ORDER BY u.createtime DESC",
            "</script>"
    })
    List<AdminUserItemVo> selectAdminUsers(@Param("keyword") String keyword,
            @Param("role") String role,
            @Param("enabled") Integer enabled,
            @Param("locked") Integer locked);

    @Select({
            "<script>",
            "SELECT q.id, q.title, q.content, q.user_id AS userId, q.user_nick_name AS userNickName,",
            "q.status, q.delete_status AS deleteStatus, q.tag_names AS tagNames, q.createtime, q.modifytime",
            "FROM question q",
            "WHERE 1=1",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND (q.title LIKE CONCAT('%', #{keyword}, '%') OR q.content LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "<if test='ownerKeyword != null and ownerKeyword != \"\"'>",
            "AND q.user_nick_name LIKE CONCAT('%', #{ownerKeyword}, '%')",
            "</if>",
            "<if test='visibility == \"VISIBLE\"'>",
            "AND q.delete_status = 0",
            "</if>",
            "<if test='visibility == \"HIDDEN\"'>",
            "AND q.delete_status = 1",
            "</if>",
            "ORDER BY q.createtime DESC",
            "</script>"
    })
    List<AdminQuestionItemVo> selectAdminQuestions(@Param("keyword") String keyword,
            @Param("ownerKeyword") String ownerKeyword,
            @Param("visibility") String visibility);

    @Select({
            "<script>",
            "SELECT a.id, a.content, a.user_id AS userId, a.user_nick_name AS userNickName, a.quest_id,",
            "q.title AS questionTitle, a.accept_status AS acceptStatus, a.visible_status AS visibleStatus,",
            "a.like_count AS likeCount, a.createtime",
            "FROM answer a",
            "INNER JOIN question q ON q.id = a.quest_id",
            "WHERE 1=1",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND a.content LIKE CONCAT('%', #{keyword}, '%')",
            "</if>",
            "<if test='ownerKeyword != null and ownerKeyword != \"\"'>",
            "AND a.user_nick_name LIKE CONCAT('%', #{ownerKeyword}, '%')",
            "</if>",
            "<if test='visibility == \"VISIBLE\"'>",
            "AND a.visible_status = 1",
            "</if>",
            "<if test='visibility == \"HIDDEN\"'>",
            "AND a.visible_status = 0",
            "</if>",
            "ORDER BY a.createtime DESC",
            "</script>"
    })
    List<AdminAnswerItemVo> selectAdminAnswers(@Param("keyword") String keyword,
            @Param("ownerKeyword") String ownerKeyword,
            @Param("visibility") String visibility);

    @Select({
            "<script>",
            "SELECT c.id, c.content, c.user_id AS userId, c.user_nick_name AS userNickName, c.answer_id AS answerId,",
            "a.quest_id AS questionId, q.title AS questionTitle, c.visible_status AS visibleStatus, c.createtime",
            "FROM comment c",
            "INNER JOIN answer a ON a.id = c.answer_id",
            "INNER JOIN question q ON q.id = a.quest_id",
            "WHERE 1=1",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND c.content LIKE CONCAT('%', #{keyword}, '%')",
            "</if>",
            "<if test='ownerKeyword != null and ownerKeyword != \"\"'>",
            "AND c.user_nick_name LIKE CONCAT('%', #{ownerKeyword}, '%')",
            "</if>",
            "<if test='visibility == \"VISIBLE\"'>",
            "AND c.visible_status = 1",
            "</if>",
            "<if test='visibility == \"HIDDEN\"'>",
            "AND c.visible_status = 0",
            "</if>",
            "ORDER BY c.createtime DESC",
            "</script>"
    })
    List<AdminCommentItemVo> selectAdminComments(@Param("keyword") String keyword,
            @Param("ownerKeyword") String ownerKeyword,
            @Param("visibility") String visibility);

    @Select({
            "<script>",
            "SELECT a.id, a.title, a.content, a.user_id AS userId, u.nickname AS userNickName,",
            "a.status, a.view_count AS viewCount, a.like_count AS likeCount, a.collect_count AS collectCount,",
            "a.createtime, a.updatetime",
            "FROM article a",
            "LEFT JOIN user u ON u.id = a.user_id",
            "WHERE 1=1",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND (a.title LIKE CONCAT('%', #{keyword}, '%') OR a.content LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "<if test='ownerKeyword != null and ownerKeyword != \"\"'>",
            "AND u.nickname LIKE CONCAT('%', #{ownerKeyword}, '%')",
            "</if>",
            "<if test='visibility == \"VISIBLE\"'>",
            "AND a.status = 0",
            "</if>",
            "<if test='visibility == \"HIDDEN\"'>",
            "AND a.status = 1",
            "</if>",
            "ORDER BY a.createtime DESC",
            "</script>"
    })
    List<AdminArticleItemVo> selectAdminArticles(@Param("keyword") String keyword,
            @Param("ownerKeyword") String ownerKeyword,
            @Param("visibility") String visibility);

    @Select({
            "<script>",
            "SELECT c.id, c.article_id AS articleId, a.title AS articleTitle, c.user_id AS userId,",
            "c.user_nick_name AS userNickName, c.content, c.visible_status AS visibleStatus,",
            "c.like_count AS likeCount, c.createtime",
            "FROM article_comment c",
            "INNER JOIN article a ON a.id = c.article_id",
            "WHERE 1=1",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND c.content LIKE CONCAT('%', #{keyword}, '%')",
            "</if>",
            "<if test='ownerKeyword != null and ownerKeyword != \"\"'>",
            "AND c.user_nick_name LIKE CONCAT('%', #{ownerKeyword}, '%')",
            "</if>",
            "<if test='visibility == \"VISIBLE\"'>",
            "AND c.visible_status = 1",
            "</if>",
            "<if test='visibility == \"HIDDEN\"'>",
            "AND c.visible_status = 0",
            "</if>",
            "ORDER BY c.createtime DESC",
            "</script>"
    })
    List<AdminArticleCommentItemVo> selectAdminArticleComments(@Param("keyword") String keyword,
            @Param("ownerKeyword") String ownerKeyword,
            @Param("visibility") String visibility);
}
