package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class AdminUserItemVo implements Serializable {

    private Integer id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private Integer type;
    private Integer enabled;
    private Integer locked;
    private Integer classroomId;
    private LocalDateTime createtime;
    private String roleNames;
    private List<String> roles = new ArrayList<>();
}
