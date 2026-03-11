package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class AdminArticleItemVo implements Serializable {

    private Integer id;
    private String title;
    private String content;
    private Integer userId;
    private String userNickName;
    private Integer status;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private LocalDateTime createtime;
    private LocalDateTime updatetime;
}
