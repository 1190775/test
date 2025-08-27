package pj.algorithms

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import pj.algorithms.ScheduleAlgorithmBruteForce.{adjustAvailabilities, generateSchedule, recursiveCheckSchedule}
import pj.domain.models.*
import pj.domain.models.simpleTypes.*

import java.time.LocalDateTime

@SuppressWarnings(Array("org.wartremover.warts.OptionPartial"))
class ScheduleAlgorithmBruteForceTest extends AnyFlatSpec with Matchers {


  "generateSchedule" should "return empty schedule when no vivas are provided" in :
    val agenda = Agenda(List.empty[Viva], AgendaDuration.fromTest("01:00:00"))
    val result = ScheduleAlgorithmBruteForce.generateSchedule(agenda)
    result shouldBe Right(Schedule(List()))

  it should "return Schedule when vivas are provided with multiple availabilities" in :
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val availability2 = Availability(AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityDate.from(initialDate.plusHours(4)), AvailabilityPreference.fromTest(5))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability1, availability2))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability1, availability2))
    val role1 = Role(resource1, RoleType.President)
    val role2 = Role(resource2, RoleType.CoAdvisor)
    val viva1 = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role1, role2))
    val viva2 = Viva(VivaTitle.fromTest("Viva2"), Student.fromTest("Student2"), Seq(role1, role2))
    val agenda = Agenda(List(viva1, viva2), AgendaDuration.fromTest("01:00:00"))
    val result = ScheduleAlgorithmBruteForce.generateSchedule(agenda)
    // Assert
    result match
      case Right(schedule) =>
        schedule.vivas.length should be(2)
        schedule.vivas.headOption.get.start should be(initialDate.plusHours(2))
        schedule.vivas.headOption.get.end should be(initialDate.plusHours(3))
        schedule.vivas.headOption.get.preference should be(10)
        schedule.vivas.drop(1).headOption.get.start should be(initialDate.plusHours(3))
        schedule.vivas.drop(1).headOption.get.end should be(initialDate.plusHours(4))
        schedule.vivas.drop(1).headOption.get.preference should be(10)
      case Left(_) =>
        fail("Expected Right[Schedule], but got Left")


  it should "return Schedule when vivas are provided with multiple availabilities with multiple preferences" in :
    // The availability with the highest preference should be selected.
    // There's 5 possible time windows of 1 hour each where 4 vivas can be scheduled.
    // The schedule vivas should occupy all of the time windows except the one with the lowest preference (availability3).
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(2))
    val availability2 = Availability(AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityDate.from(initialDate.plusHours(3)), AvailabilityPreference.fromTest(5))
    val availability3 = Availability(AvailabilityDate.from(initialDate.plusHours(5)), AvailabilityDate.from(initialDate.plusHours(6)), AvailabilityPreference.fromTest(1))
    val availability4 = Availability(AvailabilityDate.from(initialDate.plusHours(6)), AvailabilityDate.from(initialDate.plusHours(7)), AvailabilityPreference.fromTest(3))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability1, availability2, availability3, availability4))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability1, availability2, availability3, availability4))
    val role1 = Role(resource1, RoleType.President)
    val role2 = Role(resource2, RoleType.CoAdvisor)
    val viva1 = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role1, role2))
    val viva2 = Viva(VivaTitle.fromTest("Viva2"), Student.fromTest("Student2"), Seq(role1, role2))
    val viva3 = Viva(VivaTitle.fromTest("Viva3"), Student.fromTest("Student3"), Seq(role1, role2))
    val viva4 = Viva(VivaTitle.fromTest("Viva4"), Student.fromTest("Student4"), Seq(role1, role2))
    val agenda = Agenda(List(viva1, viva2, viva3, viva4), AgendaDuration.fromTest("01:00:00"))
    val result = ScheduleAlgorithmBruteForce.generateSchedule(agenda)
    // Assert
    result match
      case Right(schedule) =>
        schedule.vivas.length should be(4)
        schedule.vivas.headOption.get.start should be(initialDate.plusHours(0))
        schedule.vivas.headOption.get.end should be(initialDate.plusHours(1))
        schedule.vivas.headOption.get.preference should be(4)
        schedule.vivas.drop(1).headOption.get.start should be(initialDate.plusHours(1))
        schedule.vivas.drop(1).headOption.get.end should be(initialDate.plusHours(2))
        schedule.vivas.drop(1).headOption.get.preference should be(4)
        schedule.vivas.drop(2).headOption.get.start should be(initialDate.plusHours(2))
        schedule.vivas.drop(2).headOption.get.end should be(initialDate.plusHours(3))
        schedule.vivas.drop(2).headOption.get.preference should be(10)
        schedule.vivas.drop(3).headOption.get.start should be(initialDate.plusHours(6))
        schedule.vivas.drop(3).headOption.get.end should be(initialDate.plusHours(7))
        schedule.vivas.drop(3).headOption.get.preference should be(6)
      case Left(_) =>
        fail("Expected Right[Schedule], but got Left")

  "processVivas" should "return list with errors when impossible schedule is provided" in :
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability))
    val role1 = Role(resource1, RoleType.President)
    val role2 = Role(resource2, RoleType.CoAdvisor)
    val viva1 = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role1, role2))
    val viva2 = Viva(VivaTitle.fromTest("Viva2"), Student.fromTest("Student2"), Seq(role1, role2))
    val agenda = Agenda(List(viva1, viva2), AgendaDuration.fromTest("01:00:00"))
    val duration = AgendaDuration.fromTest("01:00:00")
    val result = ScheduleAlgorithmBruteForce.processVivas(List(viva1, viva2), List.empty[Either[DomainError, VivaScheduled]], duration)
    result should be(empty)

  it should "return list with scheduled vivas when possible schedule is provided" in :
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val availability2 = Availability(AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(2))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability1, availability2))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability1, availability2))
    val role1 = Role(resource1, RoleType.President)
    val role2 = Role(resource2, RoleType.CoAdvisor)
    val viva1 = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role1, role2))
    val viva2 = Viva(VivaTitle.fromTest("Viva2"), Student.fromTest("Student2"), Seq(role1, role2))
    val duration = AgendaDuration.fromTest("01:00:00")
    val result = ScheduleAlgorithmBruteForce.processVivas(List(viva1, viva2), List.empty[Either[DomainError, VivaScheduled]], duration)
    result.headOption.get._2 should not be empty
    result.headOption.get._2.length should be(2)
    result.headOption.get._2.headOption.get.preference should be(2)
    result.headOption.get._2.headOption.get.start should be(initialDate)
    result.headOption.get._2.drop(1).headOption.get.preference should be(4)
    result.headOption.get._2.drop(1).headOption.get.start should be(initialDate.plusHours(1))

  "recursiveCheckSchedule" should "return list with schedule period when resources are available" in :
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability))
    val resources = List(resource1, resource2)
    val result = ScheduleAlgorithmBruteForce.recursiveCheckSchedule(resources, AgendaDuration.fromTest("01:00:00"), initialDate, initialDate.plusHours(2), 0)
    result should contain only Right(SchedulePeriod(initialDate, initialDate.plusHours(1), 2))

  it should "return empty list when resources are not available" in :
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability))
    val resources = List(resource1, resource2)
    val result = ScheduleAlgorithmBruteForce.recursiveCheckSchedule(resources, AgendaDuration.fromTest("02:00:00"), LocalDateTime.now(), LocalDateTime.now().plusHours(2), 0)
    result should be(empty)

  "adjustAvailabilities" should "adjust the availabilities of the resources correctly" in :
    // Arrange
    val initialDate = LocalDateTime.now()
    val initialAvailability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(initialAvailability))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(initialAvailability))
    val role1 = Role(resource1, RoleType.President)
    val role2 = Role(resource2, RoleType.CoAdvisor)
    val viva1 = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role1, role2))
    val viva2 = Viva(VivaTitle.fromTest("Viva2"), Student.fromTest("Student2"), Seq(role1, role2))
    val roleScheduled = Seq(RoleScheduled(ResourceName.fromTest("Resource1"), RoleType.President), RoleScheduled(ResourceName.fromTest("Resource2"), RoleType.CoAdvisor))
    val scheduledViva = VivaScheduled(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), initialDate, initialDate.plusHours(1), 1, roleScheduled)

    // Act
    val result = adjustAvailabilities(List(viva1, viva2), Seq(resource1, resource2), scheduledViva.start, scheduledViva.end)

    // Assert
    result.foreach { viva =>
      viva.roles.foreach { role =>
        role.resource.availability.foreach { availability =>
          availability.start.toLocalDateTime should be(initialDate.plusHours(1))
        }
      }
    }

  "recursiveCheckSchedule" should "return schedule period when resources are available" in:
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val resources = Seq(resource)
    val result = ScheduleAlgorithmBruteForce.recursiveCheckSchedule(resources, AgendaDuration.fromTest("01:00:00"), initialDate, initialDate.plusHours(2), 0)
    result should contain only Right(SchedulePeriod(initialDate, initialDate.plusHours(1), 1))

  it should "return empty list when resources are not available 2" in:
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val resources = Seq(resource)
    val result = ScheduleAlgorithmBruteForce.recursiveCheckSchedule(resources, AgendaDuration.fromTest("02:00:00"), initialDate, initialDate.plusHours(2), 0)
    result should be(empty)

  it should "return schedule period when multiple resources are available" in:
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability))
    val resources = Seq(resource1, resource2)
    val result = ScheduleAlgorithmBruteForce.recursiveCheckSchedule(resources, AgendaDuration.fromTest("01:00:00"), initialDate, initialDate.plusHours(2), 0)
    result should contain only Right(SchedulePeriod(initialDate, initialDate.plusHours(1), 2))

  it should "return empty list when one of multiple resources is not available" in:
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val availability2 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability1))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability2))
    val resources = Seq(resource1, resource2)
    val result = ScheduleAlgorithmBruteForce.recursiveCheckSchedule(resources, AgendaDuration.fromTest("02:00:00"), initialDate, initialDate.plusHours(2), 0)
    result should be(empty)
}