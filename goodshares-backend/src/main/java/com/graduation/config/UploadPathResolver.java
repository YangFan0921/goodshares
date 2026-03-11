package com.graduation.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@Slf4j
public class UploadPathResolver {

    private File uploadDir;

    @PostConstruct
    public void init() {
        this.uploadDir = resolveUploadDir();
        this.uploadDir.mkdirs();
        log.info("Resolved upload directory: {}", uploadDir.getAbsolutePath());
    }

    public File getUploadDir() {
        return uploadDir;
    }

    public String getUploadDirPath() {
        return uploadDir.getAbsolutePath();
    }

    public String getResourceLocation() {
        String normalized = uploadDir.getAbsolutePath().replace("\\", "/");
        if (!normalized.endsWith("/")) {
            normalized += "/";
        }
        return "file:" + normalized;
    }

    private File resolveUploadDir() {
        Path current = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
        Path cursor = current;
        while (cursor != null) {
            if (isGoodsharesRoot(cursor)) {
                return cursor.resolve("upload").toFile();
            }
            cursor = cursor.getParent();
        }

        if ("goodshares-backend".equalsIgnoreCase(current.getFileName().toString()) && current.getParent() != null) {
            return current.getParent().resolve("upload").toFile();
        }
        return current.resolve("upload").toFile();
    }

    private boolean isGoodsharesRoot(Path path) {
        String name = path.getFileName() == null ? "" : path.getFileName().toString();
        boolean hasBackend = path.resolve("goodshares-backend").toFile().isDirectory();
        boolean hasFrontend = path.resolve("goodshares-frontend").toFile().isDirectory();
        return (hasBackend && hasFrontend) || ("goodshares".equalsIgnoreCase(name) && hasBackend);
    }
}
