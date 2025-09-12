package com.litmus7.inventoryfeedv1.controller;

import com.litmus7.inventoryfeedv1.constants.ApplicationStatusCodes;
import com.litmus7.inventoryfeedv1.dto.Response;
import com.litmus7.inventoryfeedv1.service.InventoryFeedService;
import com.litmus7.inventoryfeedv1.util.AppErrorMessages;
import com.litmus7.inventoryfeedv1.util.ConfigUtil;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.nio.file.Paths;

public class InventoryFeedController {

    private static final Logger logger = LogManager.getLogger(InventoryFeedController.class);
    private final InventoryFeedService service = new InventoryFeedService();

    public Response<Integer> writeCsvFilestoDB() {
    	String rootFolder = ConfigUtil.getProperty("root.folder");
        logger.info("Controller: writeCsvFilestoDB root={} ", rootFolder);

        if (rootFolder == null || rootFolder.isBlank()) {
            return new Response<>(ApplicationStatusCodes.FAILURE,
                    AppErrorMessages.getErrorMessage("INV-CTRL-400.emptyRoot"));
        }

        File inputDir = Paths.get(rootFolder, "input").toFile();
        File processedDir = Paths.get(rootFolder, "processed").toFile();
        File errorDir = Paths.get(rootFolder, "error").toFile();

        if (!inputDir.exists() || !inputDir.isDirectory()) {
            return new Response<>(ApplicationStatusCodes.FAILURE,
                    "Input folder not found: " + inputDir.getAbsolutePath());
        }

        // Delegate to service for actual file processing
        int[] results = service.processFilesInDirectory(inputDir, processedDir, errorDir);
        int successCount = results[0];
        int failureCount = results[1];

        int finalStatus;
        String message;
        if (successCount > 0 && failureCount > 0) {
            finalStatus = ApplicationStatusCodes.PARTIAL_SUCCESS;
            message = "Partial success: Some files processed successfully, others failed.";
        } else if (successCount > 0) {
            finalStatus = ApplicationStatusCodes.SUCCESS;
            message = "All files processed successfully.";
        } else {
            finalStatus = ApplicationStatusCodes.FAILURE;
            message = "All files failed to process.";
        }

        logger.info("Processing complete. Success={}, Failed={}", successCount, failureCount);
        return new Response<>(finalStatus, message, successCount);
    }
}
