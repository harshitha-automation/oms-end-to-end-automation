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
│   └── OMS_Test_Strategy_Human_Written.docx
│
├── src
│   ├── main
│   │   └── java/com/oms
│   │       ├── controller
│   │       ├── entity
│   │       ├── event
│   │       ├── exception
│   │       ├── repository
│   │       └── service
│   │
│   └── test
│       └── java/com/oms
│           ├── base
│           ├── clients
│           ├── tests
│           └── utils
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
| Total | 20 | |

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
git clone https://github.com/harshitplha-automation/oms-end-to-end-automation.git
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

GitHub Actions is configured to execute the automation suite automatically whenever code is pushed to the main branch or a pull request is created against main.

The workflow:

1. Checks out the repository.
2. Sets up Java 19.
3. Caches Maven dependencies.
4. Executes `mvn clean verify`.
5. Reports whether the build and tests passed or failed.

Workflow configuration:

`.github/workflows/ci.yml`

## Assumptions and Limitations

- This is a sample OMS application developed for assessment purposes.
- Authentication uses predefined test credentials.
- Product details are based on sample product data.
- Payments are simulated; no real payment gateway is integrated.
- H2 is used instead of a production database.
- The application does not include real banking or payment integrations.

## Test Strategy

The detailed test strategy is available here:

`docs/OMS_Test_Strategy_Human_Written.docx`

## Test Execution Status

The complete suite of 20 API automation tests has been executed locally.

**Latest verified result:** 20 passed, 0 failed, 0 errors.

