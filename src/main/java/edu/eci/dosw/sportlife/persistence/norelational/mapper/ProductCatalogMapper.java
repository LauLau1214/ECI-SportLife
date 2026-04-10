package edu.eci.dosw.sportlife.persistence.norelational.mapper;

import edu.eci.dosw.sportlife.persistence.norelational.document.ProductCatalogDocument;
import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductCatalogMapper {

    public ProductCatalogDocument toDocument(ProductEntity entity) {
        return ProductCatalogDocument.builder()
                .productId(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .category(entity.getCategory())
                .price(entity.getPrice())
                .stock(entity.getStock())
                .status(entity.getStatus())
                .images(entity.getImages())
                .build();
    }

    public void updateDocument(ProductCatalogDocument doc, ProductEntity entity) {
        doc.setName(entity.getName());
        doc.setDescription(entity.getDescription());
        doc.setCategory(entity.getCategory());
        doc.setPrice(entity.getPrice());
        doc.setStock(entity.getStock());
        doc.setStatus(entity.getStatus());
        doc.setImages(entity.getImages());
    }
}