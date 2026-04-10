package edu.eci.dosw.sportlife.persistence.relational.repository;

import edu.eci.dosw.sportlife.persistence.relational.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByUserId(Long userId);
    Optional<OrderEntity> findByIdAndUserId(Long id, Long userId);
}