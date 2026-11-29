# Order Management System - API Automation

## Project Overview

This project demonstrates API automation testing for a simple Order Management System (OMS).

The application covers the main order flow, starting from product validation and order creation to payment processing and order confirmation.

I developed this project to demonstrate how I approach API testing, validate business scenarios, and check whether the application data is correctly stored in the database.

## Technologies Used

- Java 19
- Spring Boot 3.3.5
- Rest Assured 5.5.0
- TestNG 7.10.2
- Maven
- H2 Database
- JDBC
- GitHub Actions
- IntelliJ IDEA

## Application Flow

The main application flow is:

1. Login using valid credentials.
2. Retrieve product details.
3. Create an order.
4. Process the payment.
5. Confirm the order after successful payment.
6. Validate order, payment and event details in the database.

The application also covers negative scenarios such as invalid login, invalid product details, incorrect payment amounts and failed payments.

## Project Structure

```text
oms-end-to-end-automation
│
├── .github
│   └── workflows
│       └── ci.yml
│
├── docs
│   └── OMS_Test_Strategy.docx
│
├── src
│   ├── main
│   │   ├── java/com/oms
│   │   │   ├── controller
│   │   │   ├── entity
│   │   │   ├── event
│   │   │   ├── exceptions
│   │   │   ├── repository
│   │   │   ├── service
│   │   │   ├── OmsApplication.java
│   │   │   ├── Payment.java
│   │   │   └── PaymentService.java
│   │   │
│   │   └── resources
│   │
│   └── test
│       └── java/com/oms
│           ├── base
│           │   └── BaseTest.java
│           ├── clients
│           │   ├── AuthClient.java
│           │   ├── OrderClient.java
│           │   ├── PaymentClient.java
│           │   └── ProductClient.java
│           ├── tests
│           │   └── OrderE2ETest.java
│           └── utils
│               └── OrderTestHelper.java
│
├── pom.xml
└── README.md
```

## Test Coverage

A total of 20 API test scenarios are implemented.

| Priority | Number of Tests | Coverage |
|---|---:|---|
| P0 | 9 | Critical business flows |
| P1 | 10 | Negative and validation scenarios |
| P2 | 1 | Invalid input format |
| **Total** | **20** | |

### Main Scenarios Covered

- Valid and invalid login.
- Product details and invalid product requests.
- Order creation and quantity validation.
- Order amount calculation.
- Retrieving existing and non-existing orders.
- Successful and failed payment processing.
- Incorrect payment amount validation.
- Payment against a non-existing order.
- Successful order confirmation.
- Failed payment confirmation rejection.
- Database validation for orders, payments and order events.

## Database Validation

H2 is used as the database for this assessment.

JDBC is used to validate that the expected records are stored correctly.

The database checks cover:

- Order ID, product ID, quantity, total amount and status.
- Payment amount, order ID, transaction ID and payment status.
- Order events generated during successful and rejected confirmation attempts.

## How to Run the Project

### Prerequisites

Make sure the following are installed:

- Java 19
- Maven 3.x
- IntelliJ IDEA

### Clone the Repository

```bash
git clone https://github.com/harshitha-automation/oms-end-to-end-automation.git
```

### Open the Project

Open the cloned project in IntelliJ IDEA and allow Maven to download the required dependencies.

### Execute the Automation Tests

Run the following command from the project root:

```bash
mvn clean verify
```

The Maven configuration automatically starts the Spring Boot application, executes the API automation tests and stops the application after execution.

### Expected Result

```text
Tests run: 20, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

## CI/CD Integration

GitHub Actions is configured to execute the automation suite automatically whenever code is pushed to the `main` branch or a pull request is created against `main`.

The workflow performs the following steps:

1. Checks out the repository.
2. Sets up Java 19.
3. Caches Maven dependencies.
4. Executes the automation tests using `mvn clean verify`.
5. Uploads the generated Maven Failsafe test reports as downloadable GitHub Actions artifacts.

The workflow helps identify build failures and test failures during continuous integration.

Workflow configuration: `.github/workflows/ci.yml`

## Assumptions and Limitations

- This is a sample OMS application developed for assessment purposes.
- Authentication uses predefined test credentials.
- Product details are based on sample product data.
- Payments are simulated; no real payment gateway is integrated.
- H2 is used instead of a production database.
- The application does not include real banking or payment integrations.

## Test Strategy

The detailed test strategy is available here:

`docs/OMS_Test_Strategy.docx`

## Test Execution Status

The complete suite of 20 API automation tests was successfully executed both locally and through GitHub Actions.

**Latest verified execution results:**

| Metric | Result |
|---|---:|
| Total tests | 20 |
| Passed | 20 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build Status | SUCCESS |

The Maven Failsafe plugin generates the test execution reports, which are uploaded as downloadable artifacts through GitHub Actions.

---------------------------------------------------------------------------------------------------------------

## AI Testing Thought Process

The following section describes my conceptual approach to testing AI-based applications. AI functionality is not implemented in this OMS assessment.

### 1. How would you test a system where outputs are non-deterministic (AI-based)?

For an AI-based system, I would not expect exactly the same response every time. Instead, I would focus on whether the response is relevant, accurate and within the expected behaviour.

My approach would be:

- Prepare a set of input scenarios covering normal, negative and edge cases.
- Run the same inputs multiple times to understand variations in the output.
- Validate responses against expected criteria such as relevance, correctness, completeness and response format.
- Check how the system handles incorrect, incomplete or unexpected inputs.
- Include checks for harmful, biased or inappropriate responses.
- Monitor response quality whenever the model or prompt is changed.

### 2. What challenges do you foresee compared to traditional testing?

Traditional applications generally have predictable outputs, so we can validate them using exact expected results.

AI-based applications are different because the same input can produce different responses. Some challenges I foresee are:

- **Non-deterministic responses:** The output may vary for the same input.
- **Defining expected results:** It may not be possible to validate every response using exact text comparisons.
- **Accuracy and reliability:** A response can sound correct but still contain incorrect information.
- **Bias and hallucinations:** The system may generate misleading, biased or unsupported information.
- **Model changes:** A new model version or prompt change can affect existing behaviour.

To handle these challenges, I would combine automated checks with human evaluation and regularly monitor the quality and consistency of AI-generated responses.