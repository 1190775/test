package pj.domain.models

import pj.domain.models.simpleTypes.AgendaDuration

final case class Agenda(vivas: Seq[Viva], duration: AgendaDuration)
