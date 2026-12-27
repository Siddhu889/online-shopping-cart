package com.onlineshopping.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.onlineshopping.backend.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {

}
