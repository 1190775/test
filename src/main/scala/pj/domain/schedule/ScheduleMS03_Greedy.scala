package pj.domain.schedule

import pj.algorithms.{ScheduleAlgorithmBruteForce, ScheduleAlgorithmGreedy}

import scala.xml.Elem
import pj.domain.models.*
import pj.domain.schedule.Schedule
import pj.xml.{XMLReader, XMLWriter}

import scala.util.Try


object ScheduleMS03_Greedy extends Schedule:

  // TODO: Create the code to implement a functional domain model for schedule creation
  //       Use the xml.XML code to handle the xml elements
  //       Refer to https://github.com/scala/scala-xml/wiki/XML-Processing for xml creation  
  def create(xml: Elem): Result[Elem] =
    println("\tGreedy: Analysing Agenda")
    for
      agenda <- XMLReader.agenda(xml)
      sch <- ScheduleAlgorithmGreedy.generateSchedule(agenda)
      xml <- Try(XMLWriter.serialize(sch)).fold(ex => Left(DomainError.XMLError(ex.getMessage)), Right(_))
    yield xml