# AutoBridge Ghana: walking skeleton

A minimal Spring Boot application for CICS 311 Assignment 7. It registers and reads vehicle import records:
controller -> service -> repository -> PostgreSQL.

AutoBridge coordinates and monitors imports. It does not perform customs clearance.

## Status of verification
- `ImportServiceTest` (3 tests) was run and passed on 25 December 2026, using JUnit 5.9.1 and Mockito 2.23 with
  temporary stand-ins for the Spring and Jakarta annotations.
- The Maven build, controller tests, repository test, application start-up and PostgreSQL connection have **not**
  been run yet. Run `mvn verify` (below) or push to GitHub and check the CI result.

## Limits of the skeleton
There is no sign-in or per-record access control yet (ADR-003), so the server listens on 127.0.0.1 only.
Use made-up data.

## Prerequisites
- JDK 21 (`java -version`)
- Apache Maven 3.9 or later (`mvn -version`); IntelliJ IDEA's bundled Maven also works
- PostgreSQL 17, or Docker Desktop to use `compose.yaml`
- An internet connection for the first build

Open the project in IntelliJ IDEA or VS Code by opening the folder that contains `pom.xml`.

## Configure PostgreSQL
Option A, Docker (choose your own password):

    export DB_PASSWORD='choose-a-password'        # PowerShell: $env:DB_PASSWORD='choose-a-password'
    docker compose up -d

Option B, an installed PostgreSQL. In `psql` as an administrator:

    CREATE USER autobridge WITH PASSWORD 'choose-a-password';
    CREATE DATABASE autobridge OWNER autobridge;

Then set `DB_PASSWORD`. `DB_URL` and `DB_USERNAME` can override the defaults. Tables are created on start-up.

## Build, test and run
    mvn verify                  # compiles and runs all tests; tests use in-memory H2, not PostgreSQL
    mvn spring-boot:run
    mvn spring-boot:run -Dspring-boot.run.profiles=sample    # adds two made-up records if the table is empty

## Try the API
    curl -i -X POST http://127.0.0.1:8080/api/imports -H "Content-Type: application/json" \
      -d '{"make":"Toyota","model":"Corolla","yearMade":2018,"identifierType":"VIN","identifier":"1HGCM82633A004352","importerName":"Sample Importer"}'
    curl http://127.0.0.1:8080/api/imports
    curl http://127.0.0.1:8080/api/imports/1

In Windows PowerShell use `curl.exe` and put the JSON in a file: `--data "@request.json"`.

Example response (201 Created; the reference and date will differ):

    {"id":1,"reference":"AB-3F9A0C12B7D4","make":"Toyota","model":"Corolla","yearMade":2018,
     "identifierType":"VIN","maskedIdentifier":"*************4352","status":"REGISTERED","registeredOn":"2026-12-25"}

| Request | Result |
|---|---|
| Valid POST | 201 with a Location header |
| Missing field, bad VIN or chassis number, unreadable JSON | 400 |
| Unknown id | 404 |

## Create your own GitHub repository
Create an empty repository on github.com, then in this folder:

    git init
    git add .
    git commit -m "Add AutoBridge walking skeleton"
    git branch -M main
    git remote add origin https://github.com/YOUR-USERNAME/autobridge-skeleton.git
    git push -u origin main

`.github/workflows/ci.yml` runs on each push: one job runs `mvn verify`; a second starts the application against a
PostgreSQL service and registers and reads a record. Open the **Actions** tab to see the result.
