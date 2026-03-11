package com.graduation.vo;

import com.graduation.model.Tag;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class KnowledgeZoneVo {
    private String zoneName;
    private String icon;
    private String description;
    private List<Tag> tags;
}
