package com.example.crudwithvaadin;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Tests the REST API through the full Spring context (real repository + H2),
 * sending HTTP requests with MockMvc (no real server needed).
 * <p>
 * {@code @Transactional}: every test runs in a transaction that is rolled back
 * afterwards, so tests do not leave extra customers in the shared database.
 */
@SpringBootTest
@Transactional
class CustomerRestControllerTests {

	@Autowired
	WebApplicationContext context;

	@Autowired
	CustomerRepository repository;

	MockMvc mvc;

	@BeforeEach
	void setup() {
		mvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	private static final String JOHN = """
			{"firstName":"John","lastName":"Smith","email":"john.smith@example.com"}""";

	private Long createJohn() throws Exception {
		return repository.save(new Customer("John", "Smith", "john.smith@example.com")).getId();
	}

	@Test
	void getAllReturns200AndList() throws Exception {
		mvc.perform(get("/api/customers"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize((int) repository.count())));
	}

	@Test
	void getByIdReturns200() throws Exception {
		Long id = createJohn();
		mvc.perform(get("/api/customers/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.firstName").value("John"))
				.andExpect(jsonPath("$.email").value("john.smith@example.com"));
	}

	@Test
	void getMissingCustomerReturns404() throws Exception {
		mvc.perform(get("/api/customers/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void getWithNonNumericIdReturns400() throws Exception {
		mvc.perform(get("/api/customers/abc"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void postCreatesCustomerAndReturns201() throws Exception {
		mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(JOHN))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.lastName").value("Smith"));
	}

	@Test
	void postWithInvalidDataReturns400() throws Exception {
		String invalid = """
				{"firstName":"","lastName":"Smith","email":"not-an-email"}""";
		mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(invalid))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.firstName").exists())
				.andExpect(jsonPath("$.fieldErrors.email").exists());
	}

	@Test
	void postWithBrokenJsonReturns400() throws Exception {
		mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("{oops"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void putUpdatesCustomerAndReturns200() throws Exception {
		Long id = createJohn();
		String updated = """
				{"firstName":"Johnny","lastName":"Smith","email":"johnny@example.com"}""";
		mvc.perform(put("/api/customers/" + id).contentType(MediaType.APPLICATION_JSON).content(updated))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.firstName").value("Johnny"))
				.andExpect(jsonPath("$.email").value("johnny@example.com"));
	}

	@Test
	void putMissingCustomerReturns404() throws Exception {
		mvc.perform(put("/api/customers/999999").contentType(MediaType.APPLICATION_JSON).content(JOHN))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteReturns204ThenGetReturns404() throws Exception {
		Long id = createJohn();
		mvc.perform(delete("/api/customers/" + id)).andExpect(status().isNoContent());
		mvc.perform(get("/api/customers/" + id)).andExpect(status().isNotFound());
	}

	@Test
	void deleteMissingCustomerReturns404() throws Exception {
		mvc.perform(delete("/api/customers/999999")).andExpect(status().isNotFound());
	}

	@Test
	void filterByNameMatchesFirstOrLastName() throws Exception {
		createJohn();
		mvc.perform(get("/api/customers").param("name", "john"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
				.andExpect(jsonPath("$[*].lastName", hasItem("Smith")));
		mvc.perform(get("/api/customers").param("name", "Bauer"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)));
	}

	@Test
	void infoReturnsStudentData() throws Exception {
		mvc.perform(get("/api/info"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.studentId").value("72865"))
				.andExpect(jsonPath("$.applicationName").value("First Java CRUD REST"))
				.andExpect(jsonPath("$.version").value("1.0.0"));
	}
}
