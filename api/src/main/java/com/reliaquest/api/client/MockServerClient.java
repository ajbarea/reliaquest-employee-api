package com.reliaquest.api.client;

import com.reliaquest.api.exception.RateLimitExceededException;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/** HTTP client for communicating with the mock employee server. */
@Slf4j
@Component
@RequiredArgsConstructor
public class MockServerClient {

    private static final String EMPLOYEE_PATH = "/api/v1/employee";
    private static final int MAX_RETRIES = 5;
    private static final long INITIAL_BACKOFF_MS = 1000; // 1 second
    private static final long MAX_BACKOFF_MS = 30000; // 30 seconds

    private final RestClient restClient;

    /**
     * Fetches all employees from the mock server.
     *
     * @return list of all employees
     */
    public List<Employee> getAllEmployees() {
        return executeWithRetry(() -> {
            ServerResponse<List<Employee>> response =
                    restClient.get().uri(EMPLOYEE_PATH).retrieve().body(new ParameterizedTypeReference<>() {});
            return response != null ? response.data() : List.of();
        });
    }

    /**
     * Fetches a single employee by ID.
     *
     * @param id the employee UUID string
     * @return Optional containing the employee if found
     */
    public Optional<Employee> getEmployeeById(String id) {
        return executeWithRetry(() -> {
            try {
                ServerResponse<Employee> response = restClient
                        .get()
                        .uri(EMPLOYEE_PATH + "/{id}", id)
                        .retrieve()
                        .body(new ParameterizedTypeReference<>() {});
                return Optional.ofNullable(response).map(ServerResponse::data);
            } catch (HttpClientErrorException.NotFound e) {
                return Optional.empty();
            }
        });
    }

    /**
     * Creates a new employee.
     *
     * @param input the employee creation data
     * @return the created employee
     */
    public Employee createEmployee(CreateEmployeeInput input) {
        return executeWithRetry(() -> {
            ServerResponse<Employee> response = restClient
                    .post()
                    .uri(EMPLOYEE_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(input)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return response != null ? response.data() : null;
        });
    }

    /**
     * Deletes an employee by name.
     *
     * @param name the employee's name
     * @return true if deletion was successful
     */
    public boolean deleteEmployeeByName(String name) {
        return executeWithRetry(() -> {
            // Server DELETE requires body with name - use method() since delete() doesn't support body
            ServerResponse<Boolean> response = restClient
                    .method(HttpMethod.DELETE)
                    .uri(EMPLOYEE_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("name", name))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            return response != null && Boolean.TRUE.equals(response.data());
        });
    }

    private <T> T executeWithRetry(RetryableOperation<T> operation) {
        int attempt = 0;
        while (true) {
            try {
                return operation.execute();
            } catch (HttpClientErrorException.TooManyRequests e) {
                attempt++;
                if (attempt >= MAX_RETRIES) {
                    throw new RateLimitExceededException("Rate limit exceeded after " + MAX_RETRIES + " retries");
                }
                long backoff = calculateBackoff(attempt);
                log.warn("Rate limited (429), retrying in {}ms (attempt {}/{})", backoff, attempt, MAX_RETRIES);
                sleep(backoff);
            }
        }
    }

    private long calculateBackoff(int attempt) {
        long exponentialBackoff = INITIAL_BACKOFF_MS * (1L << (attempt - 1));
        long cappedBackoff = Math.min(exponentialBackoff, MAX_BACKOFF_MS);
        long jitter = ThreadLocalRandom.current().nextLong(cappedBackoff / 2);
        return cappedBackoff + jitter;
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted during backoff", e);
        }
    }

    @FunctionalInterface
    private interface RetryableOperation<T> {
        T execute();
    }

    /** Server response wrapper matching mock server's format. */
    private record ServerResponse<T>(T data, String status, String error) {}
}
