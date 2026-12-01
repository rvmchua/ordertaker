package com.rvmc.ordertaker.repository;

import com.rvmc.ordertaker.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository <Customer, Long> {
    Optional<Customer> findByUserUserId(Long userId);
}
