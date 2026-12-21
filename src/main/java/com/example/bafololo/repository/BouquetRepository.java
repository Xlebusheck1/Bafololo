package com.example.bafololo.repository;

import com.example.bafololo.entity.Bouquet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BouquetRepository extends JpaRepository<Bouquet, Long> {

    boolean existsByFlowers_Id(Long flowerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Bouquet b where b.id = :id")
    Optional<Bouquet> findByIdForUpdate(@Param("id") Long id);
}
