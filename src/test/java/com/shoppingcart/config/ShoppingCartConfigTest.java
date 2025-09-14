package com.shoppingcart.config;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ShoppingCartConfigTest {

    @Test
    void should_load_configuration_with_default_values() {
        // When
        ShoppingCartConfig config = new ShoppingCartConfig();

        // Then - Should load default values when properties file is present
        assertNotNull(config.getTaxRate());
        assertNotNull(config.getProductApiBaseUrl());

        // Verify default values
        assertEquals(new BigDecimal("0.125"), config.getTaxRate());
        assertEquals("https://equalexperts.github.io/backend-take-home-test-data/", config.getProductApiBaseUrl());
    }

    @Test
    void should_handle_missing_properties_gracefully() {

        // When
        ShoppingCartConfig config = new ShoppingCartConfig();

        // Then - Should not throw exception and should have default values
        assertNotNull(config.getTaxRate());
        assertNotNull(config.getProductApiBaseUrl());
    }

}
