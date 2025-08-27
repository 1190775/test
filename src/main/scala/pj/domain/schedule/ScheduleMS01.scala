package pj.domain.schedule

import pj.algorithms.{ScheduleAlgorithmBruteForce, ScheduleAlgorithm1, ScheduleAlgorithmGreedy}
import pj.domain.models.*
import pj.xml.{XMLReader, XMLWriter}
import pj.xml.XMLWriter.serialize

import scala.util.Try
import scala.xml.Elem

object ScheduleMS01 extends pj.domain.schedule.Schedule:

  // TODO: Create the code to implement a functional domain model for schedule creation
  //       Use the xml.XML code to handle the xml elements
  //       Refer to https://github.com/scala/scala-xml/wiki/XML-Processing for xml creation
  def create(xml: Elem): Result[Elem] =
    println("\tFCFS: Analysing Agenda")
    for
      agenda <- XMLReader.agenda(xml)
      sch <- ScheduleAlgorithm1.generateSchedule(agenda)
      xml <- Try(XMLWriter.serialize(sch)).fold(ex => Left(DomainError.XMLError(ex.getMessage)), Right(_))
    yield xml