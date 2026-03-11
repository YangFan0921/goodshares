package com.graduation.service.impl;

import com.graduation.mapper.AnswerMapper;
import com.graduation.mapper.CommentMapper;
import com.graduation.mapper.QuestionMapper;
import com.graduation.model.Question;
import com.graduation.vo.HotQuestionVo;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class HotQuestionCacheService {

    private static final String HOT_QUESTION_ZSET_KEY = "hot:questions:zset";
    private static final String HOT_QUESTION_HASH_PREFIX = "hot:question:";

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private AnswerMapper answerMapper;
    @Resource
    private CommentMapper commentMapper;

    public List<HotQuestionVo> loadHotQuestions(int limit) {
        try {
            Set<String> ids = stringRedisTemplate.opsForZSet().reverseRange(HOT_QUESTION_ZSET_KEY, 0, limit - 1);
            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }
            List<HotQuestionVo> result = new ArrayList<>();
            for (String id : ids) {
                Map<Object, Object> values = stringRedisTemplate.opsForHash().entries(questionKey(id));
                if (values == null || values.isEmpty()) {
                    return Collections.emptyList();
                }
                result.add(toHotQuestionVo(values));
            }
            return result;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public void preloadHotQuestions(List<HotQuestionVo> hotQuestions) {
        if (hotQuestions == null || hotQuestions.isEmpty()) {
            return;
        }
        try {
            for (HotQuestionVo hotQuestion : hotQuestions) {
                cacheHotQuestion(hotQuestion);
            }
        } catch (Exception ignored) {
        }
    }

    public void refreshQuestion(Integer questionId) {
        if (questionId == null) {
            return;
        }
        try {
            Question question = questionMapper.selectById(questionId);
            if (question == null || !Integer.valueOf(0).equals(question.getDeleteStatus())) {
                evictQuestion(questionId);
                return;
            }
            Integer pageViews = safeNumber(question.getPageViews());
            Integer countAnswer = safeNumber(answerMapper.countByQuestionId(questionId));
            Integer countComment = safeNumber(commentMapper.countByQuestionId(questionId));
            Integer answerLikeSum = safeNumber(answerMapper.sumLikesByQuestionId(questionId));
            LocalDateTime lastAnswerTime = answerMapper.maxCreateTimeByQuestionId(questionId);
            LocalDateTime lastCommentTime = commentMapper.maxCreateTimeByQuestionId(questionId);
            LocalDateTime lastActivityTime = latestTime(question.getCreatetime(), lastAnswerTime, lastCommentTime);
            HotQuestionVo hotQuestion = new HotQuestionVo()
                    .setId(question.getId())
                    .setTitle(question.getTitle())
                    .setStatus(question.getStatus())
                    .setPageViews(pageViews)
                    .setCountAnswer(countAnswer)
                    .setCountComment(countComment)
                    .setAnswerLikeSum(answerLikeSum)
                    .setLastActivityTime(lastActivityTime)
                    .setHotScore(calculateHotScore(pageViews, countAnswer, countComment, answerLikeSum,
                            question.getStatus(), lastActivityTime));
            cacheHotQuestion(hotQuestion);
        } catch (Exception ignored) {
        }
    }

    public void evictQuestion(Integer questionId) {
        if (questionId == null) {
            return;
        }
        try {
            stringRedisTemplate.delete(questionKey(questionId));
            stringRedisTemplate.opsForZSet().remove(HOT_QUESTION_ZSET_KEY, String.valueOf(questionId));
        } catch (Exception ignored) {
        }
    }

    private void cacheHotQuestion(HotQuestionVo hotQuestion) {
        String member = String.valueOf(hotQuestion.getId());
        Map<String, String> values = new HashMap<>();
        values.put("id", member);
        values.put("title", hotQuestion.getTitle() == null ? "" : hotQuestion.getTitle());
        values.put("status", String.valueOf(safeNumber(hotQuestion.getStatus())));
        values.put("pageViews", String.valueOf(safeNumber(hotQuestion.getPageViews())));
        values.put("countAnswer", String.valueOf(safeNumber(hotQuestion.getCountAnswer())));
        values.put("countComment", String.valueOf(safeNumber(hotQuestion.getCountComment())));
        values.put("answerLikeSum", String.valueOf(safeNumber(hotQuestion.getAnswerLikeSum())));
        values.put("lastActivityTime", hotQuestion.getLastActivityTime() == null ? "" : hotQuestion.getLastActivityTime().toString());
        values.put("hotScore", String.valueOf(hotQuestion.getHotScore() == null ? 0D : hotQuestion.getHotScore()));
        stringRedisTemplate.opsForHash().putAll(questionKey(member), values);
        stringRedisTemplate.opsForZSet().add(HOT_QUESTION_ZSET_KEY, member, hotQuestion.getHotScore() == null ? 0D : hotQuestion.getHotScore());
    }

    private HotQuestionVo toHotQuestionVo(Map<Object, Object> values) {
        HotQuestionVo hotQuestionVo = new HotQuestionVo();
        hotQuestionVo.setId(parseInteger(values.get("id")));
        hotQuestionVo.setTitle(String.valueOf(values.get("title")));
        hotQuestionVo.setStatus(parseInteger(values.get("status")));
        hotQuestionVo.setPageViews(parseInteger(values.get("pageViews")));
        hotQuestionVo.setCountAnswer(parseInteger(values.get("countAnswer")));
        hotQuestionVo.setCountComment(parseInteger(values.get("countComment")));
        hotQuestionVo.setAnswerLikeSum(parseInteger(values.get("answerLikeSum")));
        hotQuestionVo.setLastActivityTime(parseDateTime(values.get("lastActivityTime")));
        hotQuestionVo.setHotScore(parseDouble(values.get("hotScore")));
        return hotQuestionVo;
    }

    private Double calculateHotScore(Integer pageViews, Integer countAnswer, Integer countComment, Integer answerLikeSum,
            Integer status, LocalDateTime lastActivityTime) {
        double base = safeNumber(pageViews)
                + safeNumber(countAnswer) * 18
                + safeNumber(countComment) * 8
                + safeNumber(answerLikeSum) * 6
                + statusWeight(status);
        LocalDateTime activityTime = lastActivityTime == null ? LocalDateTime.now() : lastActivityTime;
        long hours = Math.max(0, Duration.between(activityTime, LocalDateTime.now()).toHours());
        double factor = activityFactor(hours);
        return Math.round(base * factor * 100D) / 100D;
    }

    private int statusWeight(Integer status) {
        if (Question.SOLVING.equals(status)) {
            return 6;
        }
        if (Question.SOLVED.equals(status)) {
            return 12;
        }
        return 0;
    }

    private double activityFactor(long hours) {
        if (hours <= 24) {
            return 1.60D;
        }
        if (hours <= 72) {
            return 1.35D;
        }
        if (hours <= 168) {
            return 1.15D;
        }
        if (hours <= 720) {
            return 1.00D;
        }
        return 0.85D;
    }

    private LocalDateTime latestTime(LocalDateTime... times) {
        LocalDateTime latest = null;
        for (LocalDateTime time : times) {
            if (time == null) {
                continue;
            }
            if (latest == null || time.isAfter(latest)) {
                latest = time;
            }
        }
        return latest;
    }

    private Integer safeNumber(Integer value) {
        return value == null ? 0 : value;
    }

    private Integer parseInteger(Object value) {
        return value == null ? 0 : Integer.parseInt(String.valueOf(value));
    }

    private Double parseDouble(Object value) {
        return value == null ? 0D : Double.parseDouble(String.valueOf(value));
    }

    private LocalDateTime parseDateTime(Object value) {
        String text = value == null ? "" : String.valueOf(value);
        return text.isEmpty() ? null : LocalDateTime.parse(text);
    }

    private String questionKey(Object questionId) {
        return HOT_QUESTION_HASH_PREFIX + questionId;
    }
}
