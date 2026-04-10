package edu.eci.dosw.sportlife.persistence.norelational.repository;

import edu.eci.dosw.sportlife.core.model.ProductStatus;
import edu.eci.dosw.sportlife.persistence.norelational.document.ProductCatalogDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductCatalogRepository
        extends MongoRepository<ProductCatalogDocument, String> {

    Optional<ProductCatalogDocument> findByProductId(Long productId);

    void deleteByProductId(Long productId);

    // Filtro por categoría y búsqueda por nombre (regex case-insensitive)
    @Query("{ 'status': ?0, " +
            "'category': { $cond: [ { $eq: [?1, null] }, { $exists: true }, ?1 ] }, " +
            "'name': { $regex: ?2, $options: 'i' } }")
    Page<ProductCatalogDocument> findAllFiltered(ProductStatus status,
                                                 String category,
                                                 String name,
                                                 Pageable pageable);

    // Búsqueda full-text por nombre usando índice de texto
    Page<ProductCatalogDocument> findByNameContainingIgnoreCaseAndStatus(
            String name,
            ProductStatus status,
            Pageable pageable);

    Page<ProductCatalogDocument> findByCategoryAndStatus(
            String category,
            ProductStatus status,
            Pageable pageable);

    Page<ProductCatalogDocument> findByStatus(
            ProductStatus status,
            Pageable pageable);
}