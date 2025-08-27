package pj.domain.models

import pj.domain.models.simpleTypes.{Student, VivaTitle}

import java.time.LocalDateTime

final case class VivaScheduled(
                                title: VivaTitle, student: Student,
                                start: LocalDateTime, end: LocalDateTime,
                                preference: Int, roles: Seq[RoleScheduled]
                              )
