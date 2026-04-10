package edu.eci.dosw.sportlife.persistence.norelational.document;

import jakarta.persistence.PrePersist;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "carts")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CartDocument {

    @Id
    private String id;

    @Field("user_id")
    private Long userId;

    private List<CartItemDocument> items = new ArrayList<>();

    @Field("updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.updatedAt = LocalDateTime.now();
    }
}