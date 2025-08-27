package pj.domain.schedule

import pj.domain.models.Result
import scala.xml.Elem

trait Schedule:
  def create(xml: Elem): Result[Elem]
