# REST Assured API Test Automation Framework

[![API Tests](https://github.com/salman-118114/api-test-automation-restassured/actions/workflows/tests.yml/badge.svg)](https://github.com/salman-118114/api-test-automation-restassured/actions/workflows/tests.yml)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5.5-4CAF50)
![TestNG](https://img.shields.io/badge/TestNG-7.10-FF6C37)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven&logoColor=white)
![Allure](https://img.shields.io/badge/report-Allure-FFB400)
![Tests](https://img.shields.io/badge/tests-20%20passing-brightgreen)

A layered API test automation framework built with **Java 17, REST Assured, TestNG and Maven**. It tests the
public [Restful Booker](https://restful-booker.herokuapp.com/apidoc/index.html) API: token authentication, the
full booking CRUD lifecycle, search filters and security (negative) cases.

It is the structure I use when setting up API automation for a team: thin tests, reusable clients and specs,
typed models, schema contracts, isolated test data and a report that people outside QA can read.

## What it shows

| Area | How it's done |
|---|---|
| **Layered design** | `tests → clients → specs → config`, so tests read like specifications |
| **Request/response specs** | Shared `RequestSpecification` (base URI, headers, Allure filter) and `ResponseSpecification` (status, content type, response-time SLA) |
| **POJO serialization** | Java 17 **records** serialized and deserialized with **Jackson** (`LocalDate` via JSR-310) |
| **Contract testing** | **JSON Schema** validation of auth, booking, booking-list and create-response payloads |
| **Data-driven tests** | TestNG `@DataProvider` (including a parallel provider) for invalid credentials and booking payloads |
| **Test data** | Unique, realistic data from Datafaker. Every booking a test creates is deleted afterwards |
| **Auth handling** | Thread-safe cached admin token, sent as a cookie for PUT, PATCH and DELETE |
| **Groups / suites** | `smoke`, `regression`, `negative` groups. `testng.xml` (regression) and `testng-smoke.xml` |
| **Parallel execution** | TestNG `parallel="classes"`, 4 threads |
| **Resilience** | Global `IRetryAnalyzer` applied via an annotation transformer (configurable retry count) |
| **Environment config** | `config.properties`, overridable with `-Dkey=value` or env vars (`BASE_URL`, ...) |
| **Logging** | SLF4J test lifecycle logs, full request/response logged automatically when a check fails |
| **Reporting** | **Allure** with every request/response attached, epics/features, severity and environment info |
| **CI/CD** | GitHub Actions: `mvn test`, Allure report artifact, job summary, optional GitHub Pages deploy |

## Test coverage (20 tests)

| Feature | Scenarios |
|---|---|
| Health check | `GET /ping` returns 201 |
| Authentication | Valid credentials return a schema-valid token · wrong password / unknown user / empty credentials rejected (data-driven) |
| Create booking | Create + schema + payload echo · 3 data-driven payloads (long stay, zero price, unicode names) · missing required fields rejected |
| Read booking | Get by id (schema + equality) · list ids (schema) · filter by first/last name · unknown id → 404 |
| Update booking | Full `PUT` with token · partial `PATCH` · `PUT` without token → 403 · `PUT` with an invalid token → 403 and data unchanged |
| Delete booking | `DELETE` with token, then `GET` → 404 · `DELETE` without token → 403 and booking still exists |

## Project structure

```
api-test-automation-restassured/
├── .github/workflows/tests.yml          # CI: mvn test, Allure report, Pages
├── pom.xml
├── testng.xml                           # regression suite (all tests)
├── testng-smoke.xml                     # smoke suite
└── src/test
    ├── java/com/salman/api
    │   ├── base/BaseTest.java           # shared clients, data setup and cleanup
    │   ├── clients/                     # AuthClient, BookingClient (one method per endpoint)
    │   ├── config/ConfigManager.java    # properties → system props → env vars
    │   ├── data/                        # BookingDataFactory, TestDataProviders
    │   ├── listeners/                   # RetryAnalyzer, RetryTransformer, TestLogListener
    │   ├── models/                      # Booking, BookingDates, BookingResponse, AuthRequest
    │   ├── specs/SpecFactory.java       # request/response specifications
    │   └── tests/                       # Auth, Create, Get, Update, Delete, HealthCheck
    └── resources
        ├── config/config.properties
        ├── schemas/*.json               # JSON Schema contracts
        └── simplelogger.properties
```

## Running it

Requires JDK 17+ and Maven 3.9+.

```bash
mvn test                                  # full regression suite
mvn test -Dsuite=testng-smoke.xml         # smoke suite
mvn test -Dbase.url=https://my-env.example.com
mvn test -Drequest.log.enabled=true       # log every request/response
mvn allure:serve                          # build the Allure report and open it
mvn allure:report                         # static report in target/site/allure-maven-plugin
```

## Report

Allure overview:

![Allure overview](docs/allure-overview.png)

Each test has its HTTP request and response attached:

![Allure test detail](docs/allure-test-detail.png)

## Notes on the API under test

* Restful Booker answers **418** unless `Accept` is exactly `application/json`, so the request spec sets it explicitly.
* Validation errors on `POST /booking` return **500** instead of 400. The negative test asserts that the request
  is rejected and that nothing is created, and documents the behavior as a finding.
* Bad credentials on `POST /auth` return **200** with `{"reason":"Bad credentials"}`, which the tests assert.

## Tech stack

Java 17 · REST Assured 5 · TestNG 7 · Maven · Jackson · JSON Schema Validator · AssertJ · Datafaker · Allure ·
SLF4J · GitHub Actions

---

**Author:** Mohammed Salman Khan Pathan, QA Automation Engineer (Playwright, Selenium, API and AI/LLM testing)
