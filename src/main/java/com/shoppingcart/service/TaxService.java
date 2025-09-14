package com.shoppingcart.service;

import com.shoppingcart.config.ShoppingCartConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;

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