MailReader (Spring Boot)
=========================================

Description
-----------
The Mail Reader is a portal application that allows users to register and maintain a set of accounts with different mail servers.

This application was originally built on Apache Struts 1 and has been migrated to **Spring Boot 4.0.6**.
The build tool is **Gradle (Kotlin DSL)** and the view layer uses **Thymeleaf**.

Requirements
------------
- JDK 17 or later

How to run
----------

- Run the application with the Gradle wrapper:

```bash
./gradlew bootRun
```

- Or build and run the executable jar:

```bash
./gradlew clean build
java -jar build/libs/mailreader-1.0.0.jar
```

- Open the following URL with your browser.

  http://localhost:8080/struts-mailreader/

Sample account
--------------
- Username: `user`
- Password: `pass`

Notes on the migration
-----------------------
- Struts `Action` classes were replaced by Spring MVC `@Controller`s (see `web` package).
- JSP pages were rewritten as Thymeleaf templates under `src/main/resources/templates`.
- The Struts `ApplicationResources` bundles were converted to Spring `messages*.properties`
  (English, Japanese and Russian) under `src/main/resources`.
- The in-memory data access layer (`dao` package) was preserved; its XML loading was
  switched from Commons Digester to the standard JDK DOM parser.
