Overview
- This README describes how to run and troubleshoot the unit tests for the project (JUnit 5 + Mockito).
- Tests are located under: `src/test/java/...` (e.g. `com.swp.myleague.controller.CartControllerTest`).

Prerequisites (Windows)
- JDK 11+ (project uses Java; JDK 17/21 recommended if your environment uses them).
- Maven installed, or use the included Maven wrapper (`mvnw.cmd`).
- Internet access on first run to download test dependencies.

Run tests (CLI)
- Run all tests:
  - With wrapper: `.\mvnw.cmd test`
  - With system Maven: `mvn test`
- Run a single test class:
  - `mvn -Dtest=CartControllerTest test`
- Run a single test method:
  - `mvn -Dtest=CartControllerTest#addProductToEmptyCart_createsNewCart test`

Run tests in VS Code
- Use the Java Test Runner / Test Explorer extension.
- Open the test file and click the “Run | Debug” icons next to the test or test class.

Test framework / libs
- JUnit 5 (Jupiter)
- Mockito (Mockito JUnit 5 extension)
- Spring test mocks or `jakarta.servlet` mocks may be used in tests (some tests use `HttpSession`, `MockHttpSession`, or Mockito-mocked session).

Expected behaviour
- Tests assert controller return values (redirect/view), session updates (cart map), and interactions with `ProductService`.
- Passing result sample (Maven):
  - BUILD SUCCESS
  - Tests run: N, Failures: 0, Errors: 0, Skipped: 0

Common issues & fixes
- NumberFormatException in tests: tests that pass `null` or invalid `productAmount` may intentionally assert exception behaviour — review the test expectation.
- NullPointerException from session: controller methods use the HttpSession parameter; tests should provide a non-null mocked session or `MockHttpSession`.
- Mockito setup: ensure tests use `@ExtendWith(MockitoExtension.class)` or `MockitoAnnotations.openMocks(this)` in `@BeforeEach`.
- JUnit 5 not discovered: verify `pom.xml` has the JUnit 5 / surefire configuration compatible with the project.

How to add tests
1. Create a test class under `src/test/java/com/swp/myleague/...`.
2. Use `@ExtendWith(MockitoExtension.class)` OR call `MockitoAnnotations.openMocks(this)` in setup.
3. Mock dependencies such as `ProductService`, `Model`, `HttpServletRequest`, and `HttpSession`.
4. Follow Given–When–Then pattern in each test.

Conventions used in existing tests
- Tests use clear method names indicating scenario and expected result.
- Assertions check:
  - returned view string (`"redirect:product"`, `"Checkout"`, etc.)
  - session attribute `"cart"` contents and CartItem amounts
  - interactions with `productService` via `verify(...)`

If tests fail
- Read test stack trace to see which assertion or mock interaction failed.
- Ensure local environment JDK / Maven versions are compatible.
- If dependency injection fails in tests, ensure mocks are properly injected (`@InjectMocks`) and test class uses Mockito extension.

Contact / Notes
- The test README is intentionally concise. For CI integration or additional tooling, add project-specific instructions (build server, code coverage, etc.).