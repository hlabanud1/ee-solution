package com.shoppingcart.service;

import com.shoppingcart.exception.ProductNotFoundException;
import com.shoppingcart.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private HttpClient httpClient;

    @Mock
    private HttpResponse<String> httpResponse;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        // Create ProductService with mocked HttpClient
        productService = new ProductService() {
            @Override
            protected HttpClient createHttpClient() {
                return httpClient;
            }
        };
    }

    @Test
    void should_get_product_by_name() throws IOException, InterruptedException {
        // Given - Mock successful API response
        String productName = "cornflakes";
        String jsonResponse = "{\"title\":\"Corn Flakes\",\"price\":2.52}";

        when(httpResponse.statusCode()).thenReturn(HttpURLConnection.HTTP_OK);
        when(httpResponse.body()).thenReturn(jsonResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        // When
        Product product = productService.getProduct(productName);

        // Then
        assertNotNull(product);
        assertEquals("Corn Flakes", product.name());
        assertEquals(new BigDecimal("2.52"), product.price());

        // Verify HTTP client was called
        verify(httpClient).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void should_throw_ProductNotFoundException_when_product_not_found() throws IOException, InterruptedException {
        // Given - Mock HTTP_NOT_FOUND response
        String productName = "nonexistent-product";

        when(httpResponse.statusCode()).thenReturn(HttpURLConnection.HTTP_NOT_FOUND);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        // When & Then
        assertThrows(ProductNotFoundException.class, () ->
                productService.getProduct(productName));

        // Verify HTTP client was called
        verify(httpClient).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }
}
