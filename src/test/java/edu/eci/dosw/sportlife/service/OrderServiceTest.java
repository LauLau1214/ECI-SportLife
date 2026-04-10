// test/service/OrderServiceTest.java
package edu.eci.dosw.sportlife.service;

import edu.eci.dosw.sportlife.controller.dto.OrderResponse;
import edu.eci.dosw.sportlife.controller.mapper.OrderResponseMapper;
import edu.eci.dosw.sportlife.core.exception.BusinessException;
import edu.eci.dosw.sportlife.core.exception.CartEmptyException;
import edu.eci.dosw.sportlife.core.model.OrderStatus;
import edu.eci.dosw.sportlife.core.service.CartService;
import edu.eci.dosw.sportlife.core.service.OrderService;
import edu.eci.dosw.sportlife.core.service.ProductService;
import edu.eci.dosw.sportlife.core.service.UserService;
import edu.eci.dosw.sportlife.core.validator.CartValidator;
import edu.eci.dosw.sportlife.core.validator.OrderValidator;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartDocument;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartItemDocument;
import edu.eci.dosw.sportlife.persistence.relational.entity.OrderEntity;
import edu.eci.dosw.sportlife.persistence.relational.entity.OrderItemEntity;
import edu.eci.dosw.sportlife.persistence.relational.entity.UserEntity;
import edu.eci.dosw.sportlife.persistence.relational.mapper.OrderMapper;
import edu.eci.dosw.sportlife.persistence.relational.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OrderMapper orderMapper;
    @Mock private OrderResponseMapper orderResponseMapper;
    @Mock private UserService userService;
    @Mock private CartService cartService;
    @Mock private ProductService productService;
    @Mock private CartValidator cartValidator;
    @Mock private OrderValidator orderValidator;

    @InjectMocks
    private OrderService orderService;

    private UserEntity userEntity;
    private CartDocument cartDocument;
    private OrderEntity orderEntity;
    private OrderResponse orderResponse;

    @BeforeEach
    void setUp() {
        userEntity = UserEntity.builder()
                .id(1L)
                .email("juan@test.com")
                .build();

        cartDocument = CartDocument.builder()
                .id("cart123")
                .userId(1L)
                .items(new ArrayList<>(List.of(
                        CartItemDocument.builder()
                                .productId(1L)
                                .productName("Tenis Trail X")
                                .quantity(2)
                                .unitPrice(new BigDecimal("189000"))
                                .build()
                )))
                .build();

        orderEntity = OrderEntity.builder()
                .id(1L)
                .userId(1L)
                .items(List.of(OrderItemEntity.builder()
                        .productId(1L)
                        .productName("Tenis Trail X")
                        .quantity(2)
                        .unitPrice(new BigDecimal("189000"))
                        .build()))
                .total(new BigDecimal("378000"))
                .status(OrderStatus.PENDING)
                .build();

        orderResponse = OrderResponse.builder()
                .id(1L)
                .userId(1L)
                .total(new BigDecimal("378000"))
                .status("PAID")
                .build();
    }

    // ── checkout ──────────────────────────────────────

    @Test
    void checkout_withValidCart_returnsOrderResponse() {
        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(cartService.findCartByUserId(1L)).thenReturn(cartDocument);
        doNothing().when(cartValidator).validateNotEmpty(cartDocument);
        when(orderMapper.cartItemsToOrderItems(any())).thenReturn(orderEntity.getItems());
        when(orderMapper.calculateTotal(any())).thenReturn(new BigDecimal("378000"));
        when(orderRepository.save(any())).thenReturn(orderEntity);
        when(orderResponseMapper.toResponse(any())).thenReturn(orderResponse);

        OrderResponse result = orderService.checkout("juan@test.com");

        assertNotNull(result);
        assertNotNull(result.getStatus());
        verify(orderRepository, atLeast(1)).save(any());
    }

    @Test
    void checkout_withEmptyCart_throwsCartEmptyException() {
        cartDocument.setItems(new ArrayList<>());

        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(cartService.findCartByUserId(1L)).thenReturn(cartDocument);
        doThrow(new CartEmptyException()).when(cartValidator).validateNotEmpty(cartDocument);

        assertThrows(CartEmptyException.class,
                () -> orderService.checkout("juan@test.com"));
        verify(orderRepository, never()).save(any());
    }

    // ── retryPayment ──────────────────────────────────

    @Test
    void retryPayment_whenOrderIsRejected_retriesPayment() {
        orderEntity.setStatus(OrderStatus.REJECTED);

        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(orderRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(orderEntity));
        doNothing().when(orderValidator).validateOwnership(orderEntity, 1L);
        doNothing().when(orderValidator).validateRetryable(orderEntity);
        when(orderRepository.save(any())).thenReturn(orderEntity);
        when(orderResponseMapper.toResponse(any())).thenReturn(orderResponse);

        OrderResponse result = orderService.retryPayment("juan@test.com", 1L);

        assertNotNull(result);
        verify(orderRepository, times(1)).save(any());
    }

    @Test
    void retryPayment_whenOrderIsPaid_throwsBusinessException() {
        orderEntity.setStatus(OrderStatus.PAID);

        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(orderRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(orderEntity));
        doNothing().when(orderValidator).validateOwnership(orderEntity, 1L);
        doThrow(new BusinessException("Solo se puede reintentar órdenes en estado REJECTED"))
                .when(orderValidator).validateRetryable(orderEntity);

        assertThrows(BusinessException.class,
                () -> orderService.retryPayment("juan@test.com", 1L));
    }

    // ── findById ──────────────────────────────────────

    @Test
    void findById_whenOrderBelongsToUser_returnsOrderResponse() {
        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(orderEntity));
        doNothing().when(orderValidator).validateOwnership(orderEntity, 1L);
        when(orderResponseMapper.toResponse(orderEntity)).thenReturn(orderResponse);

        OrderResponse result = orderService.findById("juan@test.com", 1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }
}