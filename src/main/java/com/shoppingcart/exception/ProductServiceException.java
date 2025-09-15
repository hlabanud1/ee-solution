package com.shoppingcart.exception;

public class ProductServiceException extends RuntimeException {

    private static final int NO_STATUS_CODE = -1;
    private final int statusCode;

    public ProductServiceException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public ProductServiceException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = NO_STATUS_CODE;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean isNetworkError() {
        return statusCode == NO_STATUS_CODE;
    }
}
