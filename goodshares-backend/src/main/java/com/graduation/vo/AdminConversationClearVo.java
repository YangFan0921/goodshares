package com.graduation.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class AdminConversationClearVo implements Serializable {

    @NotNull(message = "userAId is required")
    private Integer userAId;

    @NotNull(message = "userBId is required")
    private Integer userBId;

    private String note;
}
