package pj.domain.models

import pj.domain.models.Role
import pj.domain.models.simpleTypes.{Student, VivaTitle}

final case class Viva(title: VivaTitle, student: Student, roles: Seq[Role])
