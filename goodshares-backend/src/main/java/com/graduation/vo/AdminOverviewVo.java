package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
@Accessors(chain = true)
public class AdminOverviewVo implements Serializable {

    private Integer totalQuestions;
    private Integer totalAnswers;
    private Integer totalUsers;
    private Long todayNewQuestions;
    private Integer pendingReports;
    private Integer lockedUsers;
    private Integer disabledUsers;
    private Integer hiddenQuestions;
    private Integer hiddenArticles;
    private Integer hiddenAnswers;
    private Integer hiddenComments;
    private Integer hiddenArticleComments;
    private List<String> dateLabels = new ArrayList<>();
    private List<Long> questionTrend = new ArrayList<>();
    private List<Long> answerTrend = new ArrayList<>();
    private List<Map<String, Object>> tagDistribution = new ArrayList<>();
    private List<Map<String, Object>> statusDistribution = new ArrayList<>();
}
