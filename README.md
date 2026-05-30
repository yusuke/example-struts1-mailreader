Spring MailReader
=========================================

Description
-----------
The MailReader is a portal application that allows users to register and maintain a set of accounts with different mail servers.

Originally an Apache Struts 1 example application, it has been migrated to **Spring Boot 4** (Spring MVC + Thymeleaf), built with **Gradle (Kotlin DSL)**. The in-memory user database, the session-based logon, and the application's screens and message resources are preserved.

Requirements
------------
- Java 21+

How to run
----------

Run the application directly with the Gradle wrapper:

```bash
./gradlew bootRun
```

Or build and run the executable jar:

```bash
./gradlew clean build
java -jar build/libs/mailreader-1.0.0.jar
```

Then open the following URL with your browser:

  http://localhost:8080/

A sample account is preloaded: username `user`, password `pass`.

Run in a container
------------------

```bash
./scripts/deploy-local.sh
```

This builds a Docker/Podman image (multi-stage Gradle build) and runs it on port 8080.

Running the tests
-----------------

```bash
./gradlew test
```
