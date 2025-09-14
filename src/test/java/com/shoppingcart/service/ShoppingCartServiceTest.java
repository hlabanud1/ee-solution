package com.shoppingcart.service;

import com.shoppingcart.dto.CartSummary;
import com.shoppingcart.model.LineProduct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest {

    @Mock
    private PricingService pricingService;

    private ShoppingCartService cart;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCartService(pricingService);
    }

    @Test
    void should_add_product_to_cart() {
        // Given
        LineProduct lineProduct = new LineProduct("weetabix", 1);

        // When
        cart.addProduct(lineProduct);

        // Then - Only test that product is added by checking cart summary
        CartSummary summary = cart.getSummary();
        assertEquals(1, summary.products().size());
    }

    @Test
    void should_accumulate_quantities_for_same_product() {
        // Given
        LineProduct firstWeetabix = new LineProduct("weetabix", 1);
        LineProduct secondWeetabix = new LineProduct("weetabix", 2);

        // When
        cart.addProduct(firstWeetabix);
        cart.addProduct(secondWeetabix);

        // Then - Only test quantity combination by checking cart summary
        CartSummary summary = cart.getSummary();
        assertEquals(1, summary.products().size()); // Same product, combined quantity
        assertEquals(3, summary.products().get(0).quantity());
    }

    @Test
    void should_add_multiple_different_products() {
        // Given
        cart.addProduct(new LineProduct("cornflakes", 2));
        cart.addProduct(new LineProduct("weetabix", 1));
        cart.addProduct(new LineProduct("cheerios", 3));

        // When
        CartSummary summary = cart.getSummary();

        // Then - Only test that multiple products are added
        assertEquals(3, summary.products().size());
    }

    @Test
    void should_handle_empty_cart() {
        // When
        CartSummary summary = cart.getSummary();

        // Then - Only test that cart summary is empty
        assertTrue(summary.products().isEmpty());
    }

    @Test
    void should_calculate_cart_totals() {
        // Given
        cart.addProduct(new LineProduct("cornflakes", 2));
        cart.addProduct(new LineProduct("weetabix", 1));

        BigDecimal expectedTotal = new BigDecimal("16.90");

        when(pricingService.calculateSubTotal(any())).thenReturn(new BigDecimal("15.02"));
        when(pricingService.calculateTaxPayable(any())).thenReturn(new BigDecimal("1.88"));
        when(pricingService.calculateTotalPayable(any(), any())).thenReturn(expectedTotal);

        // When
        CartSummary summary = cart.getSummary();

        // Then - Only test the final total
        assertEquals(expectedTotal, summary.totalPayable());
    }

}