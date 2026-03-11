package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class AdminQuestionItemVo implements Serializable {

    private Integer id;
    private String title;
    private String content;
    private Integer userId;
    private String userNickName;
    private Integer status;
    private Integer deleteStatus;
    private String tagNames;
    private LocalDateTime createtime;
    private LocalDateTime modifytime;
}
