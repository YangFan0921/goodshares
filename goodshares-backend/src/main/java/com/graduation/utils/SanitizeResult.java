package com.graduation.utils;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.LinkedHashSet;
import java.util.Set;

@Data
@Accessors(chain = true)
public class SanitizeResult {
    private String sanitizedText;
    private boolean hit;
    private Set<String> matchedWords = new LinkedHashSet<>();
}
