package com.litmus7.inventoryfeedv1.controller;

import com.litmus7.inventoryfeedv1.constants.ApplicationStatusCodes;
import com.litmus7.inventoryfeedv1.dto.Response;
import com.litmus7.inventoryfeedv1.exception.InventoryFeedServiceException;
import com.litmus7.inventoryfeedv1.service.InventoryFeedService;
import com.litmus7.inventoryfeedv1.util.AppErrorMessages;
import com.litmus7.inventoryfeedv1.util.FileMoverUtil;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.nio.file.Paths;

public class InventoryFeedController {

    private static final Logger logger = LogManager.getLogger(InventoryFeedController.class);
    private final InventoryFeedService service = new InventoryFeedService();

    public Response<Integer> writeCsvFilestoDB(String rootFolder) {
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

        File[] files = inputDir.listFiles();
        if (files == null || files.length == 0) {
            return new Response<>(ApplicationStatusCodes.SUCCESS, "No files to process", 0);
        }

        int successCount = 0;
        int failureCount = 0;

        for (File file : files) {
        	try {
        	boolean processed = service.writeFileToDb(file, processedDir.getAbsolutePath(), errorDir.getAbsolutePath());
        	if (processed) {
        	logger.info("File processed successfully: {}", file.getName());
        	successCount++;
        	} else {
        	logger.warn("File had validation errors and was moved to error: {}", file.getName());
        	failureCount++;
        	}
        	} catch (InventoryFeedServiceException e) {
        	logger.error("Service error while processing file: {}", file.getName(), e);
        	failureCount++;
        	}
        	}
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
        return new Response<Integer>(finalStatus, message, successCount);
    }
}
