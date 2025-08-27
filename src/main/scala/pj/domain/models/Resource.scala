package pj.domain.models

import pj.domain.models.Availability
import pj.domain.models.simpleTypes.{ResourceId, ResourceName, ResourceType}

final case class Resource(id: ResourceId, name: ResourceName, resourceType: ResourceType, availability: Seq[Availability])
