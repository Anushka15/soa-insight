FROM amazoncorretto:21
WORKDIR /app
COPY ./target/service-courses-1.0-SNAPSHOT.jar service-courses.jar
EXPOSE 8081
CMD ["java", "-jar", "service-courses.jar"]