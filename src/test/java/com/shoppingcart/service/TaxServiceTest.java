package com.shoppingcart.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TaxServiceTest {

    private TaxService taxService;

    @BeforeEach
    void setUp() {
        taxService = new TaxService();
    }

    @Test
    void should_calculate_12_5_percent_tax_for_15_02_subtotal() {
        // Given - Example from requirements: 2x cornflakes + 1x weetabix = 15.02 subtotal
        BigDecimal subTotal = new BigDecimal("15.02");

        // When
        BigDecimal tax = taxService.calculateTax(subTotal);

        // Then - Should calculate 12.5% tax = 1.88
        assertEquals(new BigDecimal("1.88"), tax);
    }

    @Test
    void should_calculate_zero_tax_for_zero_subtotal() {
        // Given
        BigDecimal zeroAmount = BigDecimal.ZERO;

        // When
        BigDecimal tax = taxService.calculateTax(zeroAmount);

        // Then
        assertEquals(new BigDecimal("0.00"), tax);
    }

    @Test
    void should_calculate_tax_with_rounding() {
        // Given - Amount that requires rounding (12.5% = 0.125)
        BigDecimal subtotal = new BigDecimal("1.00");

        // When
        BigDecimal tax = taxService.calculateTax(subtotal);

        // Then - 12.5% of 1.00 = 0.125, rounded to 0.13
        assertEquals(new BigDecimal("0.13"), tax);
    }
}
