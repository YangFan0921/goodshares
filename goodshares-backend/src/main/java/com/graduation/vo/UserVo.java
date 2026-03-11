package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class UserVo implements Serializable {

    private Integer id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private int questions;
    private int collections;
    private int followingCount;
    private int followerCount;
    private Integer type;
}
