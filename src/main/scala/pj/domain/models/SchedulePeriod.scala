package pj.domain.models

import java.time.LocalDateTime

final case class SchedulePeriod(start: LocalDateTime, end: LocalDateTime, preference: Int)
