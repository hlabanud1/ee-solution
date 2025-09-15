package com.shoppingcart.service;

import com.shoppingcart.model.LineProduct;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Service for calculating prices, taxes, and totals for the shopping cart.
 * Coordinates between PriceCalculator and TaxService to provide complete pricing information.
 */
public class PricingService {

    private final TaxService taxService;
    private final PriceCalculator priceCalculator;

    public PricingService(TaxService taxService, ProductService productService) {
        this.taxService = taxService;
        this.priceCalculator = new PriceCalculator(productService);
    }

    public BigDecimal calculateSubTotal(Collection<LineProduct> lineProducts) {
        return priceCalculator.calculateSubTotal(lineProducts);
    }

    public BigDecimal calculateTaxPayable(BigDecimal subTotal) {
        return taxService.calculateTax(subTotal);
    }

    public BigDecimal calculateTotalPayable(BigDecimal subTotal, BigDecimal taxPayable) {
        return priceCalculator.calculateTotalPayable(subTotal, taxPayable);
    }
}