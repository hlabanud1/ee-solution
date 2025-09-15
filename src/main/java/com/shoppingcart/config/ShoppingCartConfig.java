package com.shoppingcart.config;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Configuration class for the shopping cart application.
 * Loads settings from application.properties file with fallback to defaults.
 * Provides tax rate and API base URL configuration.
 */
public class ShoppingCartConfig {

    private static final Logger logger = Logger.getLogger(ShoppingCartConfig.class.getName());

    private static final String CONFIG_FILE = "application.properties";
    private static final String TAX_RATE = "tax.rate";
    private static final String API_BASE_URL = "product.api.base.url";
    private static final BigDecimal DEFAULT_TAX_RATE = new BigDecimal("0.125");
    private static final String DEFAULT_API_BASE_URL = "https://equalexperts.github.io/backend-take-home-test-data/";

    private final BigDecimal taxRate;
    private final String productApiBaseUrl;

    public ShoppingCartConfig() {
        Properties properties = loadProperties();

        this.taxRate = parseTaxRate(properties.getProperty(TAX_RATE));
        this.productApiBaseUrl = properties.getProperty(API_BASE_URL, DEFAULT_API_BASE_URL);

        logger.fine("Configuration initialized with taxRate=" + taxRate + ", apiBaseUrl=" + productApiBaseUrl);
    }

    private Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                properties.load(input);
                logger.info("Configuration loaded successfully from " + CONFIG_FILE);
            } else {
                logger.warning("Configuration file " + CONFIG_FILE + " not found, using default values");
            }
        } catch (IOException e) {
            logger.severe("Failed to load configuration file " + CONFIG_FILE + ": " + e.getMessage() + ". Using default values.");
        }
        return properties;
    }

    private BigDecimal parseTaxRate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return DEFAULT_TAX_RATE;
        }

        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            logger.warning("Invalid tax rate format: '" + value + "', using default: " + DEFAULT_TAX_RATE);
            return DEFAULT_TAX_RATE;
        }
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public String getProductApiBaseUrl() {
        return productApiBaseUrl;
    }

}
