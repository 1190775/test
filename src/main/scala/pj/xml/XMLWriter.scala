package pj.xml

import pj.domain.models.simpleTypes.RoleType
import pj.domain.models.{RoleScheduled, Schedule, VivaScheduled}

import java.time.format.DateTimeFormatter
import scala.xml.{Elem, Node}

object XMLWriter:

  def serialize(sch: Schedule): Elem =
    val orderedVivas = sch.vivas.sortBy(_.start)
    <schedule xsi:noNamespaceSchemaLocation="../../schedule.xsd" totalPreference={sch.vivas.foldLeft(0)(_ + _.preference).toString} xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
      {orderedVivas.map(serializeScheduledViva)}
    </schedule>

  def serializeScheduledViva(scheduledViva: VivaScheduled): Node =
    val resourcesXML = serializeRolesScheduled(scheduledViva.roles)
    <viva student={scheduledViva.student.toString} title={scheduledViva.title.toString} start={scheduledViva.start.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)} end={scheduledViva.end.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)} preference={scheduledViva.preference.toString}>
      {resourcesXML}
    </viva>

  def serializeRolesScheduled(rolesSch: Seq[RoleScheduled]): List[Node] =
    val presidentXML = <president name={rolesSch.find(r => r.roleType == RoleType.President).fold("")(j => j.name.toString)}/>
    val advisorXML = <advisor name={rolesSch.find(r => r.roleType == RoleType.Advisor).fold("")(j => j.name.toString)}/>
    val coAdvisorsXML = rolesSch.filter(r => r.roleType == RoleType.CoAdvisor).map(advisor => <coadvisor name={advisor.name.toString}/>)
    val supervisorsXML = rolesSch.filter(r => r.roleType == RoleType.Supervisor).map(supervisor => <supervisor name={supervisor.name.toString}/>)
    List(presidentXML, advisorXML, coAdvisorsXML, supervisorsXML).flatten