package edu.eci.dosw.sportlife.core.service;

import edu.eci.dosw.sportlife.controller.dto.OrderResponse;
import edu.eci.dosw.sportlife.controller.mapper.OrderResponseMapper;
import edu.eci.dosw.sportlife.core.exception.CartEmptyException;
import edu.eci.dosw.sportlife.core.exception.BusinessException;
import edu.eci.dosw.sportlife.core.exception.ResourceNotFoundException;
import edu.eci.dosw.sportlife.core.exception.UnauthorizedAccessException;
import edu.eci.dosw.sportlife.core.model.OrderStatus;
import edu.eci.dosw.sportlife.core.validator.CartValidator;
import edu.eci.dosw.sportlife.core.validator.OrderValidator;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartDocument;
import edu.eci.dosw.sportlife.persistence.relational.entity.OrderEntity;
import edu.eci.dosw.sportlife.persistence.relational.entity.OrderItemEntity;
import edu.eci.dosw.sportlife.persistence.relational.entity.UserEntity;
import edu.eci.dosw.sportlife.persistence.relational.mapper.OrderMapper;
import edu.eci.dosw.sportlife.persistence.relational.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderResponseMapper orderResponseMapper;
    private final UserService userService;
    private final CartService cartService;
    private final ProductService productService;
    private final CartValidator cartValidator;
    private final OrderValidator orderValidator;

    @Transactional
    public OrderResponse checkout(String email) {
        UserEntity user = userService.findEntityByEmail(email);
        CartDocument cart = cartService.findCartByUserId(user.getId());

        // Delegar validación al validator
        cartValidator.validateNotEmpty(cart);

        List<OrderItemEntity> orderItems = orderMapper.cartItemsToOrderItems(cart.getItems());
        var total = orderMapper.calculateTotal(orderItems);

        OrderEntity order = OrderEntity.builder()
                .userId(user.getId())
                .items(orderItems)
                .total(total)
                .status(OrderStatus.PENDING)
                .build();

        order = orderRepository.save(order);
        boolean paymentApproved = simulatePayment();

        if (paymentApproved) {
            order.setStatus(OrderStatus.PAID);
            order.setTransactionId(UUID.randomUUID().toString());
            cart.getItems().forEach(item ->
                    productService.decreaseStock(item.getProductId(), item.getQuantity()));
            cartService.clearCart(user.getId());
        } else {
            order.setStatus(OrderStatus.REJECTED);
        }

        return orderResponseMapper.toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse retryPayment(String email, Long orderId) {
        UserEntity user = userService.findEntityByEmail(email);

        OrderEntity order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Orden", orderId));

        // Delegar validaciones al validator
        orderValidator.validateOwnership(order, user.getId());
        orderValidator.validateRetryable(order);

        boolean paymentApproved = simulatePayment();

        if (paymentApproved) {
            order.setStatus(OrderStatus.PAID);
            order.setTransactionId(UUID.randomUUID().toString());
            order.getItems().forEach(item ->
                    productService.decreaseStock(item.getProductId(), item.getQuantity()));
        } else {
            order.setStatus(OrderStatus.REJECTED);
        }

        return orderResponseMapper.toResponse(orderRepository.save(order));
    }


    public OrderResponse findById(String email, Long orderId) {
        UserEntity user = userService.findEntityByEmail(email);

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden", orderId));

        // Validar que la orden pertenece al usuario o es ADMIN
        if (!order.getUserId().equals(user.getId())) {
            throw new UnauthorizedAccessException();
        }

        return orderResponseMapper.toResponse(order);
    }

    // Simula la pasarela de pago — reemplazar por integración real
    private boolean simulatePayment() {
        return Math.random() > 0.3;
    }
}