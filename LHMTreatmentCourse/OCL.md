# OCL constraints: Restart Treatment Course

Each rule is checked in the code through `lhm.ocl.Ocl` and tested in `OclConstraintsTest`
(the postconditions that describe a successful result are tested in `RestartTreatmentCourseTest`).
If a rule is false, an `OclViolationException` names the rule, its kind and its context.

In these statements, `authorised(p)` is short for
`self.client = p or self.practitioners->includes(p)`, and `running` is short for
`self.status = CourseStatus::ACTIVE or self.status = CourseStatus::RESTARTED`.

## Invariants

```ocl
context TreatmentCourse
  inv HasClient:            self.client->size() = 1
  inv HasPractitioner:      self.practitioners->size() >= 1
  inv HasItems:             self.items->size() >= 1
  inv EndAfterStart:        self.plannedEndDate > self.startDate

context TreatmentItem
  inv CostNotNegative:      self.cost >= 0

context RestartFeePolicy
  inv RatesNotNegative:     self.baseFee >= 0 and self.monthlyRate >= 0

context InsurancePolicy
  inv SurchargeNotNegative: self.surchargeRates->forAll(r | r >= 0)

context RestartRequest
  inv FeeNotNegative:       self.fee >= 0
```

## Restarting a course

```ocl
context LongTermCourse::restart(requestedBy : Person) : RestartRequest
  pre  CanRestart:       self.status = CourseStatus::CANCELLED or self.status = CourseStatus::SUSPENDED
  pre  AuthorisedPerson: authorised(requestedBy)
  pre  NoOpenRequest:    not self.restartRequests->exists(r | r.isOpen())
  post RequestCreated:   self.restartRequests->size() = self.restartRequests@pre->size() + 1

context LHMCourseSystem::applyInsuranceSurcharge(courseId : String, fee : Real) : Real
  post NeverReducesFee:  result >= fee

context LHMCourseSystem::takePayment(requestId : String, amount : Real, method : String) : Payment
  pre  RequestOpen:          request.isOpen()
  pre  ExactFee:             amount = request.fee
  post PaidMeansRestarted:   result.paid implies course.status = CourseStatus::RESTARTED
  post FailedMeansUnchanged: not result.paid implies course.status = course.status@pre

context LongTermCourse::completeRestart(request : RestartRequest)
  pre  FeePaid:    self.restartRequests->includes(request) and request.payment.paid
  pre  CanRestart: self.status = CourseStatus::CANCELLED or self.status = CourseStatus::SUSPENDED
  post Restarted:  self.status = CourseStatus::RESTARTED
                   and self.restartCount = self.restartCount@pre + 1
                   and self.history->size() = self.history@pre->size() + 1

context LHMCourseSystem::rejectRestart(requestId : String)
  pre  RequestOpen: request.isOpen()

context LHMCourseSystem::reallocatePractitioner(courseId : String, practitionerId : String)
  pre  IsAvailable:  newPractitioner.available
  pre  NotAllocated: course.practitioners->excludes(newPractitioner)
```

## Editing, cancelling and refunding

```ocl
context TreatmentCourse::edit(change : CourseChange)
  pre  NotEnded:         self.status <> CourseStatus::CANCELLED and self.status <> CourseStatus::COMPLETED
  pre  AuthorisedPerson: authorised(change.madeBy)

context LongTermCourse::changeDuration(newEndDate : Date, reason : String, requestedBy : Person)
  pre  NotEnded:         self.status <> CourseStatus::CANCELLED and self.status <> CourseStatus::COMPLETED
  pre  AuthorisedPerson: authorised(requestedBy)
  pre  EndAfterStart:    newEndDate > self.startDate

context TreatmentCourse::cancel(requestedBy : Person, reason : String) : Cancellation
  pre  NotEnded:         self.status <> CourseStatus::CANCELLED and self.status <> CourseStatus::COMPLETED
  pre  AuthorisedPerson: authorised(requestedBy)
  pre  ReasonGiven:      reason.trim().size() > 0
  post CancelRecorded:   self.status = CourseStatus::CANCELLED
                         and self.history->size() = self.history@pre->size() + 1

context LHMCourseSystem::refundUnusedPayment(courseId : String) : Refund
  pre  IsCancelled: course.cancellation->notEmpty()
  pre  NotRefunded: course.cancellation.refund->isEmpty()
  pre  RefundIsDue: course.cancellation.refundDue() > 0

context TreatmentCourse::activate()
  pre  IsPlanned: self.status = CourseStatus::PLANNED

context TreatmentCourse::complete()
  pre  IsRunning: running

context LongTermCourse::suspend(suspendedDate : Date)
  pre  IsRunning: running
```
