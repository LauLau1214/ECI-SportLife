package edu.eci.dosw.sportlife.core.validator;

import edu.eci.dosw.sportlife.core.exception.BusinessException;
import edu.eci.dosw.sportlife.core.exception.UnauthorizedAccessException;
import edu.eci.dosw.sportlife.core.model.OrderStatus;
import edu.eci.dosw.sportlife.persistence.relational.entity.OrderEntity;
import org.springframework.stereotype.Component;

@Component
public class OrderValidator {

    // Valida que la orden pertenece al usuario
    public void validateOwnership(OrderEntity order, Long userId) {
        if (!order.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException();
        }
    }

    // Valida que la orden está en estado REJECTED para reintentar
    public void validateRetryable(OrderEntity order) {
        if (!order.getStatus().equals(OrderStatus.REJECTED)) {
            throw new BusinessException(
                    "Solo se puede reintentar el pago de órdenes en estado REJECTED");
        }
    }

    // Valida que la orden no esté ya pagada
    public void validateNotPaid(OrderEntity order) {
        if (order.getStatus().equals(OrderStatus.PAID)) {
            throw new BusinessException(
                    "La orden ya fue pagada");
        }
    }
}