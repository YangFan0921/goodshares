package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class AdminArticleCommentItemVo implements Serializable {

    private Integer id;
    private Integer articleId;
    private String articleTitle;
    private Integer userId;
    private String userNickName;
    private String content;
    private Integer visibleStatus;
    private Integer likeCount;
    private LocalDateTime createtime;
}
