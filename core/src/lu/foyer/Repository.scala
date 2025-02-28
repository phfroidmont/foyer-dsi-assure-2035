package lu.foyer

import zio.*
import java.util.UUID

final case class Page(number: Int, size: Int, totals: Boolean)
final case class Paged[T](items: List[T], totals: Option[Long])

trait Repository[Entity, Id]:
  def fetchOne(id: Id): Task[Option[Entity]]
  def fetchMany(page: Page): Task[Paged[Entity]]
  def insert(entity: Entity): Task[Unit]
  def update(id: Id, entity: Entity): Task[Unit]
