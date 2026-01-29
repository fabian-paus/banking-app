FROM eclipse-temurin:21-jre

RUN addgroup spring
RUN adduser spring --ingroup spring
USER spring:spring

ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar

ENTRYPOINT ["java", "-jar", "/app.jar", "--spring.profiles.active=docker"]

# Build with:
# > docker build -t banking-app/backend .
#
# Run with:
# > docker run -p 8080:8080 banking-app/backend