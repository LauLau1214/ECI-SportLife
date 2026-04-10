package edu.eci.dosw.sportlife.core.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class PageUtil {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;

    // Evita que el cliente pida páginas con tamaño exagerado
    public Pageable validate(Pageable pageable) {
        int page = pageable.getPageNumber();
        int size = Math.min(pageable.getPageSize(), MAX_SIZE);
        return PageRequest.of(page, size, pageable.getSort());
    }

    // Paginación por defecto ordenada por un campo
    public Pageable defaultPage(String sortBy) {
        return PageRequest.of(
                DEFAULT_PAGE,
                DEFAULT_SIZE,
                Sort.by(Sort.Direction.ASC, sortBy)
        );
    }

    public Pageable defaultPage() {
        return PageRequest.of(DEFAULT_PAGE, DEFAULT_SIZE);
    }
}