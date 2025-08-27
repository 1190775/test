package pj.xml

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import pj.domain.models.simpleTypes.*
import pj.domain.models.DomainError.*
import pj.domain.models.*

import scala.xml.Elem

@SuppressWarnings(Array("org.wartremover.warts.Null"))
class XMLReaderTest extends AnyFlatSpec with Matchers:

  "agenda" should "return a valid Agenda from a valid xml" in :
    val xml: Elem = <agenda duration="01:00:00">
      <resources>
        <teachers>
          <teacher id="1" name="Teacher1">
            <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>
          </teacher>
          <teacher id="2" name="Teacher1">
            <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>
          </teacher>
        </teachers>
        <externals>
          <external id="3" name="External1">
            <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>
          </external>
        </externals>
      </resources>
      <vivas>
        <viva title="Viva1" student="Student1">
          <president id="1"/>
          <advisor id="2"/>
          <supervisor id="3"/>
        </viva>
      </vivas>
    </agenda>

    val result = XMLReader.agenda(xml)
    result.isRight shouldBe true
    result.getOrElse(null).vivas.length shouldBe 1
    result.getOrElse(null).duration.toDuration.toString shouldBe "PT1H"

  it should "return an error for an invalid xml" in :
    val xml: Elem = <agenda duration="01:00:00">
      <resources>
        <teachers>
          <teacher id="1" name="Teacher1">
            <availability start="2022-12-31T12:00:00" end="2022-12-31T11:00:00" preference="1"/>
          </teacher>
        </teachers>
      </resources>
      <vivas>
        <viva title="Viva1" student="Student1">
          <president id="1"/>
          <advisor id="2"/>
        </viva>
      </vivas>
    </agenda>

    val result = XMLReader.agenda(xml)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe XMLError("Node externals is empty/undefined in resources")

  "vivas" should "return a valid list of Vivas from a valid xml" in :
    val xml: Elem =
      <vivas>
        <viva title="Viva1" student="Student1">
          <president id="1"/>
          <advisor id="2"/>
        </viva>
        <viva title="Viva2" student="Student2">
          <president id="1"/>
          <advisor id="2"/>
        </viva>
      </vivas>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.Teacher, Seq())
    val resources = Seq(resource1, resource2)

    val result = XMLReader.vivas(xml, resources)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 2

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <vivas>
        <viva title="Viva1" student="Student1">
          <president id="1"/>
          <advisor id="3"/>
        </viva>
      </vivas>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.External, Seq())
    val resources = Seq(resource1, resource2)

    val result = XMLReader.vivas(xml, resources)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe ResourceIdNotFound("3")

  "viva" should "return a valid Viva from a valid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <president id="1"/>
        <advisor id="2"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.Teacher, Seq())
    val resources = Seq(resource1, resource2)

    val result = XMLReader.viva(xml, resources)

    result.isRight shouldBe true
    result.getOrElse(null).title shouldBe VivaTitle.fromTest("Viva1")
    result.getOrElse(null).student shouldBe Student.fromTest("Student1")
    result.getOrElse(null).roles.length shouldBe 2

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <president id="1"/>
        <advisor id="3"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.Teacher, Seq())
    val resources = Seq(resource1, resource2)

    val result = XMLReader.viva(xml, resources)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe ResourceIdNotFound("3")

  "roles" should "return a valid list of Roles from a valid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <president id="1"/>
        <advisor id="2"/>
        <coadvisor id="3"/>
        <supervisor id="4"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.Teacher, Seq())
    val resource3 = Resource(ResourceId.fromTest("3"), ResourceName.fromTest("Resource3"), ResourceType.External, Seq())
    val resource4 = Resource(ResourceId.fromTest("4"), ResourceName.fromTest("Resource4"), ResourceType.External, Seq())
    val resources = Seq(resource1, resource2, resource3, resource4)

    val result = XMLReader.roles(xml, resources)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 4

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <president id="1"/>
        <advisor id="5"/>
        <coadvisor id="3"/>
        <supervisor id="4"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.Teacher, Seq())
    val resource3 = Resource(ResourceId.fromTest("3"), ResourceName.fromTest("Resource3"), ResourceType.External, Seq())
    val resource4 = Resource(ResourceId.fromTest("4"), ResourceName.fromTest("Resource4"), ResourceType.External, Seq())
    val resources = Seq(resource1, resource2, resource3, resource4)

    val result = XMLReader.roles(xml, resources)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe ResourceIdNotFound("5")

  "presidents" should "return a valid list of Presidents from a valid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <president id="1"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resources = Map(resource1.id -> resource1)

    val result = XMLReader.presidents(xml, resources)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 1

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <president id="1"/>
        <president id="2"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.Teacher, Seq())
    val resources = Map(resource1.id -> resource1, resource2.id -> resource2)

    val result = XMLReader.presidents(xml, resources)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe MultiplePresidents("2")

  "advisors" should "return a valid list of Advisors from a valid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <advisor id="1"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resources = Map(resource1.id -> resource1)

    val result = XMLReader.advisors(xml, resources)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 1

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <advisor id="1"/>
        <advisor id="2"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resource2 = Resource(ResourceId.fromTest("2"), ResourceName.fromTest("Resource2"), ResourceType.Teacher, Seq())
    val resources = Map(resource1.id -> resource1, resource2.id -> resource2)

    val result = XMLReader.advisors(xml, resources)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe MultipleAdvisors("2")

  "coadvisors" should "return a valid list of CoAdvisors from a valid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <coadvisor id="1"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resources = Map(resource1.id -> resource1)

    val result = XMLReader.coadvisors(xml, resources)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 1

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <coadvisor id="3"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resources = Map(resource1.id -> resource1)

    val result = XMLReader.coadvisors(xml, resources)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe ResourceIdNotFound("3")

  "supervisors" should "return a valid list of Supervisors from a valid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <supervisor id="1"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.External, Seq())
    val resources = Map(resource1.id -> resource1)

    val result = XMLReader.supervisors(xml, resources)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 1

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <viva title="Viva1" student="Student1">
        <supervisor id="3"/>
      </viva>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.External, Seq())
    val resources = Map(resource1.id -> resource1)

    val result = XMLReader.supervisors(xml, resources)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe ResourceIdNotFound("3")

  "role" should "return a valid Role from a valid xml" in :
    val xml: Elem =
        <president id="1"/>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resources = Map(resource1.id -> resource1)

    val result = XMLReader.role(xml, RoleType.President, Seq(ResourceType.Teacher), resources)

    result.isRight shouldBe true
    result.getOrElse(null).resource.id shouldBe ResourceId.fromTest("1")
    result.getOrElse(null).roleType shouldBe RoleType.President

  it should "return an error for an invalid xml" in :
    val xml: Elem =
        <president id="3"/>

    val resource1 = Resource(ResourceId.fromTest("1"), ResourceName.fromTest("Resource1"), ResourceType.Teacher, Seq())
    val resources = Map(resource1.id -> resource1)

    val result = XMLReader.role(xml, RoleType.President, Seq(ResourceType.Teacher), resources)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe ResourceIdNotFound("3")

  "resources" should "return a valid list of Resources from a valid xml" in :
    val xml: Elem =
      <resources>
        <teachers>
          <teacher id="1" name="Teacher1">
            <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>
          </teacher>
        </teachers>
        <externals>
          <external id="2" name="External1">
            <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>
          </external>
        </externals>
      </resources>

    val result = XMLReader.resources(xml)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 2

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <resources>
        <teachers>
          <teacher id="1" name="Teacher1">
            <availability start="2022-12-31T12:00:00" end="2022-12-31T11:00:00" preference="1"/>
          </teacher>
        </teachers>
      </resources>

    val result = XMLReader.resources(xml)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe XMLError("Node externals is empty/undefined in resources")

  "teachers" should "return a valid list of Teacher Resources from a valid xml" in :
    val xml: Elem =
      <teachers>
        <teacher id="1" name="Teacher1">
          <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>
        </teacher>
        <teacher id="2" name="Teacher2">
          <availability start="2022-12-31T14:00:00" end="2022-12-31T15:00:00" preference="2"/>
        </teacher>
      </teachers>

    val result = XMLReader.teachers(xml)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 2

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <teachers>
        <teacher id="1" name="Teacher1">
          <availability start="2022-12-31T12:00:00" end="2022-12-31T11:00:00" preference="1"/>
        </teacher>
      </teachers>

    val result = XMLReader.teachers(xml)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe AvailabilityDateProblem("End date should be after the start date.")

  "externals" should "return a valid list of External Resources from a valid xml" in :
    val xml: Elem =
      <externals>
        <external id="1" name="External1">
          <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>
        </external>
        <external id="2" name="External2">
          <availability start="2022-12-31T14:00:00" end="2022-12-31T15:00:00" preference="2"/>
        </external>
      </externals>

    val result = XMLReader.externals(xml)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 2

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <externals>
        <external id="1" name="External1">
          <availability start="2022-12-31T12:00:00" end="2022-12-31T11:00:00" preference="1"/>
        </external>
      </externals>

    val result = XMLReader.externals(xml)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe AvailabilityDateProblem("End date should be after the start date.")

  "resource" should "return a valid Resource from a valid xml" in :
    val xml: Elem =
      <teacher id="1" name="Teacher1">
        <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>
      </teacher>

    val result = XMLReader.resource(xml, ResourceType.Teacher)

    result.isRight shouldBe true
    result.getOrElse(null).id shouldBe ResourceId.fromTest("1")
    result.getOrElse(null).name shouldBe ResourceName.fromTest("Teacher1")
    result.getOrElse(null).resourceType shouldBe ResourceType.Teacher
    result.getOrElse(null).availability.length shouldBe 1

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <teacher id="1" name="Teacher1">
        <availability start="2022-12-31T12:00:00" end="2022-12-31T11:00:00" preference="1"/>
      </teacher>

    val result = XMLReader.resource(xml, ResourceType.Teacher)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe AvailabilityDateProblem("End date should be after the start date.")

  "availabilities" should "return a valid list of Availabilities from a valid xml" in :
    val xml: Elem =
      <teacher id="1" name="Teacher1">
        <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>
        <availability start="2022-12-31T14:00:00" end="2022-12-31T15:00:00" preference="2"/>
      </teacher>

    val result = XMLReader.availabilities(xml)

    result.isRight shouldBe true
    result.getOrElse(Nil).length shouldBe 2

  it should "return an error for an invalid xml" in :
    val xml: Elem =
      <teacher id="1" name="Teacher1">
        <availability start="2022-12-31T12:00:00" end="2022-12-31T11:00:00" preference="1"/>
      </teacher>

    val result = XMLReader.availabilities(xml)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe AvailabilityDateProblem("End date should be after the start date.")

  "availability" should "return a valid Availability from a valid xml" in:
    val xml: Elem =
        <availability start="2022-12-31T12:00:00" end="2022-12-31T13:00:00" preference="1"/>

    val result = XMLReader.availability(xml)

    result.isRight shouldBe true
    result.getOrElse(null).start.toString shouldBe "2022-12-31T12:00"
    result.getOrElse(null).end.toString shouldBe "2022-12-31T13:00"
    result.getOrElse(null).preference.toString shouldBe "1"

  it should "return an error for an invalid xml" in:
    val xml: Elem =
        <availability start="2022-12-31T12:00:00" end="2022-12-31T11:00:00" preference="1"/>

    val result = XMLReader.availability(xml)

    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe AvailabilityDateProblem("End date should be after the start date.")
