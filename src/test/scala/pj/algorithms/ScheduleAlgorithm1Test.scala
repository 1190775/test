package pj.algorithms

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import pj.algorithms.ScheduleAlgorithm1.{adjustAvailabilities, generateSchedule, recursiveCheckSchedule}
import pj.domain.models.*
import pj.domain.models.DomainError.*
import pj.domain.models.simpleTypes.*

import java.time.LocalDateTime


@SuppressWarnings(Array("org.wartremover.warts.OptionPartial"))
class ScheduleAlgorithm1Test extends AnyFlatSpec with Matchers {

  "generateSchedule" should "return the correct Schedule" in:
    // Arrange
    val initialDate = LocalDateTime.now()
    val availability = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(1))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability))
    val role1 = Role(resource1, RoleType.President)
    val role2 = Role(resource2, RoleType.CoAdvisor)
    val viva1 = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role1, role2))
    val viva2 = Viva(VivaTitle.fromTest("Viva2"), Student.fromTest("Student2"), Seq(role1, role2))
    val agenda = Agenda(Seq(viva1, viva2), AgendaDuration.fromTest("01:00:00"))

    // Act
    val result = generateSchedule(agenda)

    // Assert
    result match
      case Right(schedule) =>
        schedule.vivas.length should be(2)
        schedule.vivas.headOption.get.start should be(initialDate)
        schedule.vivas.headOption.get.end should be(initialDate.plusHours(1))
        schedule.vivas.headOption.get.preference should be(2)
        schedule.vivas.drop(1).headOption.get.start should be(initialDate.plusHours(1))
        schedule.vivas.drop(1).headOption.get.end should be(initialDate.plusHours(2))
        schedule.vivas.drop(1).headOption.get.preference should be(2)
        schedule.vivas.foreach { vivaScheduled =>

        }
      case Left(_) =>
        fail("Expected Right[Schedule], but got Left")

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

  "recursiveCheckSchedule" should "return the correct SchedulePeriod with two resources with valid availabilities" in :
    // Arrange
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate.minusHours(1)), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(2))
    val availability2 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(3))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability1))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability2))
    val resources = List(resource1, resource2)
    val duration = AgendaDuration.fromTest("01:00:00")

    // Act
    val result = recursiveCheckSchedule(resources, duration, LocalDateTime.MIN, LocalDateTime.MAX, 0)

    // Assert
    result match
      case Right(schedulePeriod) =>
        schedulePeriod.start should be(initialDate)
        schedulePeriod.end should be(initialDate.plusHours(1))
        schedulePeriod.preference should be(5)
      case Left(_) =>
        fail("Expected Right[SchedulePeriod], but got Left")

  it should "return the correct SchedulePeriod with 5 resources with valid and multiple availabilities" in :
    // Arrange
    // Arrange
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate.minusHours(1)), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(2))
    val availability2 = Availability(AvailabilityDate.from(initialDate.plusHours(3)), AvailabilityDate.from(initialDate.plusHours(5)), AvailabilityPreference.fromTest(3))
    val availability3 = Availability(AvailabilityDate.from(initialDate.plusHours(3).plusMinutes(30)), AvailabilityDate.from(initialDate.plusHours(8)), AvailabilityPreference.fromTest(1))
    val availability4 = Availability(AvailabilityDate.from(initialDate.plusHours(3)), AvailabilityDate.from(initialDate.plusHours(11)), AvailabilityPreference.fromTest(2))
    val availability5 = Availability(AvailabilityDate.from(initialDate.plusHours(12)), AvailabilityDate.from(initialDate.plusHours(14)), AvailabilityPreference.fromTest(3))

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability1, availability2))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability3))
    val resource3 = Resource(ResourceId.fromTest("3"), ResourceName.fromTest("Resource3"), ResourceType.Teacher, Seq(availability4))
    val resource4 = Resource(ResourceId.fromTest("4"), ResourceName.fromTest("Resource4"), ResourceType.External, Seq(availability3, availability5))
    val resource5 = Resource(ResourceId.fromTest("5"), ResourceName.fromTest("Resource5"), ResourceType.Teacher, Seq(availability1, availability3))

    val resources = List(resource1, resource2, resource3, resource4, resource5)
    val duration = AgendaDuration.fromTest("01:30:00")

    // Act
    val result = recursiveCheckSchedule(resources, duration, LocalDateTime.MIN, LocalDateTime.MAX, 0)

    // Assert
    result match
      case Right(schedulePeriod) =>
        schedulePeriod.start should be(initialDate.plusHours(3).plusMinutes(30))
        schedulePeriod.end should be(initialDate.plusHours(5))
        schedulePeriod.preference should be(8)
      case Left(_) =>
        fail("Expected Right[SchedulePeriod], but got Left")

  it should "return ImpossibleSchedule" in :
    // Arrange
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate.minusHours(1)), AvailabilityDate.from(initialDate), AvailabilityPreference.fromTest(2))
    val availability2 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate.plusHours(2)), AvailabilityPreference.fromTest(3))
    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability1))
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq(availability2))
    val resources = List(resource1, resource2)
    val duration = AgendaDuration.fromTest("01:00:00")

    // Act
    val result = recursiveCheckSchedule(resources, duration, LocalDateTime.MIN, LocalDateTime.MAX, 0)

    // Assert
    result match
      case Right(_) =>
        fail("Expected Left[ImpossibleSchedule], but got Right")
      case Left(error) =>
        error should be(ImpossibleSchedule)
}