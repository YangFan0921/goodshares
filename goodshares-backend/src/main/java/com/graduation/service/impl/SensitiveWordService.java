package com.graduation.service.impl;

import com.graduation.utils.SanitizeResult;
import com.graduation.utils.SensitiveWordTrie;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class SensitiveWordService {

    @Resource
    private SensitiveWordTrie sensitiveWordTrie;

    public SanitizeResult sanitizePlainText(String text) {
        return logAndReturn(sensitiveWordTrie.replacePlainText(text), "plain");
    }

    public SanitizeResult sanitizeRichText(String html) {
        return logAndReturn(sensitiveWordTrie.replaceRichText(html), "rich");
    }

    private SanitizeResult logAndReturn(SanitizeResult result, String type) {
        if (result.isHit()) {
            log.info("Sensitive words sanitized in {} text, matchCount={}", type, result.getMatchedWords().size());
        }
        return result;
    }
}
