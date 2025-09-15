package com.shoppingcart.service;

import com.shoppingcart.dto.CartSummary;
import com.shoppingcart.exception.InvalidLineProductException;
import com.shoppingcart.model.LineProduct;
import com.shoppingcart.validation.LineProductValidator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing shopping cart operations.
 * Provides thread-safe operations for adding products and calculating cart totals.
 * Uses ConcurrentHashMap for thread-safe storage and automatically merges quantities
 * when the same product is added multiple times.
 */
public class ShoppingCartService {

    private final Map<String, LineProduct> products = new ConcurrentHashMap<>();
    private final PricingService pricingService;
    private final LineProductValidator validator;

    public ShoppingCartService(PricingService pricingService) {
        this.pricingService = pricingService;
        this.validator = new LineProductValidator();
    }

    public void addProduct(LineProduct lineProduct) {
        validator.validate(lineProduct);

        String productName = lineProduct.productName();
        products.merge(productName, lineProduct, this::mergeProductQuantities);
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