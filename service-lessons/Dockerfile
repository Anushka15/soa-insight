FROM amazoncorretto:21
WORKDIR /app
COPY ./target/service-lessons-1.0-SNAPSHOT.jar service-lessons.jar
EXPOSE 8081
CMD ["java", "-jar", "service-lessons.jar"]