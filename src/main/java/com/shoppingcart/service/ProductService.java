package com.shoppingcart.service;

import com.shoppingcart.exception.ProductServiceException;
import com.shoppingcart.exception.ProductNotFoundException;
import com.shoppingcart.model.Product;
import com.shoppingcart.config.ShoppingCartConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Service for retrieving product information from the external Price API.
 * Uses HTTP client to fetch product prices and handles various error scenarios.
 * Built using the Builder pattern for flexible configuration.
 */
public class ProductService {

    private final String productBaseUrl;
    private final HttpClient httpClient;
    private final Gson gson;

    private ProductService(Builder builder) {
        this.productBaseUrl = builder.productBaseUrl;
        this.httpClient = builder.httpClient;
        this.gson = builder.gson;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String productBaseUrl;
        private HttpClient httpClient;
        private Gson gson;

        public Builder() {
            ShoppingCartConfig config = new ShoppingCartConfig();
            this.productBaseUrl = config.getProductApiBaseUrl();
            this.httpClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            this.gson = new GsonBuilder()
                    .setLenient()
                    .serializeNulls()
                    .create();
        }

        public Builder withHttpClient(HttpClient client) {
            this.httpClient = client;
            return this;
        }

        public ProductService build() {
            return new ProductService(this);
        }
    }

    public Product getProduct(String productName) {
        try {
            String productUrl = productBaseUrl + productName + ".json";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(productUrl))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return switch (response.statusCode()) {
                case HttpURLConnection.HTTP_OK -> gson.fromJson(response.body(), Product.class);
                case HttpURLConnection.HTTP_NOT_FOUND -> throw new ProductNotFoundException("Product not found: " + productName);
                default -> throw new ProductServiceException("API error fetching product: " + productName, response.statusCode());
            };

        } catch (IOException | InterruptedException e) {
            throw new ProductServiceException("Network error fetching product: " + productName, e);
        }
    }
}