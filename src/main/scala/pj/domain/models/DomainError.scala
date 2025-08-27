package pj.domain.models

type Result[A] = Either[DomainError, A]

enum DomainError:
  case IOFileProblem(error: String)
  case XMLError(error: String)
  case InvalidPreference(error: String)
  case AvailabilityDateProblem(error: String)
  case SomethingWeirdHappenedError
  case VivaTitleEmpty
  case StudentEmpty
  case EmptyResourceId
  case EmptyResourceName
  case InvalidDateFormat(error: String)
  case MultiplePresidents(error: String)
  case MultipleAdvisors(error: String)
  case ResourceIdNotFound(error: String)
  case InvalidResourceTypeForRole(error: String)
  case InvalidDuration(error: String)
  case ImpossibleSchedule
