# REST Assured API Automation Framework

Production-grade REST API test automation framework built with **REST Assured 5**, **Java 11**, and **TestNG** targeting the [Reqres.in](https://reqres.in) public REST API.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 11 |
| Build tool | Maven |
| API Automation | REST Assured 5.4 |
| Test Framework | TestNG 7.10 |
| Serialization | Jackson + Lombok |
| Contract Testing | JSON Schema Validator |
| Primary Report | Allure Report |
| Secondary Report | ExtentReports 5 (dark theme) |
| Logging | Log4j2 |
| Test Data | Java Faker |
| Assertions | AssertJ (fluent) |
| Config | Owner (typed properties) |
| CI/CD | GitHub Actions |

---

## Project Structure

```
rest-assured-api-framework/
├── src/
│   ├── main/java/com/api/framework/
│   │   ├── base/
│   │   │   ├── BaseApi.java              # RequestSpec / ResponseSpec builders
│   │   │   └── BaseTest.java             # TestNG suite lifecycle
│   │   ├── config/
│   │   │   ├── ConfigReader.java         # Typed config interface (Owner)
│   │   │   └── ConfigManager.java        # Thread-safe singleton accessor
│   │   ├── clients/
│   │   │   ├── AuthApiClient.java        # POST /login, POST /register
│   │   │   └── UserApiClient.java        # Full CRUD on /users
│   │   ├── models/
│   │   │   ├── request/
│   │   │   │   ├── LoginRequest.java     # Lombok @Builder POJO
│   │   │   │   └── UserRequest.java
│   │   │   └── response/
│   │   │       ├── LoginResponse.java
│   │   │       ├── UserData.java
│   │   │       ├── UserListResponse.java
│   │   │       ├── SingleUserResponse.java
│   │   │       └── CreateUserResponse.java
│   │   ├── listeners/
│   │   │   ├── TestListener.java         # Pass/fail/skip hooks → Extent
│   │   │   └── ExtentReportManager.java  # Thread-safe report manager
│   │   └── utils/
│   │       ├── FakerUtils.java           # Dynamic test data factory
│   │       └── AssertionUtils.java       # Reusable assertion helpers
│   └── test/
│       ├── java/com/api/tests/
│       │   ├── AuthApiTest.java          # Login, registration, negative auth
│       │   ├── UserApiTest.java          # GET / POST / PUT / PATCH / DELETE
│       │   ├── ContractTest.java         # JSON Schema validation
│       │   └── EndToEndWorkflowTest.java # Chained multi-step API flows
│       └── resources/
│           ├── config.properties
│           ├── log4j2.xml
│           ├── schemas/
│           │   ├── user-list-schema.json
│           │   ├── single-user-schema.json
│           │   └── create-user-schema.json
│           ├── testng-regression.xml
│           ├── testng-smoke.xml
│           └── testng-contract.xml
├── .github/workflows/api-tests.yml
└── pom.xml
```

---

## Prerequisites

| Requirement | Version |
|------------|---------|
| Java JDK | 11 or higher |
| Maven | 3.8+ |
| Internet | Required (tests hit Reqres.in) |

---

## Quick Start

```bash
# Clone
git clone https://github.com/sahookrushna391-source/rest-assured-api-framework.git
cd rest-assured-api-framework

# Run smoke tests
mvn test -Psmoke

# Run full regression suite
mvn test -Pregression

# Run contract / schema tests only
mvn test -Pcontract

# Generate and view Allure report
mvn allure:serve
```

---

## Test Suites

| Command | Suite | Tests |
|---------|-------|-------|
| `mvn test -Psmoke` | Smoke — critical paths | ~10 |
| `mvn test -Pregression` | Full regression | ~25 |
| `mvn test -Pcontract` | JSON schema contracts | 4 |

---

## Framework Design

### 1. Three-Layer Architecture

```
Tests  →  API Clients  →  BaseApi (REST Assured specs)
```

Tests never call REST Assured directly. Every HTTP call goes through a typed API client, making tests readable and refactoring-safe.

### 2. RequestSpecification Builder

`BaseApi` builds reusable `RequestSpecification` objects with base URI, content type, logging, and Allure filter pre-configured:

```java
protected RequestSpecification getRequestSpec() {
    return new RequestSpecBuilder()
            .setBaseUri(config.baseUrl())
            .setContentType(ContentType.JSON)
            .addFilter(new AllureRestAssured())   // logs every request to Allure
            .log(LogDetail.ALL)
            .build();
}
```

### 3. Lombok POJO + Builder Pattern

Clean, readable request construction with zero boilerplate:

```java
UserRequest request = UserRequest.builder()
        .name(FakerUtils.fullName())
        .job(FakerUtils.jobTitle())
        .build();
```

### 4. JSON Schema Contract Testing

Every critical response is validated against a JSON Schema to catch contract breaks early:

```java
response.then().assertThat()
        .body(matchesJsonSchemaInClasspath("schemas/user-list-schema.json"));
```

### 5. Chained End-to-End Workflows

Tests simulate real API consumers — authenticate, then use the session across multiple requests:

```
Login → Create User → Read → PUT Update → PATCH Update → Delete
```

### 6. Response Time Assertions

Every test implicitly validates response time. Breaching the threshold fails the test:

```java
assertThat(response.getTime()).isLessThan(config.maxResponseTime()); // 3000ms
```

---

## Reports

### Allure (primary)
```bash
mvn test -Pregression
mvn allure:serve        # opens live in browser
```
Every request and response body is captured automatically via the `AllureRestAssured` filter.

### ExtentReports (secondary)
Auto-generated at `reports/extent/APIReport_<timestamp>.html`.

---

## CI/CD Pipeline

```
push / PR
    │
    ▼
compile & validate
    │
    ├── smoke tests     (PRs only)
    ├── regression      (push to main) → Allure + Extent artifacts
    └── contract tests  (push to main)
```

---

## Test Coverage

| Class | Tests | Groups |
|-------|-------|--------|
| `AuthApiTest` | 5 | smoke, regression |
| `UserApiTest` | 10 | smoke, regression |
| `ContractTest` | 4 | contract, regression |
| `EndToEndWorkflowTest` | 3 | smoke, regression |
| **Total** | **22** | |
