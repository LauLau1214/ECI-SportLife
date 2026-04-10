package edu.eci.dosw.sportlife.controller;

import edu.eci.dosw.sportlife.controller.dto.OrderResponse;
import edu.eci.dosw.sportlife.core.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Orders & Payments", description = "Checkout y gestión de órdenes")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    @Operation(summary = "Procesar checkout y pago")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Orden creada — PAID o REJECTED"),
            @ApiResponse(responseCode = "400", description = "Carrito vacío"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<OrderResponse> checkout(
            @AuthenticationPrincipal String email) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderService.checkout(email));
    }

    @PostMapping("/{id}/retry")
    @Operation(summary = "Reintentar pago de orden rechazada")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reintento procesado — PAID o REJECTED"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada"),
            @ApiResponse(responseCode = "422", description = "La orden no está en estado REJECTED")
    })
    public ResponseEntity<OrderResponse> retry(
            @AuthenticationPrincipal String email,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.retryPayment(email, id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de una orden")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle de la orden"),
            @ApiResponse(responseCode = "403", description = "La orden no pertenece al usuario"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    public ResponseEntity<OrderResponse> getById(
            @AuthenticationPrincipal String email,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.findById(email, id));
    }
}