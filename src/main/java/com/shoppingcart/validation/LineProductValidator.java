package com.shoppingcart.validation;

import com.shoppingcart.exception.InvalidLineProductException;
import com.shoppingcart.model.LineProduct;

/**
 * Validator for LineProduct objects.
 * Provides validation logic for product names and quantities.
 */
public class LineProductValidator {

    public void validate(LineProduct lineProduct) {
        if (lineProduct == null) {
            throw new InvalidLineProductException("LineProduct cannot be null");
        }

        validateProductName(lineProduct.productName());
        validateQuantity(lineProduct.quantity());
    }

    private void validateProductName(String productName) {
        if (productName == null || productName.isBlank()) {
            throw new InvalidLineProductException("Product name cannot be null or empty");
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InvalidLineProductException("Product quantity must be positive, got: " + quantity);
        }
    }
}