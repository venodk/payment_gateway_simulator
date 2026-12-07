# Payment Gateway Implementation Plan (Spring Boot & Java)

This document outlines the steps and considerations for implementing the payment gateway requirements using Spring Boot and Java, based on the provided `README.md`.

## I. Project Setup and Core Components

1.  **Spring Boot Application**: Utilize the existing skeleton Spring Boot application in `src/`.
2.  **Dependencies**:
    *   Ensure `pom.xml` includes:
        *   `spring-boot-starter-web` (for REST API)
        *   `spring-boot-starter-validation` (for request validation)
        *   `spring-boot-starter-test` (for testing, already present)
        *   HTTP Client (e.g., `spring-webflux` for `WebClient` or `spring-boot-starter-web` for `RestTemplate`)
3.  **API Design**:
    *   **Process Payment**: `POST /payments`
    *   **Retrieve Payment**: `GET /payments/{paymentId}`
4.  **Data Models (POJOs/DTOs)**:
    *   `PaymentRequest`: Represents the incoming request from the merchant.
        *   Fields: `cardNumber`, `expiryMonth`, `expiryYear`, `currency`, `amount`, `cvv`.
    *   `PaymentResponse`: Represents the response sent back to the merchant.
        *   Fields: `id`, `status`, `lastFourCardDigits`, `expiryMonth`, `expiryYear`, `currency`, `amount`.
    *   `PaymentDetails`: Internal model for storing payment information (may include full card number before masking).
    *   `AcquiringBankRequest`: Model for the request sent to the bank simulator.
    *   `AcquiringBankResponse`: Model for the response received from the bank simulator.
5.  **Error Handling**: Implement global exception handling using `@ControllerAdvice` for consistent error responses (e.g., `400 Bad Request` for validation errors, `404 Not Found` for unknown payment IDs).

## II. Requirement 1: Process a Payment (`POST /payments`)

1.  **API Endpoint**: Create a `PaymentController` with a `POST` method mapped to `/payments`.
2.  **Request Validation**:
    *   Apply `jakarta.validation` annotations (`@NotNull`, `@Size`, `@Min`, `@Max`, `@Pattern`) to `PaymentRequest` fields.
    *   Implement custom validators for:
        *   Card number: Length (14-19), numeric only.
        *   Expiry date: Combination of month/year must be in the future.
        *   Currency: 3 characters, validate against a predefined list of allowed ISO currency codes (max 3).
        *   Amount: Integer.
        *   CVV: Length (3-4), numeric only.
    *   If validation fails, return `HTTP 400 Bad Request` with a "Rejected" status and descriptive error messages.
3.  **Payment Processing Logic (Service Layer)**:
    *   **Generate Payment ID**: Generate a unique identifier (e.g., `UUID`) for the payment.
    *   **Store Payment Details**: Save the initial `PaymentDetails` (including the full card number) using the "test double repository".
    *   **Interact with Acquiring Bank Simulator**:
        *   Map `PaymentRequest` data to `AcquiringBankRequest`.
        *   Make an HTTP `POST` request to `http://localhost:8080/payments`.
        *   Handle bank simulator responses:
            *   `200 OK`: Parse `AcquiringBankResponse` to determine "Authorized" or "Declined" status.
            *   `503 Service Unavailable`: Map to "Declined" status or an internal server error.
            *   Other errors: Handle as appropriate (e.g., "Declined").
    *   **Update Payment Status**: Update the stored `PaymentDetails` with the status received from the bank.
    *   **Construct Response**: Create a `PaymentResponse` object, masking the card number to only show the last four digits.
    *   **Return Response**: Send the `PaymentResponse` with `HTTP 200 OK`.

## III. Requirement 2: Retrieve Payment Details (`GET /payments/{paymentId}`)

1.  **API Endpoint**: Create a `PaymentController` with a `GET` method mapped to `/payments/{paymentId}`.
2.  **Retrieve from Storage**: Use the "test double repository" to fetch `PaymentDetails` by the provided `paymentId`.
3.  **Handle Not Found**: If no payment is found for the given ID, return `HTTP 404 Not Found`.
4.  **Construct Response**: Create a `PaymentResponse` object, masking the card number to only show the last four digits.
5.  **Return Response**: Send the `PaymentResponse` with `HTTP 200 OK`.

## IV. Persistence (Test Double Repository)

1.  **Implementation**: Create a simple in-memory repository (e.g., a `ConcurrentHashMap<String, PaymentDetails>`) to store `PaymentDetails` objects, simulating a database. This will act as the "test double repository" mentioned in the `README.md`.
2.  **Interface**: Define a `PaymentRepository` interface to allow for easy swapping with a real database later if needed.

## V. Testing

1.  **Unit Tests**: Write unit tests for:
    *   `PaymentController` (mocking service layer).
    *   `PaymentService` (mocking repository and bank client).
    *   Custom validators.
    *   `PaymentRepository` (if any complex logic exists).
2.  **Integration Tests**:
    *   Test the full API flow for both processing and retrieving payments.
    *   Use `TestRestTemplate` or `WebTestClient` to call the API endpoints.
    *   Ensure interaction with the bank simulator is correctly handled (can use a mock server for the bank simulator in tests, or rely on the actual Dockerized simulator for end-to-end tests).
3.  **Mocking**: Utilize Mockito for mocking dependencies in unit tests.

## VI. Documentation

1.  **OpenAPI**: Ensure all API endpoints, request bodies, and responses are properly documented using SpringDoc OpenAPI annotations (`@Operation`, `@ApiResponse`, `@RequestBody`, `@Parameter`, etc.) so they appear correctly in the Swagger UI (`http://localhost:8090/swagger-ui/index.html`).

## VII. Implementation Considerations

*   **Code Structure**: Organize code into logical packages (e.g., `controller`, `service`, `repository`, `model`, `validation`, `client`).
*   **Immutability**: Favor immutable DTOs and models where appropriate.
*   **Logging**: Implement proper logging for debugging and operational insights.
*   **Security**: While full PCI DSS compliance is out of scope for this challenge, be mindful of handling sensitive data. The requirement to only return the last four digits of the card number is a good step.
*   **Bank Simulator**: Remember to start the bank simulator using `docker-compose up` before running the application for integration tests or local development.