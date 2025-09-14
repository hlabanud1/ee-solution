package com.shoppingcart.service;

import com.shoppingcart.model.LineProduct;
import com.shoppingcart.model.Product;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/**
 * Simple pricing service.
 */
public class PricingService {

    private final TaxService taxService;
    private final ProductService productService;

    public PricingService(TaxService taxService, ProductService productService) {
        this.taxService = taxService;
        this.productService = productService;
    }

    public BigDecimal calculateSubTotal(Collection<LineProduct> lineProducts) {
        return lineProducts.stream()
                .map(this::calculateTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateTotal(LineProduct lineProduct) {
        Product product = productService.getProduct(lineProduct.productName());
        return product.price().multiply(BigDecimal.valueOf(lineProduct.quantity()));
    }

    public BigDecimal calculateTaxPayable(BigDecimal subTotal) {
        return taxService.calculateTax(subTotal);
    }

    public BigDecimal calculateTotalPayable(BigDecimal subTotal, BigDecimal taxPayable) {
        return subTotal.add(taxPayable).setScale(2, RoundingMode.HALF_UP);
    }
}