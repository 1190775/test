package pj.xml

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import pj.domain.models.*
import pj.domain.models.DomainError.*
import pj.domain.models.simpleTypes.*

import java.time.LocalDateTime
import scala.xml.Elem

@SuppressWarnings(Array("org.wartremover.warts.Null"))
class XMLWriterTest extends AnyFlatSpec with Matchers:

  "serialize" should "return a valid xml from a valid Schedule" in :
    val availability = Availability(AvailabilityDate.from(LocalDateTime.of(2022, 12, 31, 12, 0, 0)), AvailabilityDate.from(LocalDateTime.of(2022, 12, 31, 13, 0, 0)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val role = Role(resource, RoleType.President)
    val viva = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role))
    val vivaScheduled = VivaScheduled(viva.title, viva.student, LocalDateTime.of(2022, 12, 31, 12, 0, 0), LocalDateTime.of(2022, 12, 31, 13, 0, 0), 1, Seq(RoleScheduled(role.resource.name, role.roleType)))
    val schedule = Schedule(Seq(vivaScheduled))

    val result = XMLWriter.serialize(schedule)

    result.toString should include("<viva student=\"Student1\" title=\"Viva1\" start=\"2022-12-31T12:00:00\" end=\"2022-12-31T13:00:00\" preference=\"1\">")
    result.toString should include("<president name=\"Resource1\"/><advisor name=\"\"/>")

  it should "return empty XML for empty schedule" in :
    val schedule = Schedule(Seq())

    val result = XMLWriter.serialize(schedule)

    result.toString should include("<schedule xsi:noNamespaceSchemaLocation=\"../../schedule.xsd\" totalPreference=\"0\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">")

  "serializeScheduledViva" should "return a valid xml from a valid VivaScheduled" in :
    val availability = Availability(AvailabilityDate.from(LocalDateTime.of(2022, 12, 31, 12, 0, 0)), AvailabilityDate.from(LocalDateTime.of(2022, 12, 31, 13, 0, 0)), AvailabilityPreference.fromTest(1))
    val resource = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq(availability))
    val role = Role(resource, RoleType.President)
    val viva = Viva(VivaTitle.fromTest("Viva1"), Student.fromTest("Student1"), Seq(role))
    val vivaScheduled = VivaScheduled(viva.title, viva.student, LocalDateTime.parse("2022-12-31T12:00:00"), LocalDateTime.parse("2022-12-31T13:00:00"), 1, Seq(RoleScheduled(role.resource.name, role.roleType)))

    val result = XMLWriter.serializeScheduledViva(vivaScheduled)

    result.toString should include("<viva student=\"Student1\" title=\"Viva1\" start=\"2022-12-31T12:00:00\" end=\"2022-12-31T13:00:00\" preference=\"1\">")
    result.toString should include("<president name=\"Resource1\"/><advisor name=\"\"/>")

  "serializeRolesScheduled" should "return a valid xml from a valid list of RoleScheduled" in :
    val rolesScheduled = Seq(
      RoleScheduled(ResourceName.fromTest("Resource1"), RoleType.President),
      RoleScheduled(ResourceName.fromTest("Resource2"), RoleType.Advisor),
      RoleScheduled(ResourceName.fromTest("Resource3"), RoleType.CoAdvisor),
      RoleScheduled(ResourceName.fromTest("Resource4"), RoleType.Supervisor)
    )

    val result = XMLWriter.serializeRolesScheduled(rolesScheduled)

    result.toString should include("<president name=\"Resource1\"/>")
    result.toString should include("<advisor name=\"Resource2\"/>")
    result.toString should include("<coadvisor name=\"Resource3\"/>")
    result.toString should include("<supervisor name=\"Resource4\"/>")