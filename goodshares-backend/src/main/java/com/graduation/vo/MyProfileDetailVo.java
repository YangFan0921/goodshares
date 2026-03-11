package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class MyProfileDetailVo implements Serializable {

    private Integer id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String sex;
    private LocalDate birthday;
    private String selfIntroduction;
    private Integer type;
    private Integer questionCount;
    private Integer answerCount;
    private Integer commentCount;
    private Integer collectionCount;
    private Integer followingCount;
    private Integer followerCount;
    private List<RecentQuestionItemVo> recentQuestions = new ArrayList<>();
    private List<RecentAnswerItemVo> recentAnswers = new ArrayList<>();
}
