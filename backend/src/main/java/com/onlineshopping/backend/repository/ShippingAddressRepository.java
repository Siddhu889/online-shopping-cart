package com.onlineshopping.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.onlineshopping.backend.entity.ShippingAddress;

public interface ShippingAddressRepository extends JpaRepository<ShippingAddress , Integer>{

}
