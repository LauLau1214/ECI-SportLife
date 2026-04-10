// test/service/CartServiceTest.java
package edu.eci.dosw.sportlife.service;

import edu.eci.dosw.sportlife.controller.dto.CartItemRequest;
import edu.eci.dosw.sportlife.controller.dto.CartResponse;
import edu.eci.dosw.sportlife.controller.mapper.CartResponseMapper;
import edu.eci.dosw.sportlife.core.exception.ResourceNotFoundException;
import edu.eci.dosw.sportlife.core.exception.StockNotAvailableException;
import edu.eci.dosw.sportlife.core.model.ProductStatus;
import edu.eci.dosw.sportlife.core.service.CartService;
import edu.eci.dosw.sportlife.core.service.ProductService;
import edu.eci.dosw.sportlife.core.service.UserService;
import edu.eci.dosw.sportlife.core.validator.CartValidator;
import edu.eci.dosw.sportlife.core.validator.ProductValidator;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartDocument;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartItemDocument;
import edu.eci.dosw.sportlife.persistence.norelational.mapper.CartMapper;
import edu.eci.dosw.sportlife.persistence.norelational.repository.CartRepository;
import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import edu.eci.dosw.sportlife.persistence.relational.entity.UserEntity;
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
class CartServiceTest {

    @Mock private CartRepository cartRepository;
    @Mock private CartMapper cartMapper;
    @Mock private CartResponseMapper cartResponseMapper;
    @Mock private ProductService productService;
    @Mock private UserService userService;
    @Mock private CartValidator cartValidator;
    @Mock private ProductValidator productValidator;

    @InjectMocks
    private CartService cartService;

    private UserEntity userEntity;
    private ProductEntity productEntity;
    private CartDocument cartDocument;
    private CartResponse cartResponse;

    @BeforeEach
    void setUp() {
        userEntity = UserEntity.builder()
                .id(1L)
                .email("juan@test.com")
                .build();

        productEntity = ProductEntity.builder()
                .id(1L)
                .name("Tenis Trail X")
                .price(new BigDecimal("189000"))
                .stock(50)
                .status(ProductStatus.ACTIVE)
                .build();

        cartDocument = CartDocument.builder()
                .id("cart123")
                .userId(1L)
                .items(new ArrayList<>())
                .build();

        cartResponse = CartResponse.builder()
                .userId(1L)
                .items(List.of())
                .total(BigDecimal.ZERO)
                .build();
    }

    // ── addItem ───────────────────────────────────────

    @Test
    void addItem_withValidData_addsItemToCart() {
        CartItemRequest request = new CartItemRequest(1L, 2);
        CartItemDocument cartItem = CartItemDocument.builder()
                .productId(1L)
                .productName("Tenis Trail X")
                .quantity(2)
                .unitPrice(new BigDecimal("189000"))
                .build();

        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(productService.findEntityById(1L)).thenReturn(productEntity);
        doNothing().when(cartValidator).validateQuantity(2);
        doNothing().when(productValidator).validateForCart(productEntity, 2);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cartDocument));
        when(cartMapper.toCartItem(productEntity, 2)).thenReturn(cartItem);
        when(cartRepository.save(any())).thenReturn(cartDocument);
        when(cartResponseMapper.toResponse(any())).thenReturn(cartResponse);

        CartResponse result = cartService.addItem("juan@test.com", request);

        assertNotNull(result);
        verify(cartRepository, times(1)).save(any());
    }

    @Test
    void addItem_whenStockInsufficient_throwsStockNotAvailableException() {
        CartItemRequest request = new CartItemRequest(1L, 100);

        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(productService.findEntityById(1L)).thenReturn(productEntity);
        doNothing().when(cartValidator).validateQuantity(100);
        doThrow(new StockNotAvailableException("Tenis Trail X", 100, 50))
                .when(productValidator).validateForCart(productEntity, 100);

        assertThrows(StockNotAvailableException.class,
                () -> cartService.addItem("juan@test.com", request));
        verify(cartRepository, never()).save(any());
    }

    // ── removeItem ────────────────────────────────────

    @Test
    void removeItem_whenItemExists_removesFromCart() {
        cartDocument.getItems().add(CartItemDocument.builder()
                .productId(1L).quantity(2).build());

        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cartDocument));
        when(cartRepository.save(any())).thenReturn(cartDocument);

        cartService.removeItem("juan@test.com", 1L);

        assertTrue(cartDocument.getItems().isEmpty());
        verify(cartRepository, times(1)).save(cartDocument);
    }

    @Test
    void removeItem_whenItemNotInCart_throwsResourceNotFoundException() {
        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cartDocument));

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.removeItem("juan@test.com", 99L));
    }

    // ── getCart ───────────────────────────────────────

    @Test
    void getCart_whenCartExists_returnsCartResponse() {
        when(userService.findEntityByEmail("juan@test.com")).thenReturn(userEntity);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cartDocument));
        when(cartResponseMapper.toResponse(cartDocument)).thenReturn(cartResponse);

        CartResponse result = cartService.getCart("juan@test.com");

        assertNotNull(result);
        assertEquals(1L, result.getUserId());
    }
}