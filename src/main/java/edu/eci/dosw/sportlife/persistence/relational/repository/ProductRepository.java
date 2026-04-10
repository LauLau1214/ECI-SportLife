package edu.eci.dosw.sportlife.persistence.relational.repository;

import edu.eci.dosw.sportlife.core.model.ProductStatus;
import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    @Query("SELECT p FROM ProductEntity p WHERE p.status = :status " +
            "AND (:category IS NULL OR p.category = :category) " +
            "AND (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<ProductEntity> findAllFiltered(@Param("status") ProductStatus status,
                                        @Param("category") String category,
                                        @Param("name") String name,
                                        Pageable pageable);
}