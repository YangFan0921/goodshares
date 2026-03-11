package com.graduation.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArticleVo {
    private Integer id;
    private String title;
    private String coverImage;
    private String content; // 列表获取时可能裁剪为摘要
    private Integer userId;
    private String userNickName;
    private String userAvatarUrl;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private LocalDateTime createtime;
    private Boolean likedByCurrentUser;
    private Boolean collectedByCurrentUser;
}
