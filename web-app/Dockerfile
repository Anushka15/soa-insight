FROM amazoncorretto:21
WORKDIR /app
COPY target/web-app-1.0-SNAPSHOT.jar web-app.jar
EXPOSE 8083
CMD ["java", "-jar", "web-app.jar"]