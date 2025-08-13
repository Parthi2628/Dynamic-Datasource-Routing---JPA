# Dynamic Datasource Routing (JPA / Hibernate)

A **library** for Spring (Boot 3.x, Java 17) that routes **READ** vs **WRITE** JPA/Hibernate operations to separate PostgreSQL endpoints driven by `@Transactional(readOnly=true)`. Credentials are resolved by the **AWS Secrets Manager JDBC driver** (no plaintext password).

---

## How it works
- The aspect inspects `@Transactional` on service/repo methods.
  - `readOnly=true` → `DataSourceType.READ`
  - otherwise → `DataSourceType.WRITE`
- `RoutingDataSource` returns the **READ**/**WRITE** physical `DataSource` accordingly.
- JPA’s `EntityManagerFactory` and `JpaTransactionManager` are wired to the **routing** DataSource.

## Project layout
```
src/
  main/java/
    aspect/DataSourceRoutingAspect.java
    com/example/config/
      AppConfig.java
      DataSourceConfig.java
      JpaConfig.java
      RoutingDataSource.java
    model/User.java         (@Entity)
    repo/UserRepository.java
    routing/
      DataSourceContextHolder.java
      DataSourceType.java
    service/UserService.java
  main/resources/
    application.properties
```

## Install / Build
```bash
mvn -q -DskipTests package
```

## Configure
```properties
spring.datasource.write.url=jdbc-secretsmanager:postgresql://<rds-proxy-write>:5432/<db>
spring.datasource.read.url=jdbc-secretsmanager:postgresql://<rds-proxy-read>:5432/<db>
spring.datasource.username=<aws_secret_name>

spring.jpa.hibernate.ddl-auto=none
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

## Usage example
```java
@Service
public class UserService {
  private final UserRepository repo;
  public UserService(UserRepository repo){ this.repo = repo; }

  @Transactional(readOnly = true)   // READ path
  public User get(Long id){ return repo.findById(id).orElse(null); }

  @Transactional                     // WRITE path
  public User create(String n, String e){ return repo.save(new User(null, n, e)); }
}
```

## Notes
- For pooling, use HikariCP (default in Boot). Set driver class to `com.amazonaws.secretsmanager.sql.AWSSecretsManagerPostgreSQLDriver` and keep `jdbc-secretsmanager:` URLs.
- Ensure your AWS secret JSON has username/password/host etc. as required by the Secrets Manager JDBC driver.
