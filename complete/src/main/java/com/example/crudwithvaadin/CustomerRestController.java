package com.example.crudwithvaadin;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API for customers.
 * <p>
 * It uses the SAME {@link CustomerRepository} as the Vaadin GUI ({@link MainView}),
 * so a customer created through the API is immediately visible in the GUI and
 * the other way round.
 *
 * <pre>
 * GET    /api/customers            -> 200 list of all customers
 * GET    /api/customers?name=John  -> 200 customers whose first or last name contains "John"
 * GET    /api/customers/{id}       -> 200 customer, or 404
 * POST   /api/customers            -> 201 created customer (+ Location header), or 400
 * PUT    /api/customers/{id}       -> 200 updated customer, or 400 / 404
 * DELETE /api/customers/{id}       -> 204 no content, or 404
 * </pre>
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

	private final CustomerRepository repository;

	// Constructor injection: Spring passes the repository bean in automatically.
	public CustomerRestController(CustomerRepository repository) {
		this.repository = repository;
	}

	// GET /api/customers  and  GET /api/customers?name=John
	@GetMapping
	public List<Customer> getAll(@RequestParam(required = false) String name) {
		if (StringUtils.hasText(name)) {
			return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
		}
		return repository.findAll();
	}

	// GET /api/customers/1
	@GetMapping("/{id}")
	public Customer getById(@PathVariable Long id) {
		return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
	}

	// POST /api/customers   body: {"firstName":"John","lastName":"Smith","email":"john@example.com"}
	@PostMapping
	public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest request) {
		Customer saved = repository.save(
				new Customer(request.firstName(), request.lastName(), request.email()));
		// 201 Created + Location: /api/customers/{new id}
		return ResponseEntity.created(URI.create("/api/customers/" + saved.getId())).body(saved);
	}

	// PUT /api/customers/1   body: same as POST
	@PutMapping("/{id}")
	public Customer update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
		Customer customer = repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
		customer.setFirstName(request.firstName());
		customer.setLastName(request.lastName());
		customer.setEmail(request.email());
		return repository.save(customer);
	}

	// DELETE /api/customers/1
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		if (!repository.existsById(id)) {
			throw new CustomerNotFoundException(id);
		}
		repository.deleteById(id);
		return ResponseEntity.noContent().build(); // 204 No Content
	}
}
