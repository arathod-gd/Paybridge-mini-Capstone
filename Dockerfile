FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package dependency:copy-dependencies -DincludeScope=runtime

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/classes ./classes
COPY --from=build /app/target/dependency ./dependency
ENV PAYBRIDGE_DB_URL=jdbc:postgresql://db:5432/paybridge
ENV PAYBRIDGE_DB_USER=postgres
ENV PAYBRIDGE_DB_PASSWORD=postgres
ENTRYPOINT ["java", "-cp", "/app/classes:/app/dependency/*", "org.paybridge.Main"]
CMD []
