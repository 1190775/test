package pj.domain.models.simpleTypes

import pj.domain.models.Result
import pj.domain.models.DomainError.{StudentEmpty, VivaTitleEmpty}

opaque type VivaTitle = String

object VivaTitle:
  def from (t: String): Result[VivaTitle] =
    if(t.isBlank) Left(VivaTitleEmpty) else Right(t)

  def fromTest(t: String): VivaTitle =
    t

opaque type Student = String

object Student:
  def from (s: String): Result[Student] =
    if(s.isBlank) Left(StudentEmpty) else Right(s)
  def fromTest (s: String): Student =
    s

enum RoleType:
  case President,Advisor, CoAdvisor, Supervisor