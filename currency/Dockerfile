FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src src
RUN mvn -DskipTests clean package

FROM eclipse-temurin:21-jre
WORKDIR /app

ENV SPRING_DATA_MONGODB_URI=mongodb://mongo:27017/currency_db
ENV SERVER_PORT=8082

COPY --from=build /app/target/currency-converter-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
