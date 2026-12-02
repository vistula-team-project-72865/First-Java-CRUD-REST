package com.example.crudwithvaadin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

	List<Customer> findByLastNameStartsWithIgnoreCase(String lastName);

	// Used by GET /api/customers?name=...  (matches first OR last name, case-insensitive)
	// Spring Data builds the SQL from the method name:
	// WHERE lower(first_name) LIKE %name% OR lower(last_name) LIKE %name%
	List<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
}
