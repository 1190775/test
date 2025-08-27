package pj.assessment

import scala.xml.Elem
import pj.domain.models.Result
import pj.domain.schedule.{Schedule, ScheduleMS01, ScheduleMS03_Greedy}

object AssessmentMS01 extends Schedule:
  def create(xml: Elem): Result[Elem] = ScheduleMS01.create(xml)

object AssessmentMS03 extends Schedule:
  def create(xml: Elem): Result[Elem] = ScheduleMS03_Greedy.create(xml)