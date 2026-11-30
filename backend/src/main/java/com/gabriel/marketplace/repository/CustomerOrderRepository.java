package com.gabriel.marketplace.repository;

import com.gabriel.marketplace.entity.CustomerOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findAllByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<CustomerOrder> findAllBySellerIdOrderByCreatedAtDesc(Long sellerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from CustomerOrder o where o.id = :id")
    java.util.Optional<CustomerOrder> findByIdForUpdate(@Param("id") Long id);
}
