package edu.eci.dosw.sportlife.controller.mapper;

import edu.eci.dosw.sportlife.controller.dto.ProductResponse;
import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductResponseMapper {

    public ProductResponse toResponse(ProductEntity entity) {
        return ProductResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .category(entity.getCategory())
                .price(entity.getPrice())
                .stock(entity.getStock())
                .status(entity.getStatus().name())
                .images(entity.getImages())
                .build();
    }
}