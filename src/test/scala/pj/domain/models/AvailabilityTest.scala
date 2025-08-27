import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import pj.domain.models.Availability
import pj.domain.models.simpleTypes.{AvailabilityDate, AvailabilityPreference}
import java.time.LocalDateTime

@SuppressWarnings(Array("org.wartremover.warts.OptionPartial"))
class AvailabilityTest extends AnyFlatSpec with Matchers {

  "adjustAvailabilities" should "adjust the availabilities correctly" in:
    // Arrange
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate.minusHours(1)), AvailabilityDate.from(initialDate.plusHours(3)), AvailabilityPreference.fromTest(2))
    val availability2 = Availability(AvailabilityDate.from(initialDate.plusHours(1)), AvailabilityDate.from(initialDate.plusHours(5)), AvailabilityPreference.fromTest(3))
    val availabilities = Seq(availability1, availability2)

    // Act
    val result = Availability.adjustAvailabilities(initialDate, initialDate.plusHours(2), availabilities)

    // Assert
    result.length should be (3)
    result.headOption.get.start.toLocalDateTime should be (initialDate.minusHours(1))
    result.headOption.get.end.toLocalDateTime should be (initialDate)
    result.drop(1).headOption.get.start.toLocalDateTime should be (initialDate.plusHours(2))
    result.drop(1).headOption.get.end.toLocalDateTime should be (initialDate.plusHours(3))
    result.drop(2).headOption.get.start.toLocalDateTime should be (initialDate.plusHours(2))
    result.drop(2).headOption.get.end.toLocalDateTime should be (initialDate.plusHours(5))

  "validateNewList" should "validate the new list of availabilities correctly" in:
    // Arrange
    val initialDate = LocalDateTime.now()
    val availability1 = Availability(AvailabilityDate.from(initialDate.minusHours(1)), AvailabilityDate.from(initialDate), AvailabilityPreference.fromTest(2))
    val availability2 = Availability(AvailabilityDate.from(initialDate), AvailabilityDate.from(initialDate), AvailabilityPreference.fromTest(3))
    val availabilities = List(availability1, availability2)

    // Act
    val result = Availability.removeEmptyPeriods(availabilities)

    // Assert
    result.length should be (1)
    result.headOption.get.start.toLocalDateTime should be (initialDate.minusHours(1))
    result.headOption.get.end.toLocalDateTime should be (initialDate)
}