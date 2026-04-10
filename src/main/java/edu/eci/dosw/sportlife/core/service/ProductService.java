package edu.eci.dosw.sportlife.core.service;

import edu.eci.dosw.sportlife.controller.dto.ProductRequest;
import edu.eci.dosw.sportlife.controller.dto.ProductResponse;
import edu.eci.dosw.sportlife.controller.mapper.ProductResponseMapper;
import edu.eci.dosw.sportlife.core.exception.ResourceNotFoundException;
import edu.eci.dosw.sportlife.core.model.ProductStatus;
import edu.eci.dosw.sportlife.persistence.norelational.document.ProductCatalogDocument;
import edu.eci.dosw.sportlife.persistence.norelational.mapper.ProductCatalogMapper;
import edu.eci.dosw.sportlife.persistence.norelational.repository.ProductCatalogRepository;
import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import edu.eci.dosw.sportlife.persistence.relational.mapper.ProductMapper;
import edu.eci.dosw.sportlife.persistence.relational.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductCatalogRepository productCatalogRepository;
    private final ProductMapper productMapper;
    private final ProductCatalogMapper productCatalogMapper;
    private final ProductResponseMapper productResponseMapper;

    // Búsqueda desde MongoDB
    public Page<ProductResponse> findAll(String category, String name, Pageable pageable) {
        Page<ProductCatalogDocument> results;

        if (name != null && category != null) {
            results = productCatalogRepository
                    .findByNameContainingIgnoreCaseAndStatus(name, ProductStatus.ACTIVE, pageable);
        } else if (category != null) {
            results = productCatalogRepository
                    .findByCategoryAndStatus(category, ProductStatus.ACTIVE, pageable);
        } else if (name != null) {
            results = productCatalogRepository
                    .findByNameContainingIgnoreCaseAndStatus(name, ProductStatus.ACTIVE, pageable);
        } else {
            results = productCatalogRepository
                    .findByStatus(ProductStatus.ACTIVE, pageable);
        }

        return results.map(this::catalogToResponse);
    }

    // Detalle desde SQL (fuente de verdad)
    public ProductResponse findById(Long id) {
        return productResponseMapper.toResponse(findEntityById(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        // Guardar en SQL
        ProductEntity entity = productMapper.toEntity(request);
        entity = productRepository.save(entity);

        // Sincronizar en MongoDB
        productCatalogRepository.save(productCatalogMapper.toDocument(entity));

        return productResponseMapper.toResponse(entity);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        // Actualizar en SQL
        ProductEntity entity = findEntityById(id);
        productMapper.updateEntity(entity, request);
        final ProductEntity savedEntity = productRepository.save(entity);

        // Sincronizar en MongoDB
        productCatalogRepository.findByProductId(id).ifPresent(doc -> {
            productCatalogMapper.updateDocument(doc, savedEntity);
            productCatalogRepository.save(doc);
        });

        return productResponseMapper.toResponse(savedEntity);
    }

    @Transactional
    public ProductResponse changeStatus(Long id, ProductStatus status) {
        ProductEntity entity = findEntityById(id);
        entity.setStatus(status);
        entity = productRepository.save(entity);

        // Sincronizar estado en MongoDB
        productCatalogRepository.findByProductId(id).ifPresent(doc -> {
            doc.setStatus(status);
            productCatalogRepository.save(doc);
        });

        return productResponseMapper.toResponse(entity);
    }

    public ProductEntity findEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
    }

    @Transactional
    public void decreaseStock(Long productId, Integer quantity) {
        ProductEntity product = findEntityById(productId);
        int newStock = product.getStock() - quantity;
        if (newStock < 0) {
            throw new ResourceNotFoundException(
                    "Stock insuficiente para el producto: " + product.getName());
        }
        product.setStock(newStock);
        productRepository.save(product);

        // Sincronizar stock en MongoDB
        productCatalogRepository.findByProductId(productId).ifPresent(doc -> {
            doc.setStock(newStock);
            productCatalogRepository.save(doc);
        });
    }

    private ProductResponse catalogToResponse(ProductCatalogDocument doc) {
        return ProductResponse.builder()
                .id(doc.getProductId())
                .name(doc.getName())
                .description(doc.getDescription())
                .category(doc.getCategory())
                .price(doc.getPrice())
                .stock(doc.getStock())
                .status(doc.getStatus().name())
                .images(doc.getImages())
                .build();
    }
}