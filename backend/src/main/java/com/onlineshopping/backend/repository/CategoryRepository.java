package com.onlineshopping.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.onlineshopping.backend.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

	List<Category> findAllByOrderByCategoryIdAsc();
	
}
