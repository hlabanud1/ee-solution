package com.shoppingcart.dto;

import com.shoppingcart.model.LineProduct;
import java.math.BigDecimal;
import java.util.List;

public record CartSummary(
        List<LineProduct> products,
        BigDecimal subTotal,
        BigDecimal taxPayable,
        BigDecimal totalPayable
) {
    public static CartSummary empty() {
        return new CartSummary(List.of(), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

}