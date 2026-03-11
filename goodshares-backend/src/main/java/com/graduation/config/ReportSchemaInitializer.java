package com.graduation.config;

import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@Component
public class ReportSchemaInitializer {

    @Resource
    private DataSource dataSource;

    @PostConstruct
    public void init() {
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS `content_report` (" +
                    "`id` bigint(20) NOT NULL AUTO_INCREMENT," +
                    "`reporter_id` int(11) NOT NULL," +
                    "`target_type` varchar(32) NOT NULL," +
                    "`target_id` bigint(20) NOT NULL," +
                    "`target_owner_id` int(11) NOT NULL," +
                    "`reason` varchar(500) NOT NULL," +
                    "`status` varchar(16) NOT NULL DEFAULT 'PENDING'," +
                    "`audit_note` varchar(500) DEFAULT NULL," +
                    "`audited_by` int(11) DEFAULT NULL," +
                    "`audited_at` datetime DEFAULT NULL," +
                    "`createtime` datetime DEFAULT CURRENT_TIMESTAMP," +
                    "PRIMARY KEY (`id`)," +
                    "UNIQUE KEY `uk_report_unique` (`reporter_id`,`target_type`,`target_id`)," +
                    "KEY `idx_target` (`target_type`,`target_id`)," +
                    "KEY `idx_status` (`status`,`createtime`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        } catch (Exception ignored) {
        }
    }
}
