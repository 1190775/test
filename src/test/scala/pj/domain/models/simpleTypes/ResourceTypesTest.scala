package pj.domain.models.simpleTypes

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import pj.domain.models.DomainError.*

import java.time.{Duration, LocalDateTime}


class ResourceTypesTest extends AnyFlatSpec with Matchers:

  "ResourceType" should "return the correct xmlNode for Teacher" in:
    val teacherType = ResourceType.Teacher
    teacherType.xmlNode should be("teacher")

  it should "return the correct xmlNode for External" in:
    val externalType = ResourceType.External
    externalType.xmlNode should be("external")

  "ResourceId" should "create a valid ResourceId from a non-empty string" in :
    val result = ResourceId.from("test")
    result.isRight shouldBe true
    result.getOrElse("") shouldBe "test"

  it should "return an error for an empty string" in :
    val result = ResourceId.from("")
    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe EmptyResourceId

  "ResourceName" should "create a valid ResourceName from a non-empty string" in :
    val result = ResourceName.from("test")
    result.isRight shouldBe true
    result.getOrElse("") shouldBe "test"

  it should "return an error for an empty string" in :
    val result = ResourceName.from("")
    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe EmptyResourceName

  "AvailabilityPreference" should "create a valid AvailabilityPreference from a valid integer string" in :
    val result = AvailabilityPreference.from("3")
    result.isRight shouldBe true
    result.getOrElse(0) shouldBe 3

  it should "return an error for an invalid integer string" in :
    val result = AvailabilityPreference.from("invalid")
    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe InvalidPreference("Failed to parse preference to integer: invalid")

  it should "return an error for an invalid integer lesser than 1" in :
    val result = AvailabilityPreference.from("0")
    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe InvalidPreference("0")

  it should "return an error for an invalid integer bigger than 5" in :
    val result = AvailabilityPreference.from("10")
    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe InvalidPreference("10")

  "AvailabilityDate" should "create a valid AvailabilityDate from a valid date string" in :
    val result = AvailabilityDate.from("2022-12-31T12:00:00")
    result.isRight shouldBe true
    result.getOrElse(LocalDateTime.MIN).toString shouldBe "2022-12-31T12:00"

  it should "return an error for an invalid date string" in :
    val result = AvailabilityDate.from("invalid")
    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe InvalidDateFormat("Failed to parse date: invalid")

  "AgendaDuration" should "create a valid AgendaDuration from a valid duration string" in :
    val result = AgendaDuration.from("01:00:00")
    result.isRight shouldBe true
    result.getOrElse(Duration.ZERO).toString shouldBe "PT1H"

  it should "return an error for an invalid duration string" in :
    val result = AgendaDuration.from("invalid")
    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe InvalidDuration("Invalid duration format: invalid")
  
