package com.graduation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.model.Notice;
import com.graduation.vo.NoticeFlatVo;
import com.graduation.vo.TaskVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoticeMapper extends BaseMapper<Notice> {

    @Update("update notice set read_status=1 where id=#{noticeId} and reply_user_id=#{replyUserId} and visible_status=1")
    Integer updateNoticeReadStatus(@Param("replyUserId") Integer replyUserId, @Param("noticeId") Integer noticeId);

    @Select("SELECT COUNT(1) from notice n " +
            "left join question q on q.id=n.question_id " +
            "where n.reply_user_id=#{replyUserId} and n.visible_status=1 and n.read_status=0 and (q.id is null or q.delete_status=0)")
    Integer getUnreadCount(@Param("replyUserId") Integer replyUserId);

    @Select("select n.id, n.type, n.read_status readStatus, n.createtime, n.question_id questionId, q.title questionTitle, " +
            "n.answer_id answerId, a.content answerContent, n.comment_id commentId, c.content commentContent, " +
            "u.id actorUserId, u.nickname actorNickname " +
            "from notice n " +
            "inner join user u on u.id=n.user_id " +
            "left join question q on q.id=n.question_id " +
            "left join answer a on a.id=n.answer_id " +
            "left join comment c on c.id=n.comment_id " +
            "where n.reply_user_id=#{replyUserId} and n.visible_status=1 and (q.id is null or q.delete_status=0) " +
            "order by n.createtime desc limit #{limit}")
    List<NoticeFlatVo> selectLatestNoticeItems(@Param("replyUserId") Integer replyUserId, @Param("limit") Integer limit);

    @Select("select n.id, n.type, n.read_status readStatus, n.createtime, n.question_id questionId, q.title questionTitle, " +
            "n.answer_id answerId, a.content answerContent, n.comment_id commentId, c.content commentContent, " +
            "u.id actorUserId, u.nickname actorNickname " +
            "from notice n " +
            "inner join user u on u.id=n.user_id " +
            "left join question q on q.id=n.question_id " +
            "left join answer a on a.id=n.answer_id " +
            "left join comment c on c.id=n.comment_id " +
            "where n.reply_user_id=#{replyUserId} and n.visible_status=1 and n.read_status=0 and (q.id is null or q.delete_status=0) " +
            "order by n.createtime desc limit #{limit}")
    List<NoticeFlatVo> selectLatestUnreadNoticeItems(@Param("replyUserId") Integer replyUserId, @Param("limit") Integer limit);

    @Select("select n.id, n.type, n.read_status readStatus, n.createtime, n.question_id questionId, q.title questionTitle, " +
            "n.answer_id answerId, a.content answerContent, n.comment_id commentId, c.content commentContent, " +
            "u.id actorUserId, u.nickname actorNickname " +
            "from notice n " +
            "inner join user u on u.id=n.user_id " +
            "left join question q on q.id=n.question_id " +
            "left join answer a on a.id=n.answer_id " +
            "left join comment c on c.id=n.comment_id " +
            "where n.reply_user_id=#{replyUserId} and n.visible_status=1 and (q.id is null or q.delete_status=0) " +
            "order by n.createtime desc")
    List<NoticeFlatVo> getAllNotice(@Param("replyUserId") Integer replyUserId);

    @Select("select n.id, n.type, n.read_status readStatus, n.createtime, n.question_id questionId, q.title questionTitle, " +
            "n.answer_id answerId, a.content answerContent, n.comment_id commentId, c.content commentContent, " +
            "u.id actorUserId, u.nickname actorNickname " +
            "from notice n " +
            "inner join user u on u.id=n.user_id " +
            "left join question q on q.id=n.question_id " +
            "left join answer a on a.id=n.answer_id " +
            "left join comment c on c.id=n.comment_id " +
            "where n.reply_user_id=#{replyUserId} and n.visible_status=1 and n.id=#{noticeId} and (q.id is null or q.delete_status=0) " +
            "limit 1")
    NoticeFlatVo selectNoticeItemById(@Param("replyUserId") Integer replyUserId, @Param("noticeId") Integer noticeId);

    @Select("select DISTINCT n.question_id,u.nickname,q.createtime,q.title,q.status,q.page_views pageView,q.tag_names tagNames from notice n " +
            "left join question q on n.question_id=q.id " +
            "left join user u on n.user_id=u.id " +
            "where n.reply_user_id=#{replyUserId} and n.visible_status=1 and status=0 and q.delete_status=0 " +
            "ORDER BY q.createtime desc ")
    List<TaskVo> getNoAnswerTasks(@Param("replyUserId") Integer replyUserId);

    @Select("select DISTINCT n.question_id,u.nickname,q.createtime,q.title,q.status,q.page_views pageView,q.tag_names tagNames from notice n " +
            "left join question q on n.question_id=q.id " +
            "left join user u on n.user_id=u.id " +
            "where n.reply_user_id=#{replyUserId} and n.visible_status=1 and status=1 and q.delete_status=0 " +
            "ORDER BY q.createtime desc ")
    List<TaskVo> getUnSolveTasks(@Param("replyUserId") Integer replyUserId);

    @Select("select DISTINCT n.question_id,u.nickname,q.createtime,q.title,q.status,q.page_views pageView,q.tag_names tagNames from notice n " +
            "left join question q on n.question_id=q.id " +
            "left join user u on n.user_id=u.id " +
            "where n.reply_user_id=#{replyUserId} and n.visible_status=1 and status=2 and q.delete_status=0 " +
            "ORDER BY q.createtime desc ")
    List<TaskVo> getSolvedTasks(@Param("replyUserId") Integer replyUserId);
}
