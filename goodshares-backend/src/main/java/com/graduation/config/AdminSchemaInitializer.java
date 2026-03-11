package com.graduation.config;

import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

@Component
public class AdminSchemaInitializer {

    @Resource
    private DataSource dataSource;

    @PostConstruct
    public void init() {
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            ensureColumnIfTableExists(conn, stmt, "question", "visibility_note", "ALTER TABLE question ADD COLUMN visibility_note varchar(255) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "question", "visibility_updated_by", "ALTER TABLE question ADD COLUMN visibility_updated_by int(11) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "question", "visibility_updated_at", "ALTER TABLE question ADD COLUMN visibility_updated_at datetime DEFAULT NULL");

            ensureColumnIfTableExists(conn, stmt, "article", "visibility_note", "ALTER TABLE article ADD COLUMN visibility_note varchar(255) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "article", "visibility_updated_by", "ALTER TABLE article ADD COLUMN visibility_updated_by int(11) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "article", "visibility_updated_at", "ALTER TABLE article ADD COLUMN visibility_updated_at datetime DEFAULT NULL");

            ensureColumnIfTableExists(conn, stmt, "answer", "visible_status", "ALTER TABLE answer ADD COLUMN visible_status tinyint(1) NOT NULL DEFAULT 1");
            ensureColumnIfTableExists(conn, stmt, "answer", "visibility_note", "ALTER TABLE answer ADD COLUMN visibility_note varchar(255) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "answer", "visibility_updated_by", "ALTER TABLE answer ADD COLUMN visibility_updated_by int(11) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "answer", "visibility_updated_at", "ALTER TABLE answer ADD COLUMN visibility_updated_at datetime DEFAULT NULL");

            ensureColumnIfTableExists(conn, stmt, "comment", "visible_status", "ALTER TABLE comment ADD COLUMN visible_status tinyint(1) NOT NULL DEFAULT 1");
            ensureColumnIfTableExists(conn, stmt, "comment", "visibility_note", "ALTER TABLE comment ADD COLUMN visibility_note varchar(255) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "comment", "visibility_updated_by", "ALTER TABLE comment ADD COLUMN visibility_updated_by int(11) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "comment", "visibility_updated_at", "ALTER TABLE comment ADD COLUMN visibility_updated_at datetime DEFAULT NULL");

            ensureColumnIfTableExists(conn, stmt, "article_comment", "visible_status", "ALTER TABLE article_comment ADD COLUMN visible_status tinyint(1) NOT NULL DEFAULT 1");
            ensureColumnIfTableExists(conn, stmt, "article_comment", "visibility_note", "ALTER TABLE article_comment ADD COLUMN visibility_note varchar(255) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "article_comment", "visibility_updated_by", "ALTER TABLE article_comment ADD COLUMN visibility_updated_by int(11) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "article_comment", "visibility_updated_at", "ALTER TABLE article_comment ADD COLUMN visibility_updated_at datetime DEFAULT NULL");

            ensureColumnIfTableExists(conn, stmt, "private_message", "visible_status", "ALTER TABLE private_message ADD COLUMN visible_status tinyint(1) NOT NULL DEFAULT 1");
            ensureColumnIfTableExists(conn, stmt, "private_message", "admin_note", "ALTER TABLE private_message ADD COLUMN admin_note varchar(255) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "private_message", "admin_updated_by", "ALTER TABLE private_message ADD COLUMN admin_updated_by int(11) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "private_message", "admin_updated_at", "ALTER TABLE private_message ADD COLUMN admin_updated_at datetime DEFAULT NULL");

            ensureColumnIfTableExists(conn, stmt, "notice", "visible_status", "ALTER TABLE notice ADD COLUMN visible_status tinyint(1) NOT NULL DEFAULT 1");
            ensureColumnIfTableExists(conn, stmt, "notice", "admin_note", "ALTER TABLE notice ADD COLUMN admin_note varchar(255) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "notice", "admin_updated_by", "ALTER TABLE notice ADD COLUMN admin_updated_by int(11) DEFAULT NULL");
            ensureColumnIfTableExists(conn, stmt, "notice", "admin_updated_at", "ALTER TABLE notice ADD COLUMN admin_updated_at datetime DEFAULT NULL");
        } catch (Exception ignored) {
        }
    }

    private void ensureColumnIfTableExists(Connection conn, Statement stmt, String tableName, String columnName, String ddl) throws Exception {
        if (!hasTable(conn, tableName)) {
            return;
        }
        if (hasColumn(conn, tableName, columnName)) {
            return;
        }
        stmt.execute(ddl);
    }

    private boolean hasTable(Connection conn, String tableName) throws Exception {
        DatabaseMetaData metaData = conn.getMetaData();
        try (ResultSet tables = metaData.getTables(conn.getCatalog(), null, tableName, new String[] { "TABLE" })) {
            return tables.next();
        }
    }

    private boolean hasColumn(Connection conn, String tableName, String columnName) throws Exception {
        DatabaseMetaData metaData = conn.getMetaData();
        try (ResultSet columns = metaData.getColumns(conn.getCatalog(), null, tableName, columnName)) {
            return columns.next();
        }
    }
}
