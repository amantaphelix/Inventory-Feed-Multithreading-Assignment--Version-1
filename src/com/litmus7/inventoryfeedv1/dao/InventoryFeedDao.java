package com.litmus7.inventoryfeedv1.dao;

import com.litmus7.inventoryfeedv1.dto.Product;
import com.litmus7.inventoryfeedv1.exception.InventoryFeedDaoException;
import com.litmus7.inventoryfeedv1.util.DBConnection;
import com.litmus7.inventoryfeedv1.constants.SQLConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class InventoryFeedDao {

    private static final Logger logger = LogManager.getLogger(InventoryFeedDao.class);

    public boolean addProductsInBatch(List<Product> products) throws InventoryFeedDaoException{

        logger.trace("DAO addProductsInBatch called with {} products", products.size());
        boolean success = false;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(SQLConstants.INSERT_PRODUCT)) {

            // Begin transaction
            connection.setAutoCommit(false);
            logger.debug("DB Connection established. Auto-commit disabled. Processing products: {}", products.size());

            try {
                // Prepare batch statements
                for (Product product : products) {
                    stmt.setInt(1, product.getSku());
                    stmt.setString(2, product.getProductName());
                    stmt.setDouble(3, product.getQuantity());
                    stmt.setDouble(4, product.getPrice());
                    stmt.addBatch();
                    logger.trace("Prepared batch for SKU ID: {}", product.getSku());
                }

                // Execute batch insert
                int[] result = stmt.executeBatch();
                int totalRowsAffected = Arrays.stream(result).sum();
                logger.info("Batch insert executed. Total rows affected: {}", totalRowsAffected);

                // Check if all inserts were successful (none negative)
                boolean failedInsertExists = Arrays.stream(result).anyMatch(n -> n <= 0);
                if (!failedInsertExists) {
                    connection.commit();
                    success = true;
                    logger.info("All products transferred successfully to database.");
                } else {
                    logger.warn("One or more products failed to insert. Performing rollback.");
                    connection.rollback();
                }

            } catch (SQLException e) {
                try {
                    connection.rollback();
                    logger.error("Transaction rolled back due to batch execution error: {}", e.getMessage());
                } catch (SQLException rollbackEx) {
                    logger.error("Error during rollback: {}", rollbackEx.getMessage());
                }
                throw new InventoryFeedDaoException("INV-DAO-500.batchInsert", e);
            }

        } catch (SQLException e) {
            logger.error("Error during product batch transfer to database", e);
            throw new InventoryFeedDaoException("INV-DAO-500.batchInsert", e);
        }

        logger.debug("Exiting addProductsInBatch with result: {}", success);
        return success;
    }
}
