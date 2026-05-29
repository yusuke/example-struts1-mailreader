FROM docker.io/eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY build/libs/mailreader-1.0.0.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
