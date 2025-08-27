package pj

sealed trait ScheduleError

final case class XMLError(message: String) extends ScheduleError

final case class InvalidRolesError(message: String) extends ScheduleError

final case class InvalidPreference(value: Int) extends ScheduleError
