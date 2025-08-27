package pj.domain.models

import pj.domain.models.simpleTypes.{ResourceName, RoleType}

final case class RoleScheduled(name: ResourceName, roleType: RoleType)
