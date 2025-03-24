FROM amazoncorretto:21
WORKDIR /app
COPY ./target/service-user-management-1.0-SNAPSHOT.jar service-user-management.jar
EXPOSE 8085
CMD ["java", "-jar", "service-user-management.jar"]