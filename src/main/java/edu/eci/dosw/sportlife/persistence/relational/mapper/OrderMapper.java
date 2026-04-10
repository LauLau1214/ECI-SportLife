package edu.eci.dosw.sportlife.persistence.relational.mapper;

import edu.eci.dosw.sportlife.persistence.relational.entity.OrderEntity;
import edu.eci.dosw.sportlife.persistence.relational.entity.OrderItemEntity;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartItemDocument;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
public class OrderMapper {

    public OrderItemEntity cartItemToOrderItem(CartItemDocument cartItem) {
        return OrderItemEntity.builder()
                .productId(cartItem.getProductId())
                .productName(cartItem.getProductName())
                .quantity(cartItem.getQuantity())
                .unitPrice(cartItem.getUnitPrice())
                .build();
    }

    public List<OrderItemEntity> cartItemsToOrderItems(List<CartItemDocument> items) {
        return items.stream()
                .map(this::cartItemToOrderItem)
                .toList();
    }

    public BigDecimal calculateTotal(List<OrderItemEntity> items) {
        return items.stream()
                .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}