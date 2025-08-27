package pj.xml

import pj.domain.models.DomainError.*
import pj.domain.models.simpleTypes.*
import pj.domain.models.simpleTypes.ResourceType.{External, Teacher}
import pj.domain.models.simpleTypes.RoleType.{Advisor, CoAdvisor, President, Supervisor}
import pj.domain.models.*
import pj.xml.XML.*

import scala.xml.Node

object XMLReader:

  def agenda(xml: Node): Result[Agenda] =
    for
      resourcesXml <- fromNode(xml, "resources")
      rr <- resources(resourcesXml)
      vivasXml <- fromNode(xml, "vivas")
      vvs <- vivas(vivasXml, rr)
      durationString <- fromAttribute(xml, "duration")
      duration <- AgendaDuration.from(durationString)
    yield Agenda(vvs, duration)

  def vivas(xml: Node, resources: Seq[Resource]) =
    traverse((xml \ "viva"), viva(_, resources))

  def viva(xml: Node, resources: Seq[Resource]): Result[Viva] =
    for
      titleN <- fromAttribute(xml, "title")
      title <- VivaTitle.from(titleN)
      studentN <- fromAttribute(xml, "student")
      student <- Student.from(studentN)
      rls <- roles(xml, resources)
    yield Viva(title, student, rls)

  def roles(xml: Node, resources: Seq[Resource]): Result[Seq[Role]] =
    val map = resources.map(r => r.id -> r).toMap
    for
      pres <- presidents(xml, map)
      adv <- advisors(xml, map)
      coadv <- coadvisors(xml, map)
      superv <- supervisors(xml, map)
    yield pres ++ adv ++ coadv ++ superv

  def presidents(xml: Node, map: Map[ResourceId, Resource]): Result[Seq[Role]] =
    for
      pres <- traverse((xml \ "president"), role(_, President, Seq(ResourceType.Teacher), map))
      _ <- if (pres.sizeIs == 0) Left(XMLError("Node president is empty/undefined in viva"))
      else if (pres.sizeIs == 1) Right(true)
      else Left(MultiplePresidents(pres.size.toString))
    yield pres

  def advisors(xml: Node, map: Map[ResourceId, Resource]): Result[Seq[Role]] =
    for
      adv <- traverse((xml \ "advisor"), role(_, Advisor, Seq(ResourceType.Teacher), map))
      _ <- if (adv.sizeIs == 0) Left(XMLError("Node advisor is empty/undefined in viva"))
      else if (adv.sizeIs == 1) Right(true)
      else Left(MultipleAdvisors(adv.size.toString))
    yield adv

  def coadvisors(xml: Node, map: Map[ResourceId, Resource]): Result[Seq[Role]] =
    traverse((xml \ "coadvisor"), role(_, CoAdvisor, Seq(ResourceType.Teacher, ResourceType.External), map))

  def supervisors(xml: Node, map: Map[ResourceId, Resource]): Result[Seq[Role]] =
    traverse((xml \ "supervisor"), role(_, Supervisor, Seq(ResourceType.External), map))

  def role(xml: Node, roleType: RoleType, resourceTypes: Seq[ResourceType], map: Map[ResourceId, Resource]): Result[Role] =
    for
      ids <- fromAttribute(xml, "id")
      id <- ResourceId.from(ids)
      resource <- map.get(id).fold(Left(ResourceIdNotFound(ids)))(r => Right(r))
      _ <- if (resourceTypes.contains(resource.resourceType)) Right(true) else Left(InvalidResourceTypeForRole(ids))
    yield Role(resource, roleType)


  def resources(xml: Node): Result[List[Resource]] =
    for
      teachersXml <- fromNode(xml, "teachers")
      externalsXml <- fromNode(xml, "externals")
      teachersResult <- teachers(teachersXml)
      externalsResult <- externals(externalsXml)
    yield teachersResult ::: externalsResult

  def teachers(xml: Node): Result[List[Resource]] =
    traverse((xml \ "teacher"), resource(_, Teacher))

  def externals(xml: Node): Result[List[Resource]] =
    traverse((xml \ "external"), resource(_, External))

  def resource(xml: Node, resourceType: ResourceType): Result[Resource] =
    for
      ids <- fromAttribute(xml, "id")
      id <- ResourceId.from(ids)
      names <- fromAttribute(xml, "name")
      name <- ResourceName.from(names)
      availabilitiesList <- availabilities(xml)
    yield Resource(id, name, resourceType, availabilitiesList)

  def availabilities(xml: Node): Result[List[Availability]] =
    traverse((xml \ "availability"), availability)

  def availability(xml: Node): Result[Availability] =
    for
      starts <- fromAttribute(xml, "start")
      start <- AvailabilityDate.from(starts)
      ends <- fromAttribute(xml, "end")
      end <- AvailabilityDate.from(ends)
      _ <- if (AvailabilityDate.isBefore(start, end)) Right(true) else Left(AvailabilityDateProblem("End date should be after the start date."))
      preferenceStr <- fromAttribute(xml, "preference")
      preference <- AvailabilityPreference.from(preferenceStr)
    yield Availability(start, end, preference)





