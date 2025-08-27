package pj.assessment

import pj.domain.schedule.ScheduleMS03_BrutForce

class AssessmentTestMS03 extends AssessmentBehaviours:
  val PATH = "files/assessment/ms03" // Assessment file path
  performTests(ScheduleMS03_BrutForce.create, "Milestone 3")