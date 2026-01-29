# Banking App (Prototype)

This is a prototype for banking app that manages accounts and balances on these accounts.

## Getting Started

To build, run and test this app as a developer, you need:
- JDK 21
- Maven 3.9
- PostgreSQL 18 (optional)
- Docker (optional)

Check out the repository and run:
```bash
mvn spring-boot:run
```

You should see something similar to the following output:
```
2026-01-28T19:23:07.176+01:00  INFO 25548 --- [demo] [main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
2026-01-28T19:23:07.182+01:00  INFO 25548 --- [demo] [main] de.paus.banking.demo.BankingApplication     : Started DemoApplication in 2.982 seconds (process running for 3.219)
2026-01-28T19:23:07.226+01:00  WARN 25548 --- [demo] [main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-01-28T19:23:07.226+01:00  WARN 25548 --- [demo] [main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
```

You can explore the available API endpoints via OpenAPI/SwaggerUI at:
http://localhost:8080/swagger-ui/index.html

## Build and Run

To build the app, run:
```bash
mvn package
```

You can run the app via:
```bash
java -jar .\target\demo-0.0.1-SNAPSHOT.jar
```

## Run in Docker

The app and a PostgresSQL database can be run in Docker.

```bash
mvn package # Make sure to build the application before deploying 

cd deployment
docker compose up
```

You can check the status of the deployment via `docker compose ps`.
This should show you something similar to:
```
NAME                   IMAGE                COMMAND                  SERVICE             CREATED              STATUS                        PORTS
deployment-backend-1   deployment-backend   "java -jar /app.jar …"   backend             About a minute ago   Up About a minute (healthy)   0.0.0.0:8080->8080/tcp
postgres_db            postgres:18          "docker-entrypoint.s…"   database            About a minute ago   Up About a minute (healthy)   0.0.0.0:5433->5432/tcp
```

Again, you can check the OpenAPI/Swagger documentation at http://localhost:8080/swagger-ui/index.html.

To stop the deployment, press Ctrl+C or run:
```
docker compose down
```

