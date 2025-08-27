package pj.assessment

import pj.domain.schedule.ScheduleMS03_BrutForce

class AssessmentTestMS03_Functional_BruteForce extends AssessmentBehaviours:
  val PATH = "files/assessment/ms03/functionalTests/bruteForce"   // Assessment file path
  performTests(ScheduleMS03_BrutForce.create, "Milestone 3")