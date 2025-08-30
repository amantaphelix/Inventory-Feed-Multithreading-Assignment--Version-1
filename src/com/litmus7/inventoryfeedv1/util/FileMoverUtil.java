package com.litmus7.inventoryfeedv1.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FileMoverUtil {

    private static final Logger logger = LogManager.getLogger(FileMoverUtil.class);

    public static void moveFile(File source, Path target, String reason) throws IOException {
        try {
            Files.createDirectories(target.getParent());
            Files.move(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            logger.info("File [{}] moved to [{}]. Reason: {}", source.getName(), target.getParent(), reason);
        } catch (IOException e) {
            logger.error("Failed to move file [{}] to [{}]", source.getAbsolutePath(), target, e);
            throw e;
        }
    }
}
