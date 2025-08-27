package pj.domain.models.simpleTypes

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import pj.domain.models.DomainError.*


class VivaTypesTest extends AnyFlatSpec with Matchers:


  "VivaTitle" should "create a valid VivaTitle from a non-empty string" in:
    val result = VivaTitle.from("test")
    result.isRight shouldBe true
    result.getOrElse("") shouldBe "test"

  it should "return an error for an empty string" in:
    val result = VivaTitle.from("")
    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe VivaTitleEmpty

  "Student" should "create a valid Student from a non-empty string" in:
    val result = Student.from("test")
    result.isRight shouldBe true
    result.getOrElse("") shouldBe "test"

  it should "return an error for an empty string" in:
    val result = Student.from("")
    result.isLeft shouldBe true
    result.left.getOrElse(SomethingWeirdHappenedError) shouldBe StudentEmpty

