package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.NoticeMapper;
import com.graduation.mapper.QuestionLikeMapper;
import com.graduation.mapper.QuestionMapper;
import com.graduation.mapper.QuestionTagMapper;
import com.graduation.mapper.UserCollectMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.mapper.UserQuestionMapper;
import com.graduation.model.Notice;
import com.graduation.model.Question;
import com.graduation.model.QuestionLike;
import com.graduation.model.QuestionTag;
import com.graduation.model.Tag;
import com.graduation.model.User;
import com.graduation.model.UserCollect;
import com.graduation.model.UserQuestion;
import com.graduation.service.ILikeService;
import com.graduation.service.IQuestionService;
import com.graduation.service.ITagService;
import com.graduation.service.IUserService;
import com.graduation.utils.SanitizeResult;
import com.graduation.utils.SchemaSupportService;
import com.graduation.vo.HotQuestionVo;
import com.graduation.vo.QuestionVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements IQuestionService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private QuestionTagMapper questionTagMapper;
    @Resource
    private UserQuestionMapper userQuestionMapper;
    @Resource
    private UserCollectMapper userCollectMapper;
    @Resource
    private NoticeMapper noticeMapper;
    @Resource
    private QuestionLikeMapper questionLikeMapper;
    @Resource
    private ITagService tagService;
    @Resource
    private IUserService userService;
    @Resource
    private ILikeService likeService;
    @Resource
    private SchemaSupportService schemaSupportService;
    @Resource
    private com.graduation.mapper.AnswerMapper answerMapper;
    @Resource
    private NoticeRealtimeService noticeRealtimeService;
    @Resource
    private HotQuestionCacheService hotQuestionCacheService;
    @Resource
    private SensitiveWordService sensitiveWordService;

    @Override
    public PageInfo<Question> getMyQuestions(String username, Integer pageNum, Integer pageSize) {
        User user = userMapper.findUserByUsername(username);
        QueryWrapper<Question> query = new QueryWrapper<>();
        query.eq("user_id", user.getId());
        query.eq("delete_status", 0);
        query.orderByDesc("createtime");
        PageHelper.startPage(pageNum, pageSize);
        List<Question> questionsList = questionMapper.selectList(query);
        fillTags(questionsList);
        return new PageInfo<>(questionsList);
    }

    @Override
    public PageInfo<Question> getClassroomQuestions(String username, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Question> allQuestions = questionMapper.getAllQuestions();
        fillTags(allQuestions);
        return new PageInfo<>(allQuestions);
    }

    @Transactional
    @Override
    public void saveQuestion(QuestionVo questionVo, String username) {
        User user = userMapper.findUserByUsername(username);
        String tagNames = joinNames(questionVo.getTagNames(), true, "Tags cannot be empty");
        SanitizeResult titleResult = sensitiveWordService.sanitizePlainText(questionVo.getTitle());
        SanitizeResult contentResult = sensitiveWordService.sanitizeRichText(questionVo.getContent());
        Question question = new Question()
                .setTitle(titleResult.getSanitizedText())
                .setContent(contentResult.getSanitizedText())
                .setUserNickName(user.getNickname())
                .setUserId(user.getId())
                .setCreatetime(LocalDateTime.now())
                .setStatus(Question.POSTED)
                .setPageViews(0)
                .setPublicStatus(0)
                .setDeleteStatus(0)
                .setTagNames(tagNames);
        int rows = questionMapper.insert(question);
        if (rows != 1) {
            throw new ServiceException("Failed to create question");
        }
        bindTags(question.getId(), questionVo.getTagNames());
        bindTeachersAndNotices(question, questionVo.getTeacherNickNames());
        hotQuestionCacheService.refreshQuestion(question.getId());
    }

    @Transactional
    @Override
    public void updateQuestion(String username, Integer questionId, QuestionVo questionVo) {
        User user = userMapper.findUserByUsername(username);
        Question question = questionMapper.selectById(questionId);
        if (question == null || !Objects.equals(question.getDeleteStatus(), 0)) {
            throw new ServiceException("Question not found");
        }
        if (!Objects.equals(user.getId(), question.getUserId())) {
            throw new ServiceException("You cannot edit this question");
        }
        String tagNames = joinNames(questionVo.getTagNames(), true, "Tags cannot be empty");
        SanitizeResult titleResult = sensitiveWordService.sanitizePlainText(questionVo.getTitle());
        SanitizeResult contentResult = sensitiveWordService.sanitizeRichText(questionVo.getContent());
        question.setTitle(titleResult.getSanitizedText())
                .setContent(contentResult.getSanitizedText())
                .setTagNames(tagNames);
        int rows = questionMapper.updateById(question);
        if (rows != 1) {
            throw new ServiceException("Failed to update question");
        }
        QueryWrapper<QuestionTag> tagQuery = new QueryWrapper<>();
        tagQuery.eq("question_id", questionId);
        questionTagMapper.delete(tagQuery);
        bindTags(questionId, questionVo.getTagNames());
        hotQuestionCacheService.refreshQuestion(questionId);
    }

    @Override
    public Integer countQuestionsByUserId(Integer userId) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("delete_status", 0);
        return questionMapper.selectCount(queryWrapper);
    }

    @Override
    public Integer collectQuestionsByUserId(Integer userId) {
        QueryWrapper<UserCollect> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        return userCollectMapper.selectCount(query);
    }

    @PreAuthorize("hasAuthority('ROLE_TEACHER')")
    @Override
    public PageInfo<Question> getTeacherQuestions(String username, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Question> allQuestions = questionMapper.getAllQuestions();
        fillTags(allQuestions);
        return new PageInfo<>(allQuestions);
    }

    @Override
    public Question getQuestionById(String username, Integer id) {
        User user = userMapper.findUserByUsername(username);
        Question question = questionMapper.selectById(id);
        if (question == null || !Objects.equals(question.getDeleteStatus(), 0)) {
            throw new ServiceException("Question not found");
        }
        question.setTags(tagName2Tags(question.getTagNames()));
        enrichQuestionInteractions(question, user.getId());
        return question;
    }

    @Override
    public List<HotQuestionVo> getHotQuestion(String username) {
        Integer limit = 10;
        List<HotQuestionVo> cached = hotQuestionCacheService.loadHotQuestions(limit);
        if (!cached.isEmpty()) {
            return cached;
        }
        List<HotQuestionVo> fallback = questionMapper.selectHotQuestions(limit);
        try {
            hotQuestionCacheService.preloadHotQuestions(questionMapper.selectHotQuestions(100));
        } catch (Exception ignored) {
        }
        return fallback;
    }

    @Override
    public int deleteQuestionById(String username, Integer id) {
        User user = userMapper.findUserByUsername(username);
        Question question = questionMapper.selectById(id);
        if (question == null || !Objects.equals(question.getDeleteStatus(), 0)) {
            throw new ServiceException("Question not found");
        }
        if (Objects.equals(user.getId(), question.getUserId())) {
            int rows = questionMapper.deleteQuestionById(id);
            if (rows > 0) {
                hotQuestionCacheService.evictQuestion(id);
            }
            return rows;
        }
        throw new ServiceException("You cannot delete this question");
    }

    @Transactional
    @Override
    public Integer likeQuestion(String username, Integer questionId) {
        ensureQuestionLikeWritable();
        User user = userMapper.findUserByUsername(username);
        Question question = questionMapper.selectById(questionId);
        if (question == null || !Objects.equals(question.getDeleteStatus(), 0)) {
            throw new ServiceException("Question not found");
        }
        QueryWrapper<QuestionLike> query = new QueryWrapper<>();
        query.eq("user_id", user.getId()).eq("question_id", questionId);
        try {
            boolean created = false;
            if (questionLikeMapper.selectCount(query) == 0) {
                QuestionLike questionLike = new QuestionLike()
                        .setUserId(user.getId())
                        .setQuestionId(questionId)
                        .setCreatetime(LocalDateTime.now());
                int rows = questionLikeMapper.insert(questionLike);
                if (rows != 1) {
                    throw new ServiceException("Failed to like question");
                }
                created = true;
            }
            if (created) {
                createQuestionLikeNotice(question, user);
            }
        } catch (BadSqlGrammarException e) {
            handleMissingQuestionLikeSchema(e);
        }
        return likeService.countQuestionLikes(questionId);
    }

    @Transactional
    @Override
    public Integer unlikeQuestion(String username, Integer questionId) {
        ensureQuestionLikeWritable();
        User user = userMapper.findUserByUsername(username);
        QueryWrapper<QuestionLike> query = new QueryWrapper<>();
        query.eq("user_id", user.getId()).eq("question_id", questionId);
        try {
            questionLikeMapper.delete(query);
        } catch (BadSqlGrammarException e) {
            handleMissingQuestionLikeSchema(e);
        }
        return likeService.countQuestionLikes(questionId);
    }

    @Override
    public PageInfo<Question> getRecommendedQuestions(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Question> recommended = questionMapper.selectRecommendedQuestions();
        fillTags(recommended);
        return new PageInfo<>(recommended);
    }

    @Override
    public PageInfo<Question> getFilteredQuestions(String statuses, String keyword, String tags, Integer pageNum,
            Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Question> filtered = questionMapper.selectFilteredQuestions(statuses, keyword, tags);
        fillTags(filtered);
        return new PageInfo<>(filtered);
    }

    @Override
    public com.graduation.vo.DashboardDataVo getDashboardData() {
        com.graduation.vo.DashboardDataVo vo = new com.graduation.vo.DashboardDataVo();

        // 1. 核心指标
        QueryWrapper<Question> qQw = new QueryWrapper<>();
        qQw.eq("delete_status", 0);
        vo.setTotalQuestions(questionMapper.selectCount(qQw));
        vo.setTotalAnswers(answerMapper.selectCount(new QueryWrapper<com.graduation.model.Answer>().eq("visible_status", 1)));
        vo.setTotalUsers(userMapper.selectCount(new QueryWrapper<>()));
        vo.setTodayNewQuestions(questionMapper.countTodayNewQuestions());

        // 2. 状态发布
        List<Map<String, Object>> statusDist = questionMapper.selectStatusDistribution();
        long posted = 0, solving = 0, solved = 0;
        for (Map<String, Object> map : statusDist) {
            Integer status = ((Number) map.get("status")).intValue();
            Long cnt = ((Number) map.get("cnt")).longValue();
            if (Question.POSTED.equals(status))
                posted = cnt;
            else if (Question.SOLVING.equals(status))
                solving = cnt;
            else if (Question.SOLVED.equals(status))
                solved = cnt;
        }
        vo.setPostedCount(posted);
        vo.setSolvingCount(solving);
        vo.setSolvedCount(solved);

        // 3. 标签 Top 10
        vo.setTagDistribution(questionMapper.selectTopTagsDistribution());

        // 4. 近7天趋势 (填充空缺日期)
        List<String> last7Days = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 6; i >= 0; i--) {
            last7Days.add(now.minusDays(i).format(java.time.format.DateTimeFormatter.ofPattern("MM-dd")));
        }
        vo.setDateLabels(last7Days);

        List<Map<String, Object>> qTrend = questionMapper.selectQuestionTrend();
        List<Map<String, Object>> aTrend = questionMapper.selectAnswerTrend();

        List<Long> qData = new ArrayList<>();
        List<Long> aData = new ArrayList<>();

        for (String dateStr : last7Days) {
            qData.add(findCountInTrend(qTrend, dateStr));
            aData.add(findCountInTrend(aTrend, dateStr));
        }
        vo.setQuestionTrend(qData);
        vo.setAnswerTrend(aData);

        return vo;
    }

    private Long findCountInTrend(List<Map<String, Object>> trend, String targetDate) {
        for (Map<String, Object> map : trend) {
            if (targetDate.equals(map.get("date_str"))) {
                return ((Number) map.get("cnt")).longValue();
            }
        }
        return 0L;
    }

    public List<Tag> tagName2Tags(String tagNames) {
        if (tagNames == null || tagNames.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String[] names = tagNames.split(",");
        Map<String, Tag> tagMap = tagService.getTagMap();
        List<Tag> tags = new ArrayList<>();
        for (String name : names) {
            Tag tag = tagMap.get(name);
            if (tag != null) {
                tags.add(tag);
            }
        }
        return tags;
    }

    private void fillTags(List<Question> questions) {
        for (Question question : questions) {
            question.setTags(tagName2Tags(question.getTagNames()));
        }
    }

    private void enrichQuestionInteractions(Question question, Integer currentUserId) {
        question.setLikeCount(likeService.countQuestionLikes(question.getId()));
        question.setCollectCount(likeService.countQuestionCollections(question.getId()));
        question.setLikedByCurrentUser(likeService.isQuestionLikedByUser(question.getId(), currentUserId));
        question.setCollectedByCurrentUser(likeService.isQuestionCollectedByUser(question.getId(), currentUserId));
    }

    private String joinNames(String[] names, boolean required, String emptyMessage) {
        if ((names == null || names.length == 0) && required) {
            throw new ServiceException(emptyMessage);
        }
        if (names == null || names.length == 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (String name : names) {
            if (name == null || name.trim().isEmpty()) {
                continue;
            }
            builder.append(name.trim()).append(",");
        }
        if (builder.length() == 0) {
            if (required) {
                throw new ServiceException(emptyMessage);
            }
            return "";
        }
        return builder.deleteCharAt(builder.length() - 1).toString();
    }

    private void bindTags(Integer questionId, String[] tagNames) {
        Map<String, Tag> tagMap = tagService.getTagMap();
        for (String tagName : tagNames) {
            Tag tag = tagMap.get(tagName);
            if (tag == null) {
                throw new ServiceException("Tag does not exist");
            }
            QuestionTag questionTag = new QuestionTag()
                    .setQuestionId(questionId)
                    .setTagId(tag.getId());
            int rows = questionTagMapper.insert(questionTag);
            if (rows != 1) {
                throw new ServiceException("Failed to bind tags");
            }
        }
    }

    private void bindTeachersAndNotices(Question question, String[] teacherNickNames) {
        if (teacherNickNames == null || teacherNickNames.length == 0) {
            return;
        }
        Map<String, User> teacherMap = userService.getTeacherMap();
        for (String nickName : teacherNickNames) {
            if (nickName == null || nickName.trim().isEmpty()) {
                continue;
            }
            User teacher = teacherMap.get(nickName);
            if (teacher == null) {
                throw new ServiceException("Assigned teacher does not exist");
            }
            UserQuestion userQuestion = new UserQuestion()
                    .setUserId(teacher.getId())
                    .setQuestionId(question.getId())
                    .setCreatetime(LocalDateTime.now());
            int relationRows = userQuestionMapper.insert(userQuestion);
            if (relationRows != 1) {
                throw new ServiceException("Failed to bind teacher");
            }
            if (!Objects.equals(question.getUserId(), teacher.getId())) {
                Notice notice = new Notice()
                        .setType(Notice.ASK_QUESTION)
                        .setQuestionId(question.getId())
                        .setCreatetime(question.getCreatetime())
                        .setUserId(question.getUserId())
                        .setReplyUserId(teacher.getId())
                        .setReadStatus(0);
                int noticeRows = noticeMapper.insert(notice);
                if (noticeRows != 1) {
                    throw new ServiceException("Failed to create notice");
                }
                noticeRealtimeService.pushNoticeCreated(notice.getId(), teacher.getId());
            }
        }
    }

    private void createQuestionLikeNotice(Question question, User actor) {
        if (Objects.equals(question.getUserId(), actor.getId())) {
            return;
        }
        if (!schemaSupportService.hasStructuredNoticeTargetColumns()) {
            schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "question like notice write");
            return;
        }
        try {
            Notice notice = new Notice()
                    .setType(Notice.QUESTION_LIKE)
                    .setQuestionId(question.getId())
                    .setCreatetime(LocalDateTime.now())
                    .setUserId(actor.getId())
                    .setReplyUserId(question.getUserId())
                    .setReadStatus(0);
            int rows = noticeMapper.insert(notice);
            if (rows == 1) {
                noticeRealtimeService.pushNoticeCreated(notice.getId(), question.getUserId());
            }
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "question like notice write");
                return;
            }
            throw e;
        }
    }

    private void ensureQuestionLikeWritable() {
        if (!schemaSupportService.hasQuestionLikeTable()) {
            schemaSupportService.warnFeatureUnavailable("question_like", "question like write");
            throw new ServiceException("当前数据库未完成点赞功能初始化");
        }
    }

    private void handleMissingQuestionLikeSchema(BadSqlGrammarException e) {
        if (schemaSupportService.isMissingSchemaException(e)) {
            schemaSupportService.warnFeatureUnavailable("question_like", "question like write");
            throw new ServiceException("当前数据库未完成点赞功能初始化");
        }
        throw e;
    }

    @Override
    public PageInfo<Question> getFollowingQuestions(String username, Integer pageNum, Integer pageSize) {
        com.graduation.model.User user = userMapper.findUserByUsername(username);
        if (user == null) {
            throw new com.graduation.exception.ServiceException("User not found");
        }
        com.github.pagehelper.PageHelper.startPage(pageNum, pageSize);
        List<Question> questions = questionMapper.selectFollowingQuestions(user.getId());
        fillTags(questions);
        return new com.github.pagehelper.PageInfo<>(questions);
    }
}
