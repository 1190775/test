package pj.domain.schedule

import pj.algorithms.ScheduleAlgorithmBruteForce
import pj.domain.models.*
import pj.domain.schedule.Schedule
import pj.xml.{XMLReader, XMLWriter}

import scala.util.Try
import scala.xml.Elem


object ScheduleMS03_BrutForce extends Schedule:

  // TODO: Create the code to implement a functional domain model for schedule creation
  //       Use the xml.XML code to handle the xml elements
  //       Refer to https://github.com/scala/scala-xml/wiki/XML-Processing for xml creation  
  def create(xml: Elem): Result[Elem] =
    println("\tBrute Force: Analysing Agenda")
    for
      agenda <- XMLReader.agenda(xml)
      sch <- ScheduleAlgorithmBruteForce.generateSchedule(agenda)
      xml <- Try(XMLWriter.serialize(sch)).fold(ex => Left(DomainError.XMLError(ex.getMessage)), Right(_))
    yield xml