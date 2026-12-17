# Clinic Appointment System — Testing Project

This repository contains a Java 17 Maven console application for booking and managing clinic appointments. It is organized around the team's five testing work areas below.

## 1. JUnit — Booking and Viewing Appointments

**Status: Completed**

JUnit 5 tests for booking and viewing patient appointments are in `src/test/java/clinic/service/AppointmentBookingTest.java`. The test setup uses in-memory repositories and a fixed clock so appointment-time checks are repeatable.

Covered scenarios include:

- Successful booking and appointment details.
- Invalid patient or doctor IDs and a missing date.
- Unknown and unavailable doctors.
- Appointments at the current time or in the past.
- The three-active-appointments limit.
- Doctor and patient time conflicts.
- Listing only the requested patient's appointments, empty results, and invalid patient IDs.

**Recorded run:** IntelliJ IDEA Maven `package` completed with `BUILD SUCCESS`; 10 tests ran with 0 failures and 0 errors.

To run the tests from a terminal with Maven installed, open the directory containing `pom.xml` and run:

```powershell
mvn test
```

In IntelliJ IDEA, open the Maven tool window and run **Lifecycle → test**.

## 2. JUnit — Cancellation, Rescheduling, and Status Lifecycle

**Status: Pending**

This section is reserved for tests covering cancellation, rescheduling, confirmation, check-in, completion, and appointment status transitions.

## 3. Mockito and JaCoCo

**Status: Pending**

This section is reserved for isolated service tests with Mockito and the JaCoCo line, branch, method, and instruction coverage results. JaCoCo is configured in `pom.xml`; coverage results still need to be recorded and reviewed.

## 4. PIT Mutation Testing

**Status: Pending**

This section is reserved for the PIT run, mutation score, surviving mutants, and any test improvements made from the results.

## 5. JMeter Performance Testing and Final Report

**Status: Pending**

This section is reserved for the JMeter test plan and performance results, followed by the final report covering the project overview, objectives, test results, detected defects, conclusion, and team contributions.
