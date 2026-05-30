# Build the executable Spring Boot jar
FROM docker.io/eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace
COPY . .
RUN ./gradlew --no-daemon clean bootJar

# Run the application
FROM docker.io/eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar /app/app.jar
EXPOSE 8080 5005
# DEBUG_PORT, if set, enables remote JVM debugging on that port.
ENTRYPOINT ["sh", "-c", "java ${DEBUG_PORT:+-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:$DEBUG_PORT} -jar /app/app.jar"]
