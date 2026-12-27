package com.onlineshopping.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.onlineshopping.backend.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    Customer findByEmail(String email);

    List<Customer> findAllByOrderByCustomerIDAsc();

    List<Customer> findByCustomernameContainingOrEmailContainingOrderByCustomerIDAsc(
            String name, String email);

    @Transactional
    @Modifying
    @Query("UPDATE Customer c SET c.status = " +
           "CASE WHEN c.status = 'Active' THEN 'Blocked' ELSE 'Active' END " +
           "WHERE c.customerID = :id")
    int toggleUserStatus(@Param("id") int id);

    @Transactional
    @Modifying
    @Query("DELETE FROM Customer c WHERE c.customerID = :id")
    int deleteUserById(@Param("id") int id);
}