package com.example.crudwithvaadin;

/**
 * Thrown when a customer with the requested id does not exist.
 * {@link ApiExceptionHandler} converts it into 404 Not Found.
 */
public class CustomerNotFoundException extends RuntimeException {

	public CustomerNotFoundException(Long id) {
		super("Customer with id " + id + " not found");
	}
}
