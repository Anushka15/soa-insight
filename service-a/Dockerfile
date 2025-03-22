FROM amazoncorretto:21
WORKDIR /app
COPY ./target/service-a-1.0-SNAPSHOT.jar service-a.jar
EXPOSE 8081
CMD ["java", "-jar", "service-a.jar"]