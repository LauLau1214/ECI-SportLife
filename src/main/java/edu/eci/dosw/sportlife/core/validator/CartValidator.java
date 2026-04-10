package edu.eci.dosw.sportlife.core.validator;

import edu.eci.dosw.sportlife.core.exception.BusinessException;
import edu.eci.dosw.sportlife.core.exception.CartEmptyException;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartDocument;
import org.springframework.stereotype.Component;

@Component
public class CartValidator {

    // Valida que el carrito no esté vacío
    public void validateNotEmpty(CartDocument cart) {
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new CartEmptyException();
        }
    }

    // Valida que la cantidad a agregar sea positiva
    public void validateQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException(
                    "La cantidad debe ser mayor a 0");
        }
    }

    // Valida que el producto no esté duplicado en el carrito
    public void validateItemNotDuplicated(CartDocument cart, Long productId) {
        boolean exists = cart.getItems().stream()
                .anyMatch(i -> i.getProductId().equals(productId));
        if (exists) {
            throw new BusinessException(
                    "El producto ya está en el carrito, actualiza la cantidad");
        }
    }
}