// controller/mapper/CartResponseMapper.java
package edu.eci.dosw.sportlife.controller.mapper;

import edu.eci.dosw.sportlife.controller.dto.CartItemResponse;
import edu.eci.dosw.sportlife.controller.dto.CartResponse;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartDocument;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
public class CartResponseMapper {

    public CartResponse toResponse(CartDocument cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(i -> CartItemResponse.builder()
                        .productId(i.getProductId())
                        .productName(i.getProductName())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .subtotal(i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                        .build())
                .toList();

        BigDecimal total = items.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .userId(cart.getUserId())
                .items(items)
                .total(total)
                .build();
    }
}