package edu.eci.dosw.sportlife.persistence.norelational.mapper;

import edu.eci.dosw.sportlife.persistence.norelational.document.CartDocument;
import edu.eci.dosw.sportlife.persistence.norelational.document.CartItemDocument;
import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import org.springframework.stereotype.Component;
import java.util.ArrayList;

@Component
public class CartMapper {

    public CartDocument newCart(Long userId) {
        return CartDocument.builder()
                .userId(userId)
                .items(new ArrayList<>())
                .build();
    }

    public CartItemDocument toCartItem(ProductEntity product, Integer quantity) {
        return CartItemDocument.builder()
                .productId(product.getId())
                .productName(product.getName())
                .quantity(quantity)
                .unitPrice(product.getPrice())
                .build();
    }
}