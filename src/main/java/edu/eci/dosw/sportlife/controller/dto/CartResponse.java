package edu.eci.dosw.sportlife.controller.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CartResponse {

    private Long userId;
    private List<CartItemResponse> items;
    private BigDecimal total;
}