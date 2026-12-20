# Enterprise Automation Framework — Java 17 + TestNG + Playwright + Rest Assured

A starter enterprise-style test automation project with UI, API and cross-layer tests.

## Stack

- Java 17
- Maven
- TestNG
- Playwright for Java
- Rest Assured
- Allure TestNG
- ThreadLocal browser isolation
- Component-based / fluent Page Object Model
- Jenkins pipeline and Dockerfile

> Dependency versions are pinned examples, not a claim that these are the newest releases. Upgrade them deliberately and validate compatibility before adopting in a production pipeline.

## 1. Prerequisites

- JDK 17
- Maven 3.9+
- Git
- Internet access for Maven dependencies and Playwright browser installation

Verify:

```bash
java -version
mvn -version
```

## 2. Install Playwright browsers

From the project root:

```bash
mvn -q -DskipTests test
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI \
  -Dexec.args="install chromium"
```

If the Maven exec plugin is not configured, use the Playwright CLI bundled with the dependency:

```bash
java -cp "$HOME/.m2/repository/com/microsoft/playwright/playwright/1.50.0/playwright-1.50.0.jar" \
  com.microsoft.playwright.CLI install chromium
```

On Linux CI, install required system dependencies as well:

```bash
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI \
  -Dexec.args="install --with-deps chromium"
```

The official Playwright Java Docker image already includes browsers and their dependencies.

## 3. Project configuration

Edit `src/test/resources/config/qa.properties`:

```properties
ui.base.url=https://www.saucedemo.com
api.base.url=https://jsonplaceholder.typicode.com
browser=chromium
headless=true
timeout.ms=10000
navigation.timeout.ms=30000
```

The demo UI test uses the public SauceDemo training site credentials:
- username: `standard_user`
- password: `secret_sauce`

The API demo uses JSONPlaceholder. Its POST endpoint returns a mock created response but does not persist data.

### JSON response parsing with Jackson

`JsonResponseParser` centralizes JSON deserialization for Rest Assured responses. It supports typed DTOs/Java records, generic collections using `TypeReference`, and dynamic JSON using `JsonNode`. It checks for a 2xx status and a JSON content type before parsing, and reports parsing failures without dumping potentially sensitive response bodies into logs.

```java
Response response = api.get("/posts/1");
PostResponse post = JsonResponseParser.parse(response, PostResponse.class);
Assert.assertEquals(post.id(), 1);

Response listResponse = api.get("/posts");
List<PostResponse> posts = JsonResponseParser.parse(
    listResponse, new TypeReference<List<PostResponse>>() {});

Response dynamicResponse = api.get("/posts/1");
JsonNode json = JsonResponseParser.parseTree(dynamicResponse);
String title = json.path("title").asText();
```

The `PostApiTest` demonstrates parsing single-object, array, and dynamic JSON responses. Jackson Databind is already included in `pom.xml`. For your own APIs, create Java records/DTOs matching the response contract and pass the class to `JsonResponseParser.parse`.

### JSON Schema contract validation

The framework also validates API response contracts using NetworkNT JSON Schema Validator (Draft 2020-12). Keep schemas under `src/test/resources/schemas/`, version them with your API, and validate the raw response before deserializing it into a DTO. Validation checks required properties, types, nested structures, constraints, and unexpected properties when `additionalProperties` is false. Schemas are cached for reuse across parallel TestNG tests.

```java
Response response = api.get("/posts/1");
Assert.assertEquals(response.statusCode(), 200);
JsonSchemaValidator.validate(response, "schemas/posts/post-response.schema.json");
PostResponse post = JsonResponseParser.parse(response, PostResponse.class);
```

The sample includes object and array schemas in `src/test/resources/schemas/posts/`. The API test suite demonstrates successful contract checks and a negative test that detects a missing required field and a wrong data type. Update the schema intentionally when the API contract changes; strict `additionalProperties: false` makes unreviewed response-field additions visible. The validator expects a successful 2xx JSON response; assert expected HTTP status codes separately.

Override properties without editing files:

```bash
mvn clean test \
  -Dui.base.url=https://your-qa-ui.example \
  -Dapi.base.url=https://your-qa-api.example \
  -Dheadless=true
```

Environment variables are also supported. For example, `UI_BASE_URL` overrides `ui.base.url`.

## 4. Run tests

All tests:

```bash
mvn clean test
```

Only UI:

```bash
mvn clean test -Dgroups=ui
```

Only API:

```bash
mvn clean test -Dgroups=api
```

Only integration:

```bash
mvn clean test -Dgroups=integration
```

Run with a visible browser:

```bash
mvn clean test -Dheadless=false
```

Run with Firefox:

```bash
mvn clean test -Dbrowser=firefox
```



## Multi-tenancy through TestNG suite XML

The framework supports a separate tenant configuration for each TestNG `<test>` block.
Run `<test>` blocks in parallel: `TenantContext` stores the active tenant in a `ThreadLocal`,
so tenant settings do not leak between parallel workers. `ConfigManager` resolves settings
in this order: environment variable, JVM system property, active tenant XML parameter,
then `qa.properties`.

