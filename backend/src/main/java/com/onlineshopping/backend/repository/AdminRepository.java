package com.onlineshopping.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.onlineshopping.backend.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Integer>{

	Admin findByEmail(String email);
	
}
