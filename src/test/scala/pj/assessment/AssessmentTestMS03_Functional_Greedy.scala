package pj.assessment

import pj.domain.schedule.ScheduleMS03_Greedy

class AssessmentTestMS03_Functional_Greedy extends AssessmentBehaviours:
  val PATH = "files/assessment/ms03/functionalTests/greedy"   // Assessment file path
  performTests(ScheduleMS03_Greedy.create, "Milestone 3")