package com.example.crudwithvaadin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON body accepted by POST and PUT /api/customers.
 * <p>
 * We use a separate class (a DTO) instead of the {@link Customer} entity so that
 * the client cannot send or change the "id" – the database generates it.
 * The annotations are checked when the controller parameter has {@code @Valid};
 * if a rule is broken Spring throws MethodArgumentNotValidException, which
 * {@link ApiExceptionHandler} turns into 400 Bad Request.
 */
public record CustomerRequest(

		@NotBlank(message = "firstName is required")
		@Size(max = 100, message = "firstName must be at most 100 characters")
		String firstName,

		@NotBlank(message = "lastName is required")
		@Size(max = 100, message = "lastName must be at most 100 characters")
		String lastName,

		@NotBlank(message = "email is required")
		@Email(message = "email must be a valid email address")
		String email) {
}
