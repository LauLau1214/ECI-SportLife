package edu.eci.dosw.sportlife.persistence.relational.mapper;

import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import edu.eci.dosw.sportlife.controller.dto.ProductRequest;
import edu.eci.dosw.sportlife.core.model.ProductStatus;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductEntity toEntity(ProductRequest req) {
        return ProductEntity.builder()
                .name(req.getName())
                .description(req.getDescription())
                .category(req.getCategory())
                .price(req.getPrice())
                .stock(req.getStock())
                .images(req.getImages())
                .status(ProductStatus.ACTIVE)
                .build();
    }

    public void updateEntity(ProductEntity entity, ProductRequest req) {
        entity.setName(req.getName());
        entity.setDescription(req.getDescription());
        entity.setCategory(req.getCategory());
        entity.setPrice(req.getPrice());
        entity.setStock(req.getStock());
        entity.setImages(req.getImages());
    }
}