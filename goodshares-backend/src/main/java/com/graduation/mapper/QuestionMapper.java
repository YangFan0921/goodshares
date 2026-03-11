package com.graduation.mapper;

import com.graduation.model.Question;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.vo.HotQuestionVo;
import com.graduation.vo.RecentQuestionItemVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author graduation.com
 * @since 2023-03-02
 */
@Repository
public interface QuestionMapper extends BaseMapper<Question> {

        @Select("SELECT q.* FROM question q " +
                        "WHERE q.delete_status=0 " +
                        "ORDER BY q.createtime DESC")
        List<Question> getAllQuestions();

        // 不再按 classroom 过滤，所有用户可见全部问题

        @Update("update question set status=#{status} where id=#{questionId}")
        Integer updateStatus(@Param("status") Integer status, @Param("questionId") Integer questionId);

        List<HotQuestionVo> selectHotQuestions(@Param("limit") Integer limit);

        List<Question> selectRecommendedQuestions();

        List<Question> selectFilteredQuestions(@Param("statuses") String statuses,
                        @Param("keyword") String keyword,
                        @Param("tags") String tags);

        @Select("select q.* from question q join user_follow f on q.user_id = f.follow_user_id " +
                        "where f.user_id = #{userId} and q.delete_status = 0 order by q.createtime desc")
        List<Question> selectFollowingQuestions(@Param("userId") Integer userId);

        @Select("select count(1) from answer where quest_id=#{questId}")
        Integer countAnswer(Integer questId);

        @Select("select count(1) from question_like where question_id=#{questionId}")
        Integer countLikes(@Param("questionId") Integer questionId);

        @Select("select count(1) from user_collect where question_id=#{questionId}")
        Integer countCollections(@Param("questionId") Integer questionId);

        @Select("select id, title, status, createtime " +
                        "from question " +
                        "where user_id=#{userId} and delete_status=0 " +
                        "order by createtime desc " +
                        "limit #{limit}")
        List<RecentQuestionItemVo> selectRecentQuestionsByUserId(@Param("userId") Integer userId,
                        @Param("limit") Integer limit);

        @Update("update question set delete_status=1 where  id=#{questionId}")
        Integer deleteQuestionById(@Param("questionId") Integer questionId);

        @Select("select count(1) from question where delete_status=0 and DATE(createtime) = CURDATE()")
        Long countTodayNewQuestions();

        @Select("select DATE_FORMAT(createtime, '%m-%d') as date_str, count(1) as cnt " +
                        "from question where delete_status=0 and createtime >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
                        "group by date_str order by date_str")
        List<java.util.Map<String, Object>> selectQuestionTrend();

        @Select("select DATE_FORMAT(createtime, '%m-%d') as date_str, count(1) as cnt " +
                        "from answer where visible_status=1 and createtime >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
                        "group by date_str order by date_str")
        List<java.util.Map<String, Object>> selectAnswerTrend();

        @Select("select status, count(1) as cnt from question where delete_status=0 group by status")
        List<java.util.Map<String, Object>> selectStatusDistribution();

        @Select("SELECT t.name as tag_name, COUNT(qt.question_id) as cnt " +
                        "FROM tag t " +
                        "JOIN question_tag qt ON t.id = qt.tag_id " +
                        "JOIN question q ON qt.question_id = q.id AND q.delete_status = 0 " +
                        "GROUP BY t.id, t.name " +
                        "ORDER BY cnt DESC LIMIT 10")
        List<java.util.Map<String, Object>> selectTopTagsDistribution();
}
