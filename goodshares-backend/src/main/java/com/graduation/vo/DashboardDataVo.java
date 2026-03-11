package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

@Data
@Accessors(chain = true)
public class DashboardDataVo {
    // 核心指标
    private long totalQuestions;
    private long totalAnswers;
    private long totalUsers;
    private long todayNewQuestions;

    // 趋势数据 (最近7天)
    private List<String> dateLabels;
    private List<Long> questionTrend;
    private List<Long> answerTrend;

    // 解决率分布
    private long postedCount; // 待解决 (0)
    private long solvingCount; // 解决中 (1)
    private long solvedCount; // 已解决 (2)

    // 热门标签分布 Top 10
    private List<Map<String, Object>> tagDistribution;
}
