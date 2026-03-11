package com.graduation.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@Component
@Slf4j
public class SensitiveWordTrie {

    private final Node root = new Node();

    @PostConstruct
    public void init() {
        ClassPathResource resource = new ClassPathResource("moderation/sensitive-words.txt");
        if (!resource.exists()) {
            log.warn("Sensitive word dictionary not found, moderation fallback to no-op");
            return;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String word = line.trim();
                if (!StringUtils.hasText(word) || word.startsWith("#")) {
                    continue;
                }
                addWord(word);
            }
        } catch (Exception e) {
            log.error("Failed to load sensitive word dictionary", e);
        }
    }

    public SanitizeResult replacePlainText(String text) {
        if (!StringUtils.hasText(text)) {
            return new SanitizeResult().setSanitizedText(text == null ? "" : text);
        }
        StringBuilder output = new StringBuilder();
        Set<String> matchedWords = new LinkedHashSet<>();
        int index = 0;
        while (index < text.length()) {
            Match match = findLongestMatch(text, index);
            if (match == null) {
                output.append(text.charAt(index));
                index++;
                continue;
            }
            output.append("***");
            matchedWords.add(match.word);
            index += match.length;
        }
        return new SanitizeResult()
                .setSanitizedText(output.toString())
                .setHit(!matchedWords.isEmpty())
                .setMatchedWords(matchedWords);
    }

    public SanitizeResult replaceRichText(String html) {
        if (!StringUtils.hasText(html)) {
            return new SanitizeResult().setSanitizedText(html == null ? "" : html);
        }
        StringBuilder output = new StringBuilder();
        StringBuilder textBuffer = new StringBuilder();
        Set<String> matchedWords = new LinkedHashSet<>();
        boolean inTag = false;
        for (int i = 0; i < html.length(); i++) {
            char ch = html.charAt(i);
            if (ch == '<') {
                flushTextBuffer(output, textBuffer, matchedWords);
                inTag = true;
                output.append(ch);
                continue;
            }
            if (ch == '>') {
                inTag = false;
                output.append(ch);
                continue;
            }
            if (inTag) {
                output.append(ch);
            } else {
                textBuffer.append(ch);
            }
        }
        flushTextBuffer(output, textBuffer, matchedWords);
        return new SanitizeResult()
                .setSanitizedText(output.toString())
                .setHit(!matchedWords.isEmpty())
                .setMatchedWords(matchedWords);
    }

    private void flushTextBuffer(StringBuilder output, StringBuilder textBuffer, Set<String> matchedWords) {
        if (textBuffer.length() == 0) {
            return;
        }
        SanitizeResult result = replacePlainText(textBuffer.toString());
        output.append(result.getSanitizedText());
        matchedWords.addAll(result.getMatchedWords());
        textBuffer.setLength(0);
    }

    private Match findLongestMatch(String text, int start) {
        Node current = root;
        Match longest = null;
        for (int i = start; i < text.length(); i++) {
            current = current.children.get(text.charAt(i));
            if (current == null) {
                break;
            }
            if (current.wordEnd) {
                longest = new Match(i - start + 1, text.substring(start, i + 1));
            }
        }
        return longest;
    }

    private void addWord(String word) {
        Node current = root;
        for (int i = 0; i < word.length(); i++) {
            current = current.children.computeIfAbsent(word.charAt(i), key -> new Node());
        }
        current.wordEnd = true;
    }

    private static class Node {
        private final Map<Character, Node> children = new HashMap<>();
        private boolean wordEnd;
    }

    private static class Match {
        private final int length;
        private final String word;

        private Match(int length, String word) {
            this.length = length;
            this.word = word;
        }
    }
}
