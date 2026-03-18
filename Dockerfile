FROM eclipse-temurin:21-jre-alpine

ARG JAR_NAME=hamroghar-*.jar
COPY target/${JAR_NAME} app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]