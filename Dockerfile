FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app
COPY pom.xml mvnw ./
COPY .mvn .mvn
COPY src ./src
RUN chmod +x mvnw && ./mvnw -B -DskipTests clean package
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "target/vendor-performance-monitor-0.0.1-SNAPSHOT.jar"]
