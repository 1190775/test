package pj.domain.models

import pj.domain.models.simpleTypes.{AvailabilityDate, AvailabilityPreference}

import java.time.LocalDateTime

final case class Availability(start: AvailabilityDate, end: AvailabilityDate, preference: AvailabilityPreference)

object Availability:
  def adjustAvailabilities(start: java.time.LocalDateTime, end: java.time.LocalDateTime, availabilities: Seq[Availability]): Seq[Availability] =
    removeEmptyPeriods(availabilities.flatMap { availability =>
      if (availability.start.toLocalDateTime.compareTo(start) <= 0 && availability.end.toLocalDateTime.compareTo(end) >= 0)
        List(
          Availability(availability.start, AvailabilityDate.from(start), availability.preference),
          Availability(AvailabilityDate.from(end), availability.end, availability.preference)
        )
      else if (availability.start.toLocalDateTime.compareTo(start) <= 0 && availability.end.toLocalDateTime.compareTo(start) >= 0 && availability.end.toLocalDateTime.compareTo(end) <= 0)
        List(
          Availability(availability.start, AvailabilityDate.from(start), availability.preference)
        )
      else if (availability.start.toLocalDateTime.compareTo(start) == 0 && availability.end.toLocalDateTime.compareTo(end) == 0)
        List()
      else if (availability.start.toLocalDateTime.compareTo(start) >= 0 && availability.start.toLocalDateTime.compareTo(end) <= 0 && availability.end.toLocalDateTime.compareTo(end) >= 0)
        List(
          Availability(AvailabilityDate.from(end), availability.end, availability.preference)
        )
      else
        List(availability)
    }).sortBy(_.start.toLocalDateTime)

  def removeEmptyPeriods(avs: Seq[Availability]): List[Availability] =
    avs.foldLeft(List.empty[Availability]) { (acc, av) =>
      if ( av.start.toLocalDateTime.compareTo(av.end.toLocalDateTime) != 0 )
        av :: acc
      else
        acc
    }


    