Example suite: `src/test/resources/suites/multi-tenant-suite.xml` (API) and
`multi-tenant-ui-suite.xml` (UI). Run them with:

```bash
mvn clean test -DsuiteXmlFile=src/test/resources/suites/multi-tenant-suite.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/multi-tenant-ui-suite.xml
```

Supported XML parameters include:

| XML parameter | Overrides | Purpose |
|---|---|---|
| `tenant.id` | tenant context | Tenant identifier |
| `tenant.name` | tenant context | Friendly tenant name |
| `tenant.api.base.url` | `api.base.url` | Tenant API endpoint |
| `tenant.ui.base.url` | `ui.base.url` | Tenant UI endpoint |
| `tenant.oauth.token.url` | `oauth.token.url` | Tenant identity-provider token endpoint |
| `tenant.oauth.client.id` | `oauth.client.id` | Tenant OAuth client ID |
| `tenant.oauth.client.secret` | `oauth.client.secret` | Tenant OAuth secret |
| `tenant.oauth.scope` | `oauth.scope` | Tenant OAuth scope |
| `tenant.oauth.audience` | `oauth.audience` | Tenant OAuth audience |
| `tenant.header.name` | request header | Tenant routing header (defaults to `X-Tenant-ID`) |
| `tenant.header.value` | request header | Tenant routing value (defaults to `tenant.id`) |

`ApiSpecFactory` automatically adds the tenant routing header to API requests when
`tenant.id` is set. UI tests automatically use the tenant's `ui.base.url`. API and UI
test base classes initialize and clear the tenant context around each test. Plain API
tests should extend `TenantAwareTest`; OAuth API tests should extend `BaseApiTest`;
UI tests should extend `BaseUiTest`.

Do not put real secrets in suite XML. Use environment references such as
`<parameter name="tenant.oauth.client.secret" value="env:ALPHA_OAUTH_CLIENT_SECRET" />`
(or `sys:property.name`) and inject the secret through CI credentials. The `env:` and
`sys:` reference is resolved at runtime and is not logged. Use distinct credentials and
least-privilege test accounts per tenant. The sample suite uses public demo URLs for
illustration; replace them with your tenant endpoints and ensure the application actually
recognizes the configured tenant header.

## TestNG retry analyzer

The framework registers `RetryAnnotationTransformer` in the root `testng.xml` and
all dedicated suite XML files. It automatically attaches `RetryAnalyzer` to test
methods that do not already define a custom retry analyzer.

Retry configuration:

```bash
# One retry after the first failure (default)
mvn clean test -Dretry.enabled=true -Dretry.max=1

# Allow up to two retries
mvn clean test -Dretry.enabled=true -Dretry.max=2

# Disable automatic retries
mvn clean test -Dretry.enabled=false
```

A retry is a new execution attempt, not proof that the underlying issue is fixed.
Use retries primarily for transient infrastructure failures. Avoid automatic
retries for non-idempotent operations (for example, creating payments or users)
unless tests use unique data and cleanup/idempotency controls. The OAuth protected
API test and other test methods inherit the same retry policy unless they declare
a custom analyzer.

## 5. TestNG suite XML files

The default root `testng.xml` runs UI, API and integration tests. Additional suites are under
`src/test/resources/suites/`:

```bash
mvn clean test -DsuiteXmlFile=src/test/resources/suites/api-suite.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/ui-suite.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/smoke-suite.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/regression-suite.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/integration-suite.xml
```

## 6. API and UI session management

- `ApiSessionManager` keeps the authenticated API session in a `ThreadLocal`, isolating parallel TestNG workers.
- `OAuthTokenManager` caches the Client Credentials token per worker and obtains a new token before expiry.
- `BaseApiTest` creates and clears the API session around each test method.
- `BrowserManager` creates a fresh Playwright `BrowserContext` and `Page` per UI test, with a unique session ID.
- `BrowserManager.saveStorageState(Path)` can persist browser authentication state when deliberately required. Treat storage-state files as credentials: do not commit or publish them.

Example authenticated API test:

```java
public class MyProtectedApiTest extends BaseApiTest {
    private final ApiClient api = new ApiClient();

    @Test(groups = "oauth")
    public void getProtectedResource() {
        api.getAuthenticated("/api/protected").then().statusCode(200);
    }
}
```

Configure OAuth using environment variables:

```bash
export OAUTH_TOKEN_URL="https://identity.example.com/oauth2/token"
export OAUTH_CLIENT_ID="your-client-id"
export OAUTH_CLIENT_SECRET="your-client-secret"
export OAUTH_SCOPE="api.read"
export API_BASE_URL="https://your-api.example.com"
export OAUTH_PROTECTED_PATH="/api/protected"

mvn clean test -DsuiteXmlFile=src/test/resources/suites/oauth-suite.xml
```

