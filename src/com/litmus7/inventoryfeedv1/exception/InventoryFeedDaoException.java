package com.litmus7.inventoryfeedv1.exception;

public class InventoryFeedDaoException extends Exception {
    private final String errorCode;

    public InventoryFeedDaoException(String errorCode) {
        super(errorCode);
        this.errorCode = errorCode;
    }

    public InventoryFeedDaoException(String errorCode, Throwable cause) {
        super(errorCode, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { 
    	return errorCode; 
    }
}
