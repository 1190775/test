package pj.domain.models

import pj.domain.models.simpleTypes.RoleType

final case class Role(resource: Resource, roleType: RoleType)
