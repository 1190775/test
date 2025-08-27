package pj.assessment

import pj.domain.schedule.ScheduleMS01

class AssessmentTestMS03_Functional_FCFS extends AssessmentBehaviours:
  val PATH = "files/assessment/ms03/functionalTests/fcfs" // Assessment file path
  performTests(ScheduleMS01.create, "Milestone 3")