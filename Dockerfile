FROM maven:3.8.6-openjdk-17 as build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
COPY --from=build /app/src/main/resources/certs /app/certs

ENV CA_CERT_PATH=/app/certs/ca.pem

CMD ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]