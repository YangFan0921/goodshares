package com.graduation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.model.Comment;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentMapper extends BaseMapper<Comment> {

    @Update("update comment set content=#{content} where id=#{id}")
    Integer updateCommentContentById(@Param("content") String content, @Param("id") Long id);

    @Select("select count(1) from comment where user_id=#{userId} and visible_status=1")
    Integer countByUserId(@Param("userId") Integer userId);

    @Select("select count(1) from comment c inner join answer a on a.id=c.answer_id where a.quest_id=#{questionId} and c.visible_status=1 and a.visible_status=1")
    Integer countByQuestionId(@Param("questionId") Integer questionId);

    @Select("select max(c.createtime) from comment c inner join answer a on a.id=c.answer_id where a.quest_id=#{questionId} and c.visible_status=1 and a.visible_status=1")
    java.time.LocalDateTime maxCreateTimeByQuestionId(@Param("questionId") Integer questionId);
}
