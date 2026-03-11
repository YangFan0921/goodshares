package com.graduation.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.sql.SQLSyntaxErrorException;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class SchemaSupportService {

    @Resource
    private JdbcTemplate jdbcTemplate;

    private final Set<String> warnedFeatures = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    private volatile boolean initialized;
    private volatile String schemaName;
    private volatile boolean questionLikeTable;
    private volatile boolean answerLikeTable;
    private volatile boolean userFollowTable;
    private volatile boolean noticeAnswerIdColumn;
    private volatile boolean noticeCommentIdColumn;

    @PostConstruct
    public void init() {
        refreshSupport();
    }

    public boolean hasQuestionLikeTable() {
        ensureInitialized();
        return questionLikeTable;
    }

    public boolean hasAnswerLikeTable() {
        ensureInitialized();
        return answerLikeTable;
    }

    public boolean hasUserFollowTable() {
        ensureInitialized();
        return userFollowTable;
    }

    public boolean hasNoticeAnswerIdColumn() {
        ensureInitialized();
        return noticeAnswerIdColumn;
    }

    public boolean hasNoticeCommentIdColumn() {
        ensureInitialized();
        return noticeCommentIdColumn;
    }

    public boolean hasStructuredNoticeTargetColumns() {
        ensureInitialized();
        return noticeAnswerIdColumn && noticeCommentIdColumn;
    }

    public boolean isMissingSchemaException(Throwable throwable) {
        Throwable cursor = throwable;
        while (cursor != null) {
            if (cursor instanceof SQLSyntaxErrorException || cursor instanceof BadSqlGrammarException) {
                String message = cursor.getMessage();
                if (isMissingSchemaMessage(message)) {
                    return true;
                }
            }
            if (isMissingSchemaMessage(cursor.getMessage())) {
                return true;
            }
            cursor = cursor.getCause();
        }
        return false;
    }

    public void warnFeatureUnavailable(String schemaItem, String feature) {
        String key = schemaItem + "|" + feature;
        if (warnedFeatures.add(key)) {
            log.warn("Database schema item '{}' is missing, feature '{}' is running in degraded mode. Execute docs/sql/interaction-schema.sql against the current database.", schemaItem, feature);
        }
    }

    private synchronized void refreshSupport() {
        if (initialized) {
            return;
        }
        try {
            schemaName = jdbcTemplate.queryForObject("select database()", String.class);
            if (!StringUtils.hasText(schemaName)) {
                markAllUnsupported();
                initialized = true;
                log.warn("Unable to determine current database schema. Interaction features will run in degraded mode.");
                return;
            }
            questionLikeTable = tableExists("question_like");
            answerLikeTable = tableExists("answer_like");
            userFollowTable = tableExists("user_follow");
            noticeAnswerIdColumn = columnExists("notice", "answer_id");
            noticeCommentIdColumn = columnExists("notice", "comment_id");
            initialized = true;
            logMissingSupports();
        } catch (Exception e) {
            markAllUnsupported();
            initialized = true;
            log.warn("Failed to inspect database schema support. Interaction features will run in degraded mode.", e);
        }
    }

    private void ensureInitialized() {
        if (!initialized) {
            refreshSupport();
        }
    }

    private boolean tableExists(String tableName) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(1) from information_schema.tables where table_schema=? and table_name=?",
                Integer.class,
                schemaName,
                tableName
        );
        return count != null && count > 0;
    }

    private boolean columnExists(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(1) from information_schema.columns where table_schema=? and table_name=? and column_name=?",
                Integer.class,
                schemaName,
                tableName,
                columnName
        );
        return count != null && count > 0;
    }

    private void markAllUnsupported() {
        questionLikeTable = false;
        answerLikeTable = false;
        userFollowTable = false;
        noticeAnswerIdColumn = false;
        noticeCommentIdColumn = false;
    }

    private void logMissingSupports() {
        if (!questionLikeTable) {
            warnFeatureUnavailable("question_like", "question like");
        }
        if (!answerLikeTable) {
            warnFeatureUnavailable("answer_like", "answer like");
        }
        if (!userFollowTable) {
            warnFeatureUnavailable("user_follow", "user follow");
        }
        if (!noticeAnswerIdColumn) {
            warnFeatureUnavailable("notice.answer_id", "notice structured targets");
        }
        if (!noticeCommentIdColumn) {
            warnFeatureUnavailable("notice.comment_id", "notice structured targets");
        }
    }

    private boolean isMissingSchemaMessage(String message) {
        return message != null && (message.contains("doesn't exist") || message.contains("Unknown column"));
    }
}
