package pj.algorithms

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import pj.domain.models.*
import pj.domain.models.simpleTypes.*
import pj.domain.models.DomainError.ImpossibleSchedule

import java.time.LocalDateTime

@SuppressWarnings(Array("org.wartremover.warts.OptionPartial"))
class ScheduleAlgorithmGreedyTest extends AnyFlatSpec with Matchers:

  "generateSchedule" should "return Schedule when vivas are provided with valid availabilities" in :
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val role = Role(resource, RoleType.President)
    val viva = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role))
    val agenda = Agenda(List(viva), AgendaDuration.fromTest("01:00:00"))
    val result = ScheduleAlgorithmGreedy.generateSchedule(agenda)
    result shouldBe a[Right[?, ?]]

  it should "return DomainError when vivas are provided with invalid availabilities" in :
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val role = Role(resource, RoleType.President)
    val viva = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role))
    val agenda = Agenda(List(viva), AgendaDuration.fromTest("02:00:00"))
    val result = ScheduleAlgorithmGreedy.generateSchedule(agenda)
    result shouldBe a[Left[?, ?]]

  it should "return Schedule when multiple vivas are provided with valid availabilities" in :
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val role = Role(resource, RoleType.President)
    val viva1 = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role))
    val viva2 = Viva(VivaTitle.fromTest("Viva2"), Student.fromTest("Student2"), Seq(role))
    val agenda = Agenda(List(viva1, viva2), AgendaDuration.fromTest("01:00:00"))
    val result = ScheduleAlgorithmGreedy.generateSchedule(agenda)
    result shouldBe a[Right[?, ?]]

  it should "return DomainError when multiple vivas are provided with overlapping availabilities" in :
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val role = Role(resource, RoleType.President)
    val viva1 = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role))
    val viva2 = Viva(VivaTitle.fromTest("Viva2"), Student.fromTest("Student2"), Seq(role))
    val agenda = Agenda(List(viva1, viva2), AgendaDuration.fromTest("02:00:00"))
    val result = ScheduleAlgorithmGreedy.generateSchedule(agenda)
    result shouldBe a[Left[?, ?]]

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
    val result = ScheduleAlgorithmGreedy.generateSchedule(agenda)
    // Assert
    result match
      case Right(schedule) =>
        schedule.vivas.length should be(4)
        schedule.vivas.headOption.get.start should be(initialDate.plusHours(2))
        schedule.vivas.headOption.get.end should be(initialDate.plusHours(3))
        schedule.vivas.headOption.get.preference should be(10)
        schedule.vivas.drop(1).headOption.get.start should be(initialDate.plusHours(6))
        schedule.vivas.drop(1).headOption.get.end should be(initialDate.plusHours(7))
        schedule.vivas.drop(1).headOption.get.preference should be(6)
        schedule.vivas.drop(2).headOption.get.start should be(initialDate.plusHours(0))
        schedule.vivas.drop(2).headOption.get.end should be(initialDate.plusHours(1))
        schedule.vivas.drop(2).headOption.get.preference should be(4)
        schedule.vivas.drop(3).headOption.get.start should be(initialDate.plusHours(1))
        schedule.vivas.drop(3).headOption.get.end should be(initialDate.plusHours(2))
        schedule.vivas.drop(3).headOption.get.preference should be(4)
      case Left(_) =>
        fail("Expected Right[Schedule], but got Left")

  "processVivas" should "return empty error list and scheduled vivas when possible schedule is provided" in:
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val role = Role(resource, RoleType.President)
    val viva = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role))
    val duration = AgendaDuration.fromTest("01:00:00")
    val result = ScheduleAlgorithmGreedy.processVivas(List(viva), List.empty[Either[DomainError, VivaScheduled]], duration)
    result._1 shouldBe empty
    result._2 should not be empty

  it should "return error list and empty scheduled vivas when impossible schedule is provided" in:
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val role = Role(resource, RoleType.President)
    val viva = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role))
    val duration = AgendaDuration.fromTest("02:00:00")
    val result = ScheduleAlgorithmGreedy.processVivas(List(viva), List.empty[Either[DomainError, VivaScheduled]], duration)
    result._1 should not be empty
    result._2 shouldBe empty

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
    val result = ScheduleAlgorithmGreedy.adjustAvailabilities(List(viva1, viva2), Seq(resource1, resource2), scheduledViva.start, scheduledViva.end)

    // Assert
    result.foreach { viva =>
      viva.roles.foreach { role =>
        role.resource.availability.foreach { availability =>
          availability.start.toLocalDateTime should be(initialDate.plusHours(1))
        }
      }
    }

  "recursiveCheckSchedule" should "return SchedulePeriod when resources are available" in:
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val resources = Seq(resource)
    val result = ScheduleAlgorithmGreedy.recursiveCheckSchedule(resources, AgendaDuration.fromTest("01:00:00"), initialDate, initialDate.plusHours(2), 0)
    result shouldBe Right(SchedulePeriod(initialDate, initialDate.plusHours(1), 1))

  it should "return ImpossibleSchedule when resources are not available" in:
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val resources = Seq(resource)
    val result = ScheduleAlgorithmGreedy.recursiveCheckSchedule(resources, AgendaDuration.fromTest("02:00:00"), initialDate, initialDate.plusHours(2), 0)
    result shouldBe Left(ImpossibleSchedule)

  it should "return SchedulePeriod with highest preference when multiple resources are available" in:
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val availability2 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(2))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability1))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability2))
    val resources = Seq(resource1, resource2)
    val result = ScheduleAlgorithmGreedy.recursiveCheckSchedule(resources, AgendaDuration.fromTest("01:00:00"), initialDate, initialDate.plusHours(2), 0)
    result shouldBe Right(SchedulePeriod(initialDate, initialDate.plusHours(1), 3))

  it should "return ImpossibleSchedule when one of multiple resources is not available" in:
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val availability2 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityPreference.fromTest(1))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability1))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability2))
    val resources = Seq(resource1, resource2)
    val result = ScheduleAlgorithmGreedy.recursiveCheckSchedule(resources, AgendaDuration.fromTest("02:00:00"), initialDate, initialDate.plusHours(2), 0)
    result shouldBe Left(ImpossibleSchedule)
