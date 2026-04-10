// controller/mapper/OrderResponseMapper.java
package edu.eci.dosw.sportlife.controller.mapper;

import edu.eci.dosw.sportlife.controller.dto.OrderItemResponse;
import edu.eci.dosw.sportlife.controller.dto.OrderResponse;
import edu.eci.dosw.sportlife.persistence.relational.entity.OrderEntity;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class OrderResponseMapper {

    public OrderResponse toResponse(OrderEntity entity) {
        List<OrderItemResponse> items = entity.getItems().stream()
                .map(i -> OrderItemResponse.builder()
                        .productId(i.getProductId())
                        .productName(i.getProductName())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .subtotal(i.getUnitPrice().multiply(
                                java.math.BigDecimal.valueOf(i.getQuantity())))
                        .build())
                .toList();

        return OrderResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .items(items)
                .total(entity.getTotal())
                .status(entity.getStatus().name())
                .transactionId(entity.getTransactionId())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}