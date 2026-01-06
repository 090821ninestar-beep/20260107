package com.megaz.backend.repository;

import com.megaz.backend.domain.ProductSeoul;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface ProductSeoulRepository extends JpaRepository<ProductSeoul, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ProductSeoul p where p.id = :id")
    Optional<ProductSeoul> findByIdWithLock(@Param("id") Long id);
}
