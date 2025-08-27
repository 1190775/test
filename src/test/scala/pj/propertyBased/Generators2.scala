package pj.propertyBased

import org.scalacheck.Gen
import pj.domain.models.simpleTypes.ResourceType.{External, Teacher}
import pj.domain.models.simpleTypes.RoleType.{Advisor, CoAdvisor, President, Supervisor}
import pj.domain.models.simpleTypes.*
import pj.domain.models.*
import pj.propertyBased.Generators.*
import java.time.{Duration, LocalDateTime}

/*
This Generator is not being used,
was another variant for generating
 */
object Generators2:

  val minVivasPerAgenda = 2
  val maxVivasPerAgenda = 2
  val minAgendaDuration = 30
  val maxAgendaDuration = 30
  val minRoles = 1
  val maxRoles = 9
  val numCharsTitle = 6
  val numCharsStudent = 6
  val maxSupervisors = 1
  val maxCoAdvisors = 1
  val maxPresidents = 1
  val maxAdvisors = 1

  def genValidAgenda2: Gen[Agenda] =
    for
      agendaDuration <- genAgendaDuration
      vivas <- genVivas2(agendaDuration.toDuration)
    yield Agenda(vivas, agendaDuration)


  def genVivas2(duration: Duration): Gen[Seq[Viva]] =
    for
      num <- Gen.choose(minVivasPerAgenda, maxVivasPerAgenda)
      availabilities <- genAvailabilityList(num, LocalDateTime.now(), duration, false)
      roles <- genRolesUnavailable()
      vivas <- genNewVivas2(availabilities, roles, duration)
    yield vivas

  def genNewVivas2(ls: List[Availability], roles: Seq[Role], duration: Duration): Gen[List[Viva]] =
    (1 to ls.size).foldLeft(Gen.const((ls.toSet, roles, List.empty[(Availability, Viva)]))) { (gacc, _) =>
      for
        (ls, roles, lt) <- gacc
        l <- Gen.oneOf(ls) // Choose availability
        (v, updatedRoles) <- genViva2(roles, duration, l) // Create viva and get updated roles
      yield (ls - l, updatedRoles, (l, v) :: lt)
    }.map { case (_, updatedRoles, vivas) => {
      val onlyVivas = vivas.map(_._2)
      val newVivas = onlyVivas.map(v => Viva(v.title, v.student,
        updatedRoles.filter(r => v.roles.map( vr => vr.resource.id).contains(r.resource.id))))
      newVivas
    } }

  def genViva2(roles: Seq[Role], duration: Duration, availabilityViva: Availability): Gen[(Viva, Seq[Role])] =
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
        // Add guaranteed viva availability
        val availabilitiesOrdered = (role.resource.availability :+ availabilityViva).sortBy(_.start.toLocalDateTime)
        val availableResource = Resource(role.resource.id, role.resource.name, role.resource.resourceType, availabilitiesOrdered)
        val availableRole = Role(availableResource, role.roleType)
        // To add new availabilities at the end
        val newRole = availableRole.resource.availability.lastOption.fold(availableRole)(last => {
          roleNewAvList(last, availableRole, duration)
        })
        // To add new availabilities at the start
        newRole.resource.availability.headOption.fold(availableRole)(last => {
          roleNewAvListInverted(last, availableRole, duration)
        })
      }))
      updatedRoles <- Gen.const(roles.filterNot(roleList.contains) ++ newRoleList)
    yield (Viva(vTitle, student, newRoleList), updatedRoles)

  def genRolesUnavailable(): Gen[Seq[Role]] =
    for
      numPres <- Gen.choose(1, maxPresidents)
      pres <- Gen.listOfN(numPres, genRole(Teacher, President, Nil))
      numAdv <- Gen.choose(1, maxAdvisors)
      advisors <- Gen.listOfN(numAdv, genRole(Teacher, Advisor, Nil))
      numCoAdvisors <- Gen.choose(0, maxCoAdvisors)
      coAdvisors <- Gen.listOfN(numCoAdvisors, genRole(gResourceType.sample.getOrElse(Teacher), CoAdvisor, Nil))
      numSupervisors <- Gen.choose(0, maxSupervisors)
      supervisors <- Gen.listOfN(numSupervisors, genRole(External, Supervisor, Nil))
      roles <- pres ++ advisors ++ coAdvisors ++ supervisors
    yield roles