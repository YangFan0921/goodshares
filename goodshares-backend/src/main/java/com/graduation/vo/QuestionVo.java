package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

@Data
@Accessors(chain = true)
public class QuestionVo implements Serializable {

    @NotBlank(message = "标题不能为空")
    @Pattern(regexp = "^.{3,50}$", message = "标题要求 3~50 个字符")
    private String title;

    @NotEmpty(message = "至少选择一个标签")
    private String[] tagNames = {};

    private String[] teacherNicknames = {};

    @NotBlank(message = "问题内容不能为空")
    private String content;

    public String[] getTeacherNickNames() {
        return teacherNicknames == null ? new String[]{} : teacherNicknames;
    }

    public void setTeacherNickNames(String[] teacherNickNames) {
        this.teacherNicknames = teacherNickNames == null ? new String[]{} : teacherNickNames;
    }
}
