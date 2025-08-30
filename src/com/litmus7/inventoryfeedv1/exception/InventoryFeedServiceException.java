package com.litmus7.inventoryfeedv1.exception;

public class InventoryFeedServiceException extends Exception {
    private final String errorCode;

    public InventoryFeedServiceException(String errorCode) {
        super(errorCode);
        this.errorCode = errorCode;
    }

    public InventoryFeedServiceException(String errorCode, Throwable cause) {
        super(errorCode, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { 
    	return errorCode; 
    }
}
