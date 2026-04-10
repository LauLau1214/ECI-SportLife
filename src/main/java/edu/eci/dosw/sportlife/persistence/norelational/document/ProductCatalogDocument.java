package edu.eci.dosw.sportlife.persistence.norelational.document;

import edu.eci.dosw.sportlife.core.model.ProductStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.List;

@Document(collection = "product_catalog")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductCatalogDocument {

    @Id
    private String id;

    // Referencia al id en SQL para sincronización
    @Indexed(unique = true)
    private Long productId;

    @TextIndexed
    private String name;

    private String description;

    @Indexed
    private String category;

    private BigDecimal price;

    private Integer stock;

    private ProductStatus status;

    private List<String> images;
}