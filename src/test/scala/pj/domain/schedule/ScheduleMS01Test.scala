package pj.domain.schedule

import scala.language.adhocExtensions
import org.scalatest.funsuite.AnyFunSuite
import pj.assessment.{AssessmentBehaviours, AssessmentMS01}

// TODO: Create the code to test a functional domain model for schedule creation.
//       create files in the files/test/ms01 folder
class ScheduleMS01Test extends AssessmentBehaviours:
  val PATH = "files/test/ms01"   // Assessment file path
  performTests(AssessmentMS01.create, "Milestone 1 - Custom Files")


