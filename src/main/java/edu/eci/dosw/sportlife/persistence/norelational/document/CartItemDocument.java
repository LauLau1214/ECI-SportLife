package edu.eci.dosw.sportlife.persistence.norelational.document;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItemDocument {

    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal unitPrice;
}