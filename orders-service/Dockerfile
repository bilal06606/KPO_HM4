FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY payments-service/pom.xml payments-service/pom.xml
COPY orders-service/pom.xml orders-service/pom.xml
RUN mvn -q -pl orders-service -am -DskipTests package || true
COPY orders-service orders-service
RUN mvn -q -pl orders-service -am -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/orders-service/target/orders-service-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]
