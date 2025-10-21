# Use Eclipse Temurin JDK 17
FROM eclipse-temurin:17-jdk-jammy

ARG JAR_FILE=target/*.jar

WORKDIR /app

# copy built jar
COPY ${JAR_FILE} app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]