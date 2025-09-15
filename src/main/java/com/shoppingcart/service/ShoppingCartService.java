package com.shoppingcart.service;

import com.shoppingcart.dto.CartSummary;
import com.shoppingcart.exception.InvalidLineProductException;
import com.shoppingcart.model.LineProduct;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ShoppingCartService {

    private final Map<String, LineProduct> products = new ConcurrentHashMap<>();
    private final PricingService pricingService;

    public ShoppingCartService(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    public void addProduct(LineProduct lineProduct) {
        validateLineProduct(lineProduct);

        String productName = lineProduct.productName();
        products.merge(productName, lineProduct, this::mergeProductQuantities);
    }

    private void validateLineProduct(LineProduct lineProduct) {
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

    private LineProduct mergeProductQuantities(LineProduct existingProduct, LineProduct productToAdd) {
        String productName = existingProduct.productName();
        int totalQuantity = existingProduct.quantity() + productToAdd.quantity();
        return new LineProduct(productName, totalQuantity);
    }

    public CartSummary getSummary() {
        List<LineProduct> lineProducts = new ArrayList<>(products.values());

        if (lineProducts.isEmpty()) {
            return CartSummary.empty();
        }

        BigDecimal subTotal = pricingService.calculateSubTotal(lineProducts);
        BigDecimal taxPayable = pricingService.calculateTaxPayable(subTotal);
        BigDecimal totalPayable = pricingService.calculateTotalPayable(subTotal, taxPayable);

        return new CartSummary(lineProducts, subTotal, taxPayable, totalPayable);
    }
}