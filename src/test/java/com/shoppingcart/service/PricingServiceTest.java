package com.shoppingcart.service;

import com.shoppingcart.exception.ProductNotFoundException;
import com.shoppingcart.model.LineProduct;
import com.shoppingcart.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock
    private TaxService taxService;

    @Mock
    private ProductService productService;

    private PricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new PricingService(taxService, productService);
    }

    @Test
    void should_calculate_subtotal_for_single_product() {
        // Given
        LineProduct lineProduct = new LineProduct("cornflakes", 2);
        Product product = new Product("cornflakes", new BigDecimal("2.52"));

        when(productService.getProduct("cornflakes")).thenReturn(product);

        // When
        BigDecimal subTotal = pricingService.calculateSubTotal(List.of(lineProduct));

        // Then
        assertEquals(new BigDecimal("5.04"), subTotal);
        verify(productService).getProduct("cornflakes");
    }

    @Test
    void should_calculate_subtotal_for_multiple_products() {
        // Given - Example from requirements: 2x cornflakes + 1x weetabix
        LineProduct cornflakes = new LineProduct("cornflakes", 2);
        LineProduct weetabix = new LineProduct("weetabix", 1);
        Product cornflakesProduct = new Product("cornflakes", new BigDecimal("2.52"));
        Product weetabixProduct = new Product("weetabix", new BigDecimal("9.98"));

        when(productService.getProduct("cornflakes")).thenReturn(cornflakesProduct);
        when(productService.getProduct("weetabix")).thenReturn(weetabixProduct);

        // When
        BigDecimal subTotal = pricingService.calculateSubTotal(List.of(cornflakes, weetabix));

        // Then - Should equal 15.02
        assertEquals(new BigDecimal("15.02"), subTotal);
    }

    @Test
    void should_calculate_tax_payable() {
        // Given
        BigDecimal subTotal = new BigDecimal("15.02");
        BigDecimal expectedTax = new BigDecimal("1.88");

        when(taxService.calculateTax(subTotal)).thenReturn(expectedTax);

        // When
        BigDecimal tax = pricingService.calculateTaxPayable(subTotal);

        // Then
        assertEquals(expectedTax, tax);
        verify(taxService).calculateTax(subTotal);
    }

    @Test
    void should_calculate_total_payable() {
        // Given - Example from requirements: 15.02 subtotal + 1.88 tax
        BigDecimal subTotal = new BigDecimal("15.02");
        BigDecimal tax = new BigDecimal("1.88");

        // When
        BigDecimal total = pricingService.calculateTotalPayable(subTotal, tax);

        // Then - Should equal 16.90
        assertEquals(new BigDecimal("16.90"), total);
    }

    @Test
    void should_throw_ProductNotFoundException_when_product_not_found() {
        // Given
        LineProduct lineProduct = new LineProduct("nonexistent", 1);

        when(productService.getProduct("nonexistent"))
                .thenThrow(new ProductNotFoundException("Product not found: nonexistent"));

        // When & Then
        assertThrows(ProductNotFoundException.class, () ->
                pricingService.calculateSubTotal(List.of(lineProduct)));
    }
}
