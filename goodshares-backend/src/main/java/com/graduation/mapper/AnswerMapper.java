package com.graduation.mapper;

import com.graduation.model.Answer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.vo.RecentAnswerItemVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author graduation.com
 * @since 2023-03-02
 */
@Repository
public interface AnswerMapper extends BaseMapper<Answer> {

    // 按问题id查询包含所有评论的回答list
    // 方法名和xml文件对应
    List<Answer> findAnswersWithCommentsByQuestionId(Long id);

    //修改指定id的回答的采纳状态
    @Update("update answer set accept_status=#{acceptStatus} where id=#{answerId}")
    Integer updateAcceptStatus(@Param("acceptStatus")Integer acceptStatus, @Param("answerId") Long answerId);

    @Update("update answer set like_count=like_count+#{delta} where id=#{answerId}")
    Integer updateLikeCount(@Param("answerId") Long answerId, @Param("delta") Integer delta);

    @Select("select count(1) from answer where quest_id=#{questionId} and visible_status=1")
    Integer countByQuestionId(@Param("questionId") Integer questionId);

    @Select("select coalesce(sum(like_count), 0) from answer where quest_id=#{questionId} and visible_status=1")
    Integer sumLikesByQuestionId(@Param("questionId") Integer questionId);

    @Select("select max(createtime) from answer where quest_id=#{questionId} and visible_status=1")
    java.time.LocalDateTime maxCreateTimeByQuestionId(@Param("questionId") Integer questionId);

    @Select("select count(1) from answer where user_id=#{userId} and visible_status=1")
    Integer countByUserId(@Param("userId") Integer userId);

    @Select("select a.id, q.id questionId, q.title questionTitle, a.content snippet, " +
            "a.createtime, a.like_count likeCount, a.accept_status acceptStatus " +
            "from answer a " +
            "inner join question q on q.id=a.quest_id " +
            "where a.user_id=#{userId} and q.delete_status=0 and a.visible_status=1 " +
            "order by a.createtime desc " +
            "limit #{limit}")
    List<RecentAnswerItemVo> selectRecentAnswersByUserId(@Param("userId") Integer userId,
                                                         @Param("limit") Integer limit);

    @Select("select DATE_FORMAT(createtime, '%m-%d') as date_str, count(1) as cnt " +
            "from answer where visible_status=1 and createtime >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
            "group by date_str order by date_str")
    List<java.util.Map<String, Object>> selectAnswerTrend();

}
