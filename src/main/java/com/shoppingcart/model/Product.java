package com.shoppingcart.model;

import com.google.gson.annotations.SerializedName;
import java.math.BigDecimal;

public record Product(
        @SerializedName("title") String name,
        BigDecimal price
) {}


