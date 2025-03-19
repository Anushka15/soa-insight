FROM amazoncorretto:21
WORKDIR /app
COPY target/service-b-1.0-SNAPSHOT.jar service-b.jar
EXPOSE 8082
CMD ["java", "-jar", "service-b.jar"]