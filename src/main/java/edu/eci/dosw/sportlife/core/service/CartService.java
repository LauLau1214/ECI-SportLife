package edu.eci.dosw.sportlife.core.service;

import edu.eci.dosw.sportlife.controller.dto.CartItemRequest;
import edu.eci.dosw.sportlife.controller.dto.CartResponse;
import edu.eci.dosw.sportlife.controller.mapper.CartResponseMapper;
import edu.eci.dosw.sportlife.core.exception.ResourceNotFoundException;
import edu.eci.dosw.sportlife.core.exception.StockNotAvailableException;
import edu.eci.dosw.sportlife.core.validator.CartValidator;
import edu.eci.dosw.sportlife.core.validator.ProductValidator;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartDocument;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartItemDocument;
import edu.eci.dosw.sportlife.persistence.norelational.mapper.CartMapper;
import edu.eci.dosw.sportlife.persistence.norelational.repository.CartRepository;
import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    private final CartResponseMapper cartResponseMapper;
    private final ProductService productService;
    private final UserService userService;
    private final CartValidator cartValidator;
    private final ProductValidator productValidator;

    public CartResponse addItem(String email, CartItemRequest request) {
        Long userId = userService.findEntityByEmail(email).getId();
        ProductEntity product = productService.findEntityById(request.getProductId());

        // Delegar validaciones al validator
        cartValidator.validateQuantity(request.getQuantity());
        productValidator.validateForCart(product, request.getQuantity());

        CartDocument cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> cartMapper.newCart(userId));

        // Si el producto ya está actualiza cantidad
        cart.getItems().stream()
                .filter(i -> i.getProductId().equals(request.getProductId()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> {
                            int newQty = existing.getQuantity() + request.getQuantity();
                            productValidator.validateStock(product, newQty);
                            existing.setQuantity(newQty);
                        },
                        () -> cart.getItems().add(
                                cartMapper.toCartItem(product, request.getQuantity()))
                );

        cartRepository.save(cart);
        return cartResponseMapper.toResponse(cart);
    }

    public CartResponse getCart(String email) {
        Long userId = userService.findEntityByEmail(email).getId();
        CartDocument cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> cartMapper.newCart(userId));
        return cartResponseMapper.toResponse(cart);
    }

    public void removeItem(String email, Long productId) {
        Long userId = userService.findEntityByEmail(email).getId();
        CartDocument cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Carrito no encontrado"));

        boolean removed = cart.getItems()
                .removeIf(i -> i.getProductId().equals(productId));

        if (!removed) {
            throw new ResourceNotFoundException(
                    "Producto con id " + productId + " no está en el carrito");
        }

        cartRepository.save(cart);
    }

    public void clearCart(Long userId) {
        cartRepository.deleteByUserId(userId);
    }

    // Método interno reutilizable por OrderService
    public CartDocument findCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Carrito no encontrado"));
    }
}