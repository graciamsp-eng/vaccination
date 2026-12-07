FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn -DskipTests package

FROM eclipse-temurin:17-jre
COPY --from=build /app/target/vaccination-1.0.0.jar app.jar
CMD ["java", "-Xmx380m", "-jar", "app.jar"]
