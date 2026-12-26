# LHM: Restart Treatment Course

Java implementation of the Assignment 1 design (Mohammed Yasin Sham, 33126934).

## Run it in NetBeans

The project is set to JDK 23, so NetBeans needs JDK 23 or later. For an older JDK, go to
Project Properties > Sources and lower "Source/Binary Format" (17 or later).

1. Unzip, then File > Open Project > `LHMTreatmentCourse`.
2. Run Project (F6) runs the five scenarios in `lhm.app.LHMApp`.
3. Test Project (Alt+F6) runs the 35 JUnit 4 tests. JUnit is included in `lib/`.

## Where each part of the design is

| Assignment 1 | Code |
|---|---|
| Figure 2, class diagram | `lhm.model`, `lhm.system.LHMCourseSystem` |
| Figure 3, sequence diagram | `LHMCourseSystem.restartCourse()`, `takePayment()`, `reallocatePractitioner()` |
| Figure 4b, Bridge pattern | `lhm.bridge` (3 documents x 3 formats) |
| Figures 5a and 5b, components | `lhm.interfaces` (contracts), `lhm.service` (components) |
| Business rules as OCL | `OCL.md`, checked by `lhm.ocl.Ocl` |

| Use case step or flow | Test in `RestartTreatmentCourseTest` unless stated |
|---|---|
| 1-3 Request and fee | `steps1To3_requestIsCreatedWithTheRightFee` |
| 5-6 Payment and restart | `steps5And6_paymentRestartsTheCourseAndRecordsTheChange` |
| 7 Re-allocation | `step7_...` (2 tests) |
| 8 Notification | `step8_clientAndEveryPractitionerAreNotified` |
| 1a Practitioner restarts | `flow1a_practitionerRestartsForTheClient` |
| 2a Running or completed | `OclConstraintsTest.flow2a_activeOrCompletedCourseCannotRestart` |
| 3a Insurance surcharge | `flow3a_...` (2 tests) |
| 4a Fee rejected | `flow4a_rejectedFeeClosesTheRequest` |
| 5a Payment fails | `flow5a_...` (2 tests) |

## Differences from the diagrams

- `RestartRequest` also has a `closed` flag, for flows 4a and 5a.
- `Practitioner` has `available`, and `TreatmentItem` has `prepaid` and `delivered`; step 7 and refunds need them.
- `LHMCourseSystem` has an extra method, `rejectRestart()`, for flow 4a.
- The status is changed by `activate()`, `suspend()` and `complete()` as well as `cancel()` and the restart.
- `produce()` in `IDocumentService` takes the course object instead of its id.
- A `CourseChange` can carry a new item, so that `editCourse()` really adds it.

## Limits

- Data is kept in memory and is lost when the program ends.
- Payments, notifications and the EDMS are simulated. The payment method `DECLINED` stands for a failed card.
- `PdfFormat` produces text labelled as a PDF, not a real PDF file.
- There is no login or graphical interface.
