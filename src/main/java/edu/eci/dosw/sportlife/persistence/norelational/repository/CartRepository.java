package edu.eci.dosw.sportlife.persistence.norelational.repository;

import edu.eci.dosw.sportlife.persistence.norelational.document.CartDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends MongoRepository<CartDocument, String> {

    Optional<CartDocument> findByUserId(Long userId);

    void deleteByUserId(Long userId);

    boolean existsByUserId(Long userId);
}