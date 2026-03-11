package com.graduation.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class AdminUserRoleUpdateVo implements Serializable {

    @NotBlank(message = "role is required")
    private String role;
}
