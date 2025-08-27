package pj.propertyBased

import org.scalacheck.Prop.forAll
import org.scalacheck.{Gen, Properties}
import pj.algorithms.ScheduleAlgorithm1
import pj.domain.models.simpleTypes.{AgendaDuration, AvailabilityDate, AvailabilityPreference, ResourceId, ResourceName, Student, VivaTitle}
import pj.domain.models.simpleTypes.ResourceType.{External, Teacher}
import pj.domain.models.simpleTypes.RoleType.{Advisor, President, Supervisor}
import pj.domain.models.{Agenda, Availability, Resource, Role, Viva, VivaScheduled}
import pj.xml.XML.fromAttribute
import pj.xml.XMLWriter

import java.time.{Duration, LocalDateTime}
import scala.util.Try

object PropertiesTests

  extends Properties("MS2-PBT"):

  val validAgenda: Gen[Agenda] = Generators.genValidAgenda
  property(
    "all viva must be scheduled in the time intervals in which its resources are available"
  ) = forAll(validAgenda) { agenda => {
    val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

    vivasSchedule.fold(* => false, schedule => {
      schedule.vivas.forall(o => {
        // this is to get the list of availabilities all the resources involved in the current viva as Seq[Seq[Availability]].
        // Main list is for each resource and the inside list is for each availability of a specific resource
        val avList = agenda.vivas.find(_.student == o.student)
          .map(viva => viva.roles.map(role => role.resource.availability))
          .getOrElse(Seq.empty)

        if (avList.isEmpty) false
        else
          // This is to get that at least one availability of the resource should be compatible with the time period chosen by the schedule algorithm
          avList.forall(resourceAvList => {
            resourceAvList.exists(av => av.start.toLocalDateTime.compareTo(o.start) <= 0 &&
              av.end.toLocalDateTime.compareTo(o.end) >= 0)
          })
      })
    })

  }

  }

  property(
    "all viva must be scheduled in the time intervals in which its resources are available - adjusting availabilities"
  ) = forAll(validAgenda) { agenda => {
    val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

    vivasSchedule.fold(* => false, vs => {

      def recursiveValidation(vivas: List[Viva], vivasRemaining: List[VivaScheduled], failed: Boolean): Boolean = vivas match
        case Nil =>
          if (failed) false else true
        case viva :: remaining =>

          vs.vivas.find(_.student == viva.student) match
            case None => recursiveValidation(List.empty, List.empty, true)
            case Some(o) =>

              val roleList = viva.roles.map(role => (role.resource.availability, role.resource))

              val resources: Seq[Resource] = roleList.map { case (_, resource) => resource }
              val avList: Seq[Seq[Availability]] = roleList.map { case (list, _) => list }

              // This is to get that at least one availability of the resource should be compatible with the time period chosen by the schedule algorithm
              val success = avList.forall(resourceAvList => {
                resourceAvList.exists(av => av.start.toLocalDateTime.compareTo(o.start) <= 0 &&
                  av.end.toLocalDateTime.compareTo(o.end) >= 0)
              })
              if (!success) {
                recursiveValidation(List.empty, List.empty, true)
              }
              val filteredList = vivasRemaining.filterNot(_.student == viva.student)
              // we adjust the availabilities to make sure that all the resource have another availability besides the one used
              val rem = ScheduleAlgorithm1.adjustAvailabilities(remaining, resources, o.start, o.end)
              recursiveValidation(rem, filteredList, false)

      recursiveValidation(agenda.vivas.toList, vs.vivas.toList, false)

    })


  }

  }

  property(
    "One resource cannot be overlapped in two scheduled viva"
  ) = forAll(validAgenda) { agenda => {
    val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

    vivasSchedule.fold(_ => false, vs => {

      // here we get all the resources of the schedule viva result distinct
      val resources = vs.vivas.flatMap(viva => viva.roles.map(role => role.name)).distinct

      resources.forall(resource => {
        // here we retrieve all the vivas that current resource is involved in
        val vivasForThatResource = vs.vivas.filter(v => v.roles.exists(role => role.name == resource))
        if (vivasForThatResource.sizeIs == 1) {
          true
        } else {
          // here we get all the possible combinations of vivas 2 by 2 to check if viva start and end dates dot not overlap
          val combinations = vivasForThatResource.combinations(2).map(_.toList).toList
          combinations.forall(comb => {

            comb match
              case first :: second :: _ =>
                val period1Start = first.start
                val period1End = first.end

                val period2Start = second.start
                val period2End = second.end

                //here we check if the dates intersept. if it intercepts the test fails
                val intersect =
                  period1Start.isBefore(period2End) &&
                    period2Start.isBefore(period1End)

                !intersect
              case _ => false

          })
        }
      })


    })
  }

  }

  property(
    "The total preference of the scheduled vivas must always equal the sum of the preferences of the individual vivas"
  ) = forAll(validAgenda) { agenda => {
    val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

    vivasSchedule.fold(_ => false, vs => {

      Try(XMLWriter.serialize(vs)).fold(_ => false, vivasScheduleXml => {
        val totalPreference = fromAttribute(vivasScheduleXml, "totalPreference")

        val sumOfPreferences = vs.vivas.map(_.preference).sum

        totalPreference.fold(_ => false, n => n == sumOfPreferences.toString)
      })

    })
  }

  }

  property(
    "The total number of scheduled vivas must be equal to the total number of vivas in the agenda"
  ) = forAll(validAgenda) { agenda => {
    val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

    vivasSchedule.fold(_ => false, vs => {
      vs.vivas.sizeIs == agenda.vivas.size
    })
  }
  }

  property(
    "The resources of the agenda must have the same roles in the scheduled agenda"
  ) = forAll(validAgenda) { agenda => {
    val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)
    vivasSchedule.fold(_ => false, vs => {
      val resources = vs.vivas.flatMap(viva => viva.roles.map(role => (role.name, role.roleType))).distinct
      resources.forall(resource => {
        agenda.vivas.flatMap(viva => viva.roles.map(role => (role.resource.name, role.roleType))).distinct
          .contains(resource)
      })
    })
  }
  }

  property(
    "The schedule vivas must have the end time after the start time"
  ) = forAll(validAgenda) { agenda => {
    val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)
    vivasSchedule.fold(_ => false, vs => {
      vs.vivas.forall(vivaSchedule => {
        vivaSchedule.end.isAfter(vivaSchedule.start)
      }
      )
    })
  }
  }

  property(
    "Check if all availabilities of each resource do not overlap"
  ) = forAll(validAgenda) { agenda => {
    agenda.vivas.forall(viva => {

      viva.roles.forall(role => {
        val combinations = role.resource.availability.combinations(2).map(_.toList).toList

        combinations.forall(comb => {

          comb match
            case first :: second :: _ =>

              val period1Start = first.start.toLocalDateTime
              val period1End = first.end.toLocalDateTime

              val period2Start = second.start.toLocalDateTime
              val period2End = second.end.toLocalDateTime

              val intersect =
                period1Start.isBefore(period2End) &&
                  period2Start.isBefore(period1End)

              !intersect
            case _ => {
              false
            }

        })
      })


    })
  }
  }

  // Optional Code

  /*property(
    "All vivas are scheduled within the availability of their respective resources"
  ) = forAll(validAgenda) { agenda => {
    val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

    vivasSchedule.fold(_ => false, vs => {
      vs.vivas.forall(scheduledViva => {
        agenda.vivas.find(_.student == scheduledViva.student).exists(agendaViva => {
          agendaViva.roles.forall(role => {
            role.resource.availability.exists(av => {
              av.start.toLocalDateTime.compareTo(scheduledViva.start) <= 0 &&
                av.end.toLocalDateTime.compareTo(scheduledViva.end) >= 0
            })
          })
        })
      })
    })
  }
  }*/

