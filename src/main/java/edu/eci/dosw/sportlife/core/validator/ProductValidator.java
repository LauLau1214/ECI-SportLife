package edu.eci.dosw.sportlife.core.validator;

import edu.eci.dosw.sportlife.core.exception.BusinessException;
import edu.eci.dosw.sportlife.core.exception.StockNotAvailableException;
import edu.eci.dosw.sportlife.core.model.ProductStatus;
import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductValidator {

    // Valida que el producto esté activo
    public void validateActive(ProductEntity product) {
        if (product.getStatus() == ProductStatus.INACTIVE) {
            throw new BusinessException(
                    "El producto '" + product.getName() + "' no está disponible");
        }
    }

    // Valida que haya suficiente stock
    public void validateStock(ProductEntity product, Integer quantity) {
        if (product.getStock() < quantity) {
            throw new StockNotAvailableException(
                    product.getName(),
                    quantity,
                    product.getStock()
            );
        }
    }

    // Valida activo y stock en un solo llamado
    public void validateForCart(ProductEntity product, Integer quantity) {
        validateActive(product);
        validateStock(product, quantity);
    }

    // Valida que el precio sea coherente
    public void validatePrice(ProductEntity product) {
        if (product.getPrice() == null || product.getPrice().doubleValue() <= 0) {
            throw new BusinessException(
                    "El producto '" + product.getName() + "' tiene un precio inválido");
        }
    }
}