The OAuth suite is intentionally excluded from the default suite because it requires a real identity provider and protected endpoint. The implementation assumes Client Credentials with HTTP Basic client authentication by default. Set `-Doauth.client.credentials.in.body=true` only if your provider requires credentials in the form body.

The Client Credentials grant usually does not issue a refresh token. This framework renews the access token by requesting another token when the cached token nears expiry. A provider-specific refresh-token flow should be implemented only if your provider and grant support it.

## 7. Allure report

The tests write results to `target/allure-results`.

Install the Allure command-line tool, then:

```bash
allure serve target/allure-results
```

Or generate a static report:

```bash
allure generate target/allure-results --clean -o target/allure-report
allure open target/allure-report
```

## 8. OAuth2 client credentials

Set the following properties or environment variables in a secure CI secret store:

```properties
oauth.token.url=https://identity.example.com/oauth2/token
oauth.client.id=your-client-id
oauth.client.secret=your-client-secret
oauth.scope=api.read api.write
```

`OAuthTokenManager.token()` requests and caches a token per test thread. The example assumes HTTP Basic client authentication and the OAuth2 client-credentials grant. Adapt the token request if your identity provider requires a different client-authentication method.

Never commit client secrets or access tokens to source control.

## 9. Architecture and extension points

```text
TestNG tests
  ├── UI tests
  │    └── Page objects
  │         └── reusable components
  │              └── Playwright BrowserContext / Page
  ├── API tests
  │    └── ApiClient
  │         └── Request specification / filters / OAuth
  └── Integration tests
       └── API setup + UI verification

Shared:
  ConfigManager, ScenarioContext, listeners, models, reporting
```

Recommended next production hardening:
1. Add JSON schema validation and contract tests.
2. Add request/response body logging with recursive JSON secret masking.
3. Add API token expiry-aware caching and refresh.
4. Add per-test trace attachment and retain trace files on failure.
5. Add database setup/cleanup and deterministic test-data builders.
6. Add environment-specific test suites and tags.
7. Add service virtualization for unstable dependencies.
8. Add a test-data cleanup strategy and unique data per parallel worker.
9. Add quality gates, flaky-test tracking and trend reporting.
10. Keep tests independent; do not rely on execution order.

## 10. Parallel execution notes

The `BrowserManager` stores Playwright, Browser, BrowserContext and Page in ThreadLocal variables. Each TestNG worker owns its own browser stack. Do not share Playwright objects across threads.

The sample suite runs TestNG `<test>` blocks in parallel. If you switch to `parallel="methods"`, ensure each test gets a fresh browser context and all mutable test data is isolated. API request specifications are created per request in this starter.

## 11. Important demo limitation

The integration example creates a mock post through JSONPlaceholder and then logs into SauceDemo. These are separate public demo systems; they do not share a user or backend. For a real API-to-UI journey, replace the sample API and UI endpoints with your application and use an API operation that provisions data the UI can actually display.

## 12. Troubleshooting

### Browser executable missing

Install browsers with Playwright CLI as shown above.

### Browser fails in Linux

Use the Playwright Java Docker image or install browser system dependencies.

### API 401 / 403

Check token URL, client credentials, scopes, audience and authorization header format.

### Tests time out

Check selectors, application readiness and the configured `timeout.ms` / `navigation.timeout.ms`.

### TestNG group selection

The suite XML has explicit group includes. If you need to run a different group, update `testng.xml` or create a separate suite XML for that pipeline stage.

### Parallel test data collision

Use unique test data per worker (UUID), avoid shared mutable static state, and clean up created data safely.


## PostgreSQL test-data repository

The optional PostgreSQL integration keeps reusable test accounts in a central database.
`TestUserRepository` reads an active account by alias using JDBC prepared statements.
`DatabaseBackedLoginTest` demonstrates the flow: read credentials from PostgreSQL,
submit them through the real application login page, and let the application create
its authenticated session. The framework does not insert application session rows or
fabricate session cookies/tokens in the database. Existing API `ThreadLocal` sessions
and Playwright browser contexts continue to isolate parallel tests.

Start PostgreSQL (Docker required):

```bash
docker compose -f docker-compose-postgres.yml up -d
```

Run the database-backed test suite:

```bash
mvn clean test -DsuiteXmlFile=src/test/resources/suites/database-suite.xml
```

Connection settings can be overridden using environment variables or JVM properties:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/automation_test
export DB_USERNAME=automation_user
export DB_PASSWORD=change_me_locally
mvn clean test -DsuiteXmlFile=src/test/resources/suites/database-suite.xml
```

The schema and seed data are in `src/test/resources/db/init.sql`. The included
credentials are for the public SauceDemo training site only. For a real application,
use dedicated non-production accounts and restrict database permissions. Do not store
production passwords or long-lived tokens in plaintext. Prefer a secrets manager or
encrypted secret references, rotate test credentials, and keep DB passwords in CI secret
variables rather than source control. Add only non-sensitive session metadata to a
separate audit table if test observability requires it; do not persist live session tokens.
