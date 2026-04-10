package edu.eci.dosw.sportlife.controller;

import edu.eci.dosw.sportlife.controller.dto.CartItemRequest;
import edu.eci.dosw.sportlife.controller.dto.CartResponse;
import edu.eci.dosw.sportlife.core.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Cart", description = "Gestión del carrito de compras")
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    @Operation(summary = "Agregar producto al carrito")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto agregado al carrito"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    })
    public ResponseEntity<CartResponse> addItem(
            @AuthenticationPrincipal String email,
            @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartService.addItem(email, request));
    }

    @GetMapping
    @Operation(summary = "Ver resumen del carrito")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resumen del carrito"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<CartResponse> getCart(
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(cartService.getCart(email));
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Eliminar producto del carrito")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "404", description = "Producto no está en el carrito")
    })
    public ResponseEntity<Void> removeItem(
            @AuthenticationPrincipal String email,
            @PathVariable Long productId) {
        cartService.removeItem(email, productId);
        return ResponseEntity.noContent().build();
    }
}