package com.megaz.backend.repository;

import com.megaz.backend.domain.ProductVirginia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface ProductVirginiaRepository extends JpaRepository<ProductVirginia, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ProductVirginia p where p.id = :id")
    Optional<ProductVirginia> findByIdWithLock(@Param("id") Long id);
}
