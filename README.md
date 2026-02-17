# Grails 7 - Spring Boot LiquibaseAutoConfiguration Conflict

Demonstrates that Spring Boot's `LiquibaseAutoConfiguration` is active when the Grails Database Migration Plugin is on the classpath, causing both systems to attempt Liquibase management.

## Reproduce

```bash
./gradlew bootRun
# In another terminal:
curl http://localhost:8080/bugDemo/index
```

**Expected (bug present):**
```json
{"bug_present":true,"detail":"LiquibaseAutoConfiguration is in the matched auto-configuration set","message":"..."}
```

## Workaround

Add to `application.yml`:

```yaml
spring:
  liquibase:
    enabled: false
```

Then restart and re-test - `bug_present` should be `false`.

## What This App Does

- `Book` domain class with a Liquibase changelog (`grails-app/migrations/changelog.groovy`)
- Database Migration Plugin configured with `updateOnStart: true`, `dbCreate: none`
- `BugDemoController` at `/bugDemo/index` reads the `ConditionEvaluationReport` to detect whether `LiquibaseAutoConfiguration` was matched by Spring Boot
- No `spring.liquibase.enabled: false` - intentionally left out to show the conflict

## Versions

- Grails 7.0.7 / Spring Boot 3.5.10 / Groovy 4.0.30

