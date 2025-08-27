package pj.propertyBased

import org.scalacheck.Gen
import pj.domain.models.{Agenda, Availability, Resource, Role, Viva}
import pj.domain.models.simpleTypes.ResourceType.{External, Teacher}
import pj.domain.models.simpleTypes.RoleType.{Advisor, CoAdvisor, President, Supervisor}
import pj.domain.models.simpleTypes.{AgendaDuration, AvailabilityDate, AvailabilityPreference, ResourceId, ResourceName, ResourceType, RoleType, Student, VivaTitle}
import scala.util.Random

import java.time.{Duration, LocalDateTime}

object Generators:

  val minVivasPerAgenda = 1
  val maxVivasPerAgenda = 10
  val minAgendaDuration = 15
  val maxAgendaDuration = 30
  val minRoles = 1
  val maxRoles = 9
  val numCharsTitle = 6
  val numCharsStudent = 6
  val maxSupervisors = 3
  val maxCoAdvisors = 3
  val maxPresidents = 3
  val maxAdvisors = 3

  def genResourceId(numCharacters: Int): Gen[ResourceId] =
    Gen.listOfN(numCharacters, Gen.alphaNumChar).map(_.mkString).flatMap(str =>
      ResourceId.from(str).fold(_ => Gen.fail, Gen.const)
    )

  def genResourceName(numCharacters: Int): Gen[ResourceName] =
    Gen.listOfN(numCharacters, Gen.alphaNumChar).map(_.mkString).flatMap(str =>
      ResourceName.from(str).fold(_ => Gen.fail, Gen.const)
    )

  def genVivaTitle(numCharacters: Int): Gen[VivaTitle] =
    Gen.listOfN(numCharacters, Gen.alphaNumChar).map(_.mkString).flatMap(str =>
      VivaTitle.from(str).fold(_ => Gen.fail, Gen.const)
    )

  def genStudent(numCharacters: Int): Gen[Student] =
    Gen.listOfN(numCharacters, Gen.alphaNumChar).map(_.mkString).flatMap(str =>
      Student.from(str).fold(_ => Gen.fail, Gen.const)
    )

  def genRole(resourceType: ResourceType, roleType: RoleType, avs: Seq[Availability]): Gen[Role] =
    for
      r <- genResource(resourceType, avs)
    yield Role(r, roleType)

  def genRoles(avs: Seq[Availability]): Gen[Seq[Role]] =
    for
      numPres <- Gen.choose(1, maxPresidents)
      pres <- Gen.listOfN(numPres, genRole(Teacher, President, avs))
      numAdv <- Gen.choose(1, maxAdvisors)
      advisors <- Gen.listOfN(numAdv, genRole(Teacher, Advisor, avs))
      numCoAdvisors <- Gen.choose(0, maxCoAdvisors)
      coAdvisors <- Gen.listOfN(numCoAdvisors, genRole(gResourceType.sample.getOrElse(Teacher), CoAdvisor, avs))
      numSupervisors <- Gen.choose(0, maxSupervisors)
      supervisors <- Gen.listOfN(numSupervisors, genRole(External, Supervisor, avs))
      roles <- pres ++ advisors ++ coAdvisors ++ supervisors
    yield roles

  def genViva(roles: Seq[Role], duration: Duration): Gen[Viva] =
    val spvList = roles.filter(r => r.roleType == Supervisor)
    val coAdvList = roles.filter(r => r.roleType == CoAdvisor)
    val presList = roles.filter(r => r.roleType == President)
    val advList = roles.filter(r => r.roleType == Advisor)
    for
      vTitle <- genVivaTitle(numCharsTitle)
      student <- genStudent(numCharsStudent)
      pres <- Gen.oneOf(presList)
      adv <- Gen.oneOf(advList)
      coAdv <- Gen.someOf(coAdvList)
      spv <- Gen.someOf(spvList)
      roleList <- Gen.const(Seq(pres, adv) ++ coAdv ++ spv)
      newRoleList <- Gen.const(roleList.map(role => {
        // To add new availabilities at the end
        val newRole = role.resource.availability.lastOption.fold(role)(last => {
          roleNewAvList(last, role, duration)
        })
        // To add new availabilities at the start
        newRole.resource.availability.headOption.fold(role)(last => {
          roleNewAvListInverted(last, role, duration)
        })
      }))
    yield Viva(vTitle, student, newRoleList)

  def roleNewAvList(availability: Availability, role : Role, duration : Duration): Role =
    val rand = new scala.util.Random
    val gap = rand.between(60, 10000)
    val newStartDate = availability.end.toLocalDateTime.plus(Duration.ofSeconds(gap))
    val numExtra = rand.nextInt(10)
    genAvailabilityList(numExtra, newStartDate, duration, false).map(avList => {
      val finalAvList = role.resource.availability ++ avList
      Role(Resource(role.resource.id, role.resource.name, role.resource.resourceType, finalAvList), role.roleType)
    }).sample.getOrElse(role)

  def roleNewAvListInverted(availability: Availability, role: Role, duration: Duration): Role =
    val rand = new scala.util.Random
    val gap = rand.between(60, 10000)
    val newStartDate = availability.start.toLocalDateTime.minus(Duration.ofSeconds(gap))
    val numExtra = rand.nextInt(10)
    genAvailabilityList(numExtra, newStartDate, duration, true).map(avList => {
      val finalAvList = avList ++ role.resource.availability
      Role(Resource(role.resource.id, role.resource.name, role.resource.resourceType, finalAvList), role.roleType)
    }).sample.getOrElse(role)


  def genVivas(duration: Duration): Gen[Seq[Viva]] =
    for
      num <- Gen.choose(minVivasPerAgenda, maxVivasPerAgenda)
      availabilities <- genAvailabilityList(num, LocalDateTime.now(), duration, false)
      roles <- genRoles(availabilities)
      vivas <- Gen.listOfN(num, genViva(roles, duration))
    yield vivas

  def genAgendaDuration: Gen[AgendaDuration] =
    Gen.choose(minAgendaDuration, maxAgendaDuration).flatMap(n =>
      AgendaDuration.from(Duration.ofMinutes(n))
    )

  def genValidAgenda: Gen[Agenda] =
    for
      agendaDuration <- genAgendaDuration
      vivas <- genVivas(agendaDuration.toDuration)
    yield Agenda(vivas, agendaDuration)

  def genResource(resourceType: ResourceType, avs: Seq[Availability]): Gen[Resource] =
    for
      id <- genResourceId(4)
      name <- genResourceName(4)

    yield Resource(id, name, resourceType, avs)

  lazy val gRoleType: Gen[RoleType] = Gen.oneOf(President, Advisor, CoAdvisor, Supervisor)

  lazy val gResourceType: Gen[ResourceType] = Gen.oneOf(External, Teacher)

  def genAvailabilityPreference(): Gen[AvailabilityPreference] =
    Gen.chooseNum(1, 5).flatMap(pre =>
      AvailabilityPreference.from(pre.toString).fold(_ => Gen.fail, Gen.const)
    )


  def genAvailabilityList(
                           numberOfAvailability: Int,
                           startTime: LocalDateTime,
                           duration: Duration,
                           inverted : Boolean
                         ): Gen[List[Availability]] =
    // Generate a list of random durations within the specified minimum duration
    val durationGen: Gen[Duration] = Gen.choose(duration.getSeconds, duration.getSeconds * 10).map(Duration.ofSeconds)
    val gapGen: Gen[Duration] = Gen.choose(60L, 10000L).map(Duration.ofSeconds)

    // Generate a list of time periods without preferences
    val timePeriodGen: Gen[List[(LocalDateTime, LocalDateTime)]] =
      if (inverted)
        val firstPeriod = (startTime, startTime.minus(durationGen.sample.getOrElse(duration)))
        Gen.listOfN(numberOfAvailability, durationGen).map { durations =>
          durations.scanLeft(firstPeriod) { case ((_, prevEnd), dur) =>
            val gap = gapGen.sample.getOrElse(Duration.ofMinutes(1))
            (prevEnd.minus(dur).minus(gap), prevEnd.minus(dur).minus(gap).minus(durationGen.sample.getOrElse(duration)))
          }.drop(1) // Drop the first period, as it's already defined
        }
      else
        val firstPeriod = (startTime, startTime.plus(durationGen.sample.getOrElse(duration)))
        Gen.listOfN(numberOfAvailability, durationGen).map { durations =>
          durations.scanLeft(firstPeriod) { case ((_, prevEnd), dur) =>
            val gap = gapGen.sample.getOrElse(Duration.ofMinutes(1))
            (prevEnd.plus(dur).plus(gap), prevEnd.plus(dur).plus(gap).plus(durationGen.sample.getOrElse(duration)))
          }.drop(1) // Drop the first period, as it's already defined
        }


    // Generate preferences for each time period using genPreference
    timePeriodGen.flatMap { timePeriods =>
      Gen.sequence(timePeriods.map { case (start, end) =>
        genAvailabilityPreference().map(preference => Availability(AvailabilityDate.from(start), AvailabilityDate.from(end), preference))
      })
    }