//  property(
//    "the order of the vivas shouldn't matter in the existence of a schedule solution"
//  ) =
//
//    val a1 = Availability(AvailabilityDate.from(LocalDateTime.parse("2024-05-17T20:00:43.911679800")), AvailabilityDate.from(LocalDateTime.parse("2024-05-17T21:01:43.911679800")), AvailabilityPreference.fromTest(3))
//    val a5 = Availability(AvailabilityDate.from(LocalDateTime.parse("2024-05-17T22:02:43.911679800")), AvailabilityDate.from(LocalDateTime.parse("2024-05-17T23:03:43.911679800")), AvailabilityPreference.fromTest(3))
//
//    val r1 = Resource(ResourceId.fromTest("id1"), ResourceName.fromTest("name1"), Teacher, Seq(a1, a5))
//    val rl1 = Role(r1, President)
//
//    val r2 = Resource(ResourceId.fromTest("id2"), ResourceName.fromTest("name2"), Teacher, Seq(a1, a5))
//    val rl2 = Role(r2, Advisor)
//
//    val r3 = Resource(ResourceId.fromTest("id3"), ResourceName.fromTest("name3"), External, Seq(a1))
//    val rl3 = Role(r3, Supervisor)
//
//    val v1 = Viva(VivaTitle.fromTest("t1"), Student.fromTest("s1"), Seq(rl1, rl2, rl3))
//    val v2 = Viva(VivaTitle.fromTest("t2"), Student.fromTest("s2"), Seq(rl1, rl2))
//
//    val agenda = Agenda(Seq(v1, v2), AgendaDuration.from(Duration.ofMinutes(30)))
//
//    val permutations = agenda.vivas.permutations.toList
//
//    val results = permutations.map(perm => {
//      val newAgenda = Agenda(perm, agenda.duration)
//      val vivasSchedule = ScheduleAlgorithm1.generateSchedule(newAgenda)
//      vivasSchedule.fold(* => false, schedule => true)
//
//    })
//    !results.contains(false)