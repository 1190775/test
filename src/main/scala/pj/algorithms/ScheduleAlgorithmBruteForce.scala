package pj.algorithms

import pj.domain.models.*
import pj.domain.models.DomainError.*
import pj.domain.models.simpleTypes.{AgendaDuration, AvailabilityDate}

import java.time.{Duration, LocalDateTime}

object ScheduleAlgorithmBruteForce:

  def generateSchedule(agenda: Agenda): Result[Schedule] =
    val possibilitiesPrefSum = processVivas(agenda.vivas.toList, Nil, agenda.duration)
      .filter((errors, _) => errors.isEmpty)
      .foldLeft(List.empty[(Int, List[VivaScheduled])])((acc, list) => {
        val vivas = list._2
        val sum = vivas.foldLeft(0)(_ + _.preference)
        acc ++ List((sum, vivas))
      })

    possibilitiesPrefSum match
      case Nil => Left(ImpossibleSchedule)
      case list =>
        Right(Schedule(list.foldLeft((Int.MinValue, List.empty[VivaScheduled]))((acc, elem) => {
          if (elem._1 > acc._1) elem else acc
        })._2))

  def processVivas(vivas: List[Viva], acc: List[Either[DomainError, VivaScheduled]], duration: AgendaDuration): List[(List[DomainError], List[VivaScheduled])] =
    vivas match
      case Nil =>
        val (errors, scheduled) = acc.partitionMap(identity)
        List((errors, scheduled))
      case viva :: remaining =>
        val resources = viva.roles.map(_.resource)
        val schedulePeriodResultList = recursiveCheckSchedule(resources, duration, LocalDateTime.MIN, LocalDateTime.MAX, 0)


        schedulePeriodResultList.flatMap(s => {
          val processedViva = s.map(schedulePeriod =>
            VivaScheduled(viva.title, viva.student, schedulePeriod.start, schedulePeriod.end, schedulePeriod.preference, viva.roles.map(role => RoleScheduled(role.resource.name, role.roleType)))
          )
          processedViva match
            // This is to stop immediately in case of an impossible schedule domain error
            case Left(_) => processVivas(List.empty[Viva], processedViva :: acc, duration)
            case Right(proViva) =>
              val rem = adjustAvailabilities(remaining, resources, proViva.start, proViva.end)
              processVivas(rem, acc ++ List(processedViva), duration)
        })

  def adjustAvailabilities(remainingVivas: List[Viva], resourcesToChange: Seq[Resource], start: LocalDateTime, end: LocalDateTime): List[Viva] =
    remainingVivas.foldLeft(List.empty[Viva]) { (acc, viva) =>
      val vivaResources = viva.roles.map(_.resource)
      val resourcesIdToChange = resourcesToChange.map(_.id)
      val newResourceList = vivaResources.foldLeft(List.empty[Resource]) { (acc: List[Resource], r: Resource) =>
        // If r is a resource that was used in the previous viva schedule, its availability must be adjusted
        if (resourcesIdToChange.contains(r.id))
          val availabilities = r.availability
          val newAvs = Availability.adjustAvailabilities(start, end, availabilities)
          val newResource = Resource(r.id, r.name, r.resourceType, newAvs)
          newResource :: acc
        else
          r :: acc
      }
      // This is to get new role list with the modified resources
      val newRoleList = viva.roles.flatMap { role =>
        newResourceList.find(_.id == role.resource.id).map { resource =>
          Role(resource, role.roleType)
        }
      }
      // Finally we create a new viva with the right role list
      val newViva = Viva(viva.title, viva.student, newRoleList)
      acc ++ List(newViva)
    }

  def recursiveCheckSchedule(resources: Seq[Resource], duration: AgendaDuration,
                             possibleStart: LocalDateTime, possibleEnd: LocalDateTime, preference: Int): List[Result[SchedulePeriod]] =
    if (resources.isEmpty)
      List(Right(SchedulePeriod(possibleStart, possibleStart.plus(duration.toDuration), preference)))
    else
      resources match
        case head +: _ => head.availability.flatMap(availability => {
          // Is not impossible schedule
          if (!availability.start.toLocalDateTime.isAfter(possibleEnd) &&
            !availability.end.toLocalDateTime.isBefore(possibleStart)) {

            // Adjust the possible start and end to to the availability of the resource
            val maybeAPossibleStart = if (availability.start.toLocalDateTime.isAfter(possibleStart)) {
              availability.start.toLocalDateTime
            } else {
              possibleStart
            }
            val maybeAPossibleEnd = if (availability.end.toLocalDateTime.isBefore(possibleEnd)) {
              availability.end.toLocalDateTime
            } else {
              possibleEnd
            }

            val maybePossibleDuration = Duration.between(maybeAPossibleStart, maybeAPossibleEnd)

            //Checks if the duration of the viva fits in the new start and end times, and if so, checks schedule times with
            // the next resource
            if (maybePossibleDuration.compareTo(duration.toDuration) >= 0) {
              recursiveCheckSchedule(resources.drop(1), duration, maybeAPossibleStart, maybeAPossibleEnd, availability.preference.plus(preference))
            } else {
              List(Left(ImpossibleSchedule))
            }
          } else {
            List(Left(ImpossibleSchedule))
          }
        }).filter(_.isRight).toList


