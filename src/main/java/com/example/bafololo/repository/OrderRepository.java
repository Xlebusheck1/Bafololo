package com.example.bafololo.repository;

import com.example.bafololo.entity.FlowerOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<FlowerOrder, Long> {

    List<FlowerOrder> findByCustomerIdOrderByIdAsc(Long customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from FlowerOrder o where o.id = :id")
    Optional<FlowerOrder> findByIdForUpdate(@Param("id") Long id);
}
