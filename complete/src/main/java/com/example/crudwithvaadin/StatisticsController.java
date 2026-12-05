package com.example.crudwithvaadin;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/customers/statistics – number of customers + who wrote this endpoint.
 * Contributed by student 73586 through a Pull Request.
 */
@RestController
public class StatisticsController {

	private final CustomerRepository repository;

	// Spring passes the same repository that the GUI and the REST API use.
	public StatisticsController(CustomerRepository repository) {
		this.repository = repository;
	}

	@GetMapping("/api/customers/statistics")
	public Map<String, Object> statistics() {
		Map<String, Object> stats = new LinkedHashMap<>();
		// count() asks the database how many customers exist right now (not hardcoded)
		stats.put("totalCustomers", repository.count());
		stats.put("contributorStudentId", "73586");
		return stats;
	}
}
