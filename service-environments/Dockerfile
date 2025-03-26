FROM amazoncorretto:21
WORKDIR /app
COPY ./target/service-environments-1.0-SNAPSHOT.jar service-environments.jar
EXPOSE 8081
CMD ["java", "-jar", "service-environments.jar"]