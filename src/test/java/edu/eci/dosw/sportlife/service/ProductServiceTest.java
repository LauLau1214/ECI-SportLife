// test/service/ProductServiceTest.java
package edu.eci.dosw.sportlife.service;

import edu.eci.dosw.sportlife.controller.dto.ProductRequest;
import edu.eci.dosw.sportlife.controller.dto.ProductResponse;
import edu.eci.dosw.sportlife.controller.mapper.ProductResponseMapper;
import edu.eci.dosw.sportlife.core.exception.ResourceNotFoundException;
import edu.eci.dosw.sportlife.core.model.ProductStatus;
import edu.eci.dosw.sportlife.core.service.ProductService;
import edu.eci.dosw.sportlife.persistence.norelational.mapper.ProductCatalogMapper;
import edu.eci.dosw.sportlife.persistence.norelational.repository.ProductCatalogRepository;
import edu.eci.dosw.sportlife.persistence.relational.entity.ProductEntity;
import edu.eci.dosw.sportlife.persistence.relational.mapper.ProductMapper;
import edu.eci.dosw.sportlife.persistence.relational.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private ProductCatalogRepository productCatalogRepository;
    @Mock private ProductMapper productMapper;
    @Mock private ProductCatalogMapper productCatalogMapper;
    @Mock private ProductResponseMapper productResponseMapper;

    @InjectMocks
    private ProductService productService;

    private ProductEntity productEntity;
    private ProductResponse productResponse;
    private ProductRequest productRequest;

    @BeforeEach
    void setUp() {
        productEntity = ProductEntity.builder()
                .id(1L)
                .name("Tenis Trail X")
                .description("Tenis para trail running")
                .category("running")
                .price(new BigDecimal("189000"))
                .stock(50)
                .status(ProductStatus.ACTIVE)
                .images(List.of("img1.jpg"))
                .build();

        productResponse = ProductResponse.builder()
                .id(1L)
                .name("Tenis Trail X")
                .category("running")
                .price(new BigDecimal("189000"))
                .stock(50)
                .status("ACTIVE")
                .build();

        productRequest = ProductRequest.builder()
                .name("Tenis Trail X")
                .description("Tenis para trail running")
                .category("running")
                .price(new BigDecimal("189000"))
                .stock(50)
                .images(List.of("img1.jpg"))
                .build();
    }

    // ── findById ──────────────────────────────────────

    @Test
    void findById_whenProductExists_returnsProductResponse() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(productEntity));
        when(productResponseMapper.toResponse(productEntity)).thenReturn(productResponse);

        ProductResponse result = productService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Tenis Trail X", result.getName());
    }

    @Test
    void findById_whenProductNotFound_throwsResourceNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.findById(99L));
    }

    // ── create ────────────────────────────────────────

    @Test
    void create_withValidRequest_returnsProductResponse() {
        when(productMapper.toEntity(productRequest)).thenReturn(productEntity);
        when(productRepository.save(productEntity)).thenReturn(productEntity);
        when(productCatalogMapper.toDocument(productEntity)).thenReturn(any());
        when(productResponseMapper.toResponse(productEntity)).thenReturn(productResponse);

        ProductResponse result = productService.create(productRequest);

        assertNotNull(result);
        assertEquals("Tenis Trail X", result.getName());
        verify(productRepository, times(1)).save(any());
        verify(productCatalogRepository, times(1)).save(any());
    }

    // ── decreaseStock ─────────────────────────────────

    @Test
    void decreaseStock_withSufficientStock_updatesStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(productEntity));
        when(productRepository.save(any())).thenReturn(productEntity);
        when(productCatalogRepository.findByProductId(1L)).thenReturn(Optional.empty());

        productService.decreaseStock(1L, 10);

        assertEquals(40, productEntity.getStock());
        verify(productRepository, times(1)).save(productEntity);
    }

    @Test
    void decreaseStock_withInsufficientStock_throwsResourceNotFoundException() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(productEntity));

        assertThrows(ResourceNotFoundException.class,
                () -> productService.decreaseStock(1L, 100));
    }

    // ── changeStatus ──────────────────────────────────

    @Test
    void changeStatus_toInactive_updatesStatus() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(productEntity));
        when(productRepository.save(any())).thenReturn(productEntity);
        when(productCatalogRepository.findByProductId(1L)).thenReturn(Optional.empty());
        when(productResponseMapper.toResponse(any())).thenReturn(productResponse);

        productService.changeStatus(1L, ProductStatus.INACTIVE);

        assertEquals(ProductStatus.INACTIVE, productEntity.getStatus());
        verify(productRepository, times(1)).save(productEntity);
    }
}