package pj.domain.models.simpleTypes

import pj.domain.models.DomainError.{EmptyResourceId, EmptyResourceName, InvalidDateFormat, InvalidDuration, InvalidPreference}
import pj.domain.models.Result

import java.time.{Duration, LocalDateTime}
import scala.util.{Failure, Success, Try}

opaque type ResourceId = String

object ResourceId:
  def from(id: String): Result[ResourceId] =
    if (id.isBlank) Left(EmptyResourceId) else Right(id)

  def fromTest(id: String): ResourceId =
    id


opaque type ResourceName = String

object ResourceName:
  def from(name: String): Result[ResourceName] =
    if (name.isBlank) Left(EmptyResourceName) else Right(name)

  def fromTest(name: String): ResourceName =
    name

opaque type AvailabilityPreference = Int

object AvailabilityPreference:
  extension (dc: AvailabilityPreference)
    def toInt: Int = dc
    def plus(value: Int): Int = dc + value

  def from(pre: String): Result[AvailabilityPreference] =
    Try(pre.toInt) match
      case Success(parsedInt) => if (parsedInt < 1 || parsedInt > 5) Left(InvalidPreference(pre)) else Right(parsedInt)
      case Failure(_) => Left(InvalidPreference(s"Failed to parse preference to integer: $pre"))

  def fromTest(pre: Int): AvailabilityPreference =
    pre

opaque type AvailabilityDate = LocalDateTime

object AvailabilityDate:
  extension (dc: AvailabilityDate)
    def toLocalDateTime: LocalDateTime = dc

  def from(date: String): Result[AvailabilityDate] =
    Try(LocalDateTime.parse(date)) match
      case Success(parsedDate) => Right(parsedDate)
      case Failure(_) => Left(InvalidDateFormat(s"Failed to parse date: $date"))

  def from(date: LocalDateTime): AvailabilityDate =
    date

  def isBefore(startDate: AvailabilityDate, endDate: AvailabilityDate): Boolean =
    startDate.isBefore(endDate)

enum ResourceType(val xmlNode: String):
  case External extends ResourceType("external")
  case Teacher extends ResourceType("teacher")


opaque type AgendaDuration = Duration

object AgendaDuration:
  extension (dc: AgendaDuration)
    def toDuration: Duration = dc

  def from(durationString: String): Result[AgendaDuration] =
    val DurationRegex = """(\d{2}):(\d{2}):(\d{2})""".r
    durationString match
      case DurationRegex(hours, minutes, seconds) =>
        Right(Duration.ofHours(hours.toLong).plusMinutes(minutes.toLong).plusSeconds(seconds.toLong))
      case _ => Left(InvalidDuration("Invalid duration format: "+ durationString))

  def fromTest(durationString: String): AgendaDuration =
    val DurationRegex = """(\d{2}):(\d{2}):(\d{2})""".r
    durationString match
      case DurationRegex(hours, minutes, seconds) =>
        Duration.ofHours(hours.toLong).plusMinutes(minutes.toLong).plusSeconds(seconds.toLong)

  def from(duration: Duration): AgendaDuration =
    duration