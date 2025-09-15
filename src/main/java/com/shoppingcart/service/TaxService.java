package com.shoppingcart.service;

import com.shoppingcart.config.ShoppingCartConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service for calculating tax on shopping cart totals.
 * Uses configurable tax rate (default 12.5%) and ensures proper rounding.
 */
public class TaxService {

    private final BigDecimal taxRate;

    public TaxService() {
        this(new ShoppingCartConfig());
    }

    public TaxService(ShoppingCartConfig config) {
        this.taxRate = config.getTaxRate();
    }

    public BigDecimal calculateTax(BigDecimal subtotal) {
        return subtotal.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
    }
}