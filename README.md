# Atelier 3 - JEE

A Java web application demonstrating custom JSP tag libraries for string, number, and date/time operations.

## Features

- **Strings:** repeat and mask text, check anagrams, analyze characters, and process words.
- **Numbers:** calculate statistics, list primes and prime factors, solve quadratic equations, and generate Fibonacci sequences and multiplication tables.
- **Date and time:** format dates, calculate durations, add time, convert time zones, and generate calendars.

## Requirements

- Java 8 or later
- A Servlet 4.0-compatible application server, such as Apache Tomcat 9

## Build

Build the WAR with the included Maven Wrapper:

```bash
./mvnw clean package
```

On Windows, run `mvnw.cmd clean package`.

The generated application is `target/atelier3-1.0-SNAPSHOT.war`.

## Run

Deploy the WAR to your application server, then open the application's context path in a browser. The home page links to each tag-library demo:

- `/teststringsplustag`
- `/testnumbersplustag`
- `/testtimesplustag`
