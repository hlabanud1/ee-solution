package com.shoppingcart.service;

import com.shoppingcart.model.LineProduct;
import com.shoppingcart.model.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/**
 * Calculator for product prices and cart totals.
 * Handles all price-related calculations independent of product retrieval.
 */
public class PriceCalculator {

    private final ProductService productService;

    public PriceCalculator(ProductService productService) {
        this.productService = productService;
    }

    public BigDecimal calculateLineTotal(LineProduct lineProduct) {
        Product product = productService.getProduct(lineProduct.productName());
        return product.price().multiply(BigDecimal.valueOf(lineProduct.quantity()));
    }

    public BigDecimal calculateSubTotal(Collection<LineProduct> lineProducts) {
        return lineProducts.stream()
                .map(this::calculateLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotalPayable(BigDecimal subTotal, BigDecimal taxPayable) {
        return subTotal.add(taxPayable).setScale(2, RoundingMode.HALF_UP);
    }
}