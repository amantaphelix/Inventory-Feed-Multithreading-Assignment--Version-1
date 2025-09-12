package com.litmus7.inventoryfeedv1.service;

import com.litmus7.inventoryfeedv1.dao.InventoryFeedDao;
import com.litmus7.inventoryfeedv1.dto.Product;
import com.litmus7.inventoryfeedv1.exception.InventoryFeedDaoException;
import com.litmus7.inventoryfeedv1.exception.InventoryFeedServiceException;
import com.litmus7.inventoryfeedv1.util.CSVReader;
import com.litmus7.inventoryfeedv1.util.FileMoverUtil;
import com.litmus7.inventoryfeedv1.util.ValidationUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class InventoryFeedService {

    private static final Logger logger = LogManager.getLogger(InventoryFeedService.class);
    private final InventoryFeedDao dao = new InventoryFeedDao();

    
    public int[] processFilesInDirectory(File inputDir, File processedDir, File errorDir) {
        File[] files = inputDir.listFiles();
        if (files == null || files.length == 0) {
            return new int[]{0, 0};
        }
        logger.info("Processing {} files from folder: {}", files.length, inputDir.getAbsolutePath());
        int successCount = 0;
        int failureCount = 0;

        for (File file : files) {
            try {
                boolean processed = processSingleFile(file, processedDir.getAbsolutePath(), errorDir.getAbsolutePath());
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
        return new int[]{successCount, failureCount};
    }

   
    private boolean processSingleFile(File csvFile, String processedDir, String errorDir) throws InventoryFeedServiceException {
        logger.info("Starting processSingleFile for file: {}", csvFile.getName());

        List<Product> products = new ArrayList<>();
        List<String[]> rows;
        boolean success = false;

        try {
            try {
                rows = CSVReader.readCSV(csvFile);
                logger.debug("CSV file read successfully. Rows count: {}", rows.size());
            } catch (Exception e) {
                logger.error("Failed to read CSV file: {}", csvFile, e);
                FileMoverUtil.moveFile(csvFile, Paths.get(errorDir, csvFile.getName()),
                        "Failed to read CSV file:" + csvFile.getName());
                throw new InventoryFeedServiceException("INV-SVC-400.csvReadFailure", e);
            }

            boolean validationFailed = false;
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                Product product = new Product();
                product.setSku(Integer.parseInt(row[0].trim()));
                product.setProductName(row[1].trim());
                product.setQuantity(Integer.parseInt(row[2].trim()));
                product.setPrice(Double.parseDouble(row[3].trim()));

                if (ValidationUtils.isValidProduct(product)) {
                    products.add(product);
                } else {
                    logger.warn("Validation failed for product: {}", product);
                    validationFailed = true;
                }
            }

            if (validationFailed) {
                logger.error("File {} contains invalid records. Skipping DB insert.", csvFile.getName());
                FileMoverUtil.moveFile(csvFile, Paths.get(errorDir, csvFile.getName()), "Validation failure");
                return false;
            }

            success = dao.addProductsInBatch(products);

            if (success) {
                FileMoverUtil.moveFile(csvFile, Paths.get(processedDir, csvFile.getName()), "DB insert success");
                logger.info("File {} moved to processed directory", csvFile.getName());
            } else {
                FileMoverUtil.moveFile(csvFile, Paths.get(errorDir, csvFile.getName()), "DB insert failed");
                logger.error("File {} moved to error directory due to failed DB insert", csvFile.getName());
            }

        } catch (InventoryFeedDaoException e) {
            logger.error("Database operation failed for file: {}", csvFile.getName(), e);
            try {
                FileMoverUtil.moveFile(csvFile, Paths.get(errorDir, csvFile.getName()), "DB operation failure");
            } catch (Exception ex) {
                logger.error("Failed to move file to error directory after DB failure", ex);
            }
            throw new InventoryFeedServiceException("INV-SVC-500.dbFailure", e);

        } catch (Exception e) {
            logger.error("Unexpected error while processing file: {}", csvFile.getName(), e);
            try {
                FileMoverUtil.moveFile(csvFile, Paths.get(errorDir, csvFile.getName()), "Unexpected processing error");
            } catch (Exception ex) {
                logger.error("Failed to move file to error directory after unexpected error", ex);
            }
            throw new InventoryFeedServiceException("INV-SVC-500.unexpected", e);
        }

        logger.info("Completed processSingleFile for file: {}", csvFile.getName());
        return success;
    }
}
