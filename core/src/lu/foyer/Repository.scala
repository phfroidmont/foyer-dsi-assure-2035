package lu.foyer

import zio.*
import zio.schema.*
import zio.schema.annotation.fieldName

import java.util.UUID

final case class Page(
  @fieldName("page[number]")
  number: Option[Int],
  @fieldName("page[size]")
  size: Option[Int],
  @fieldName("page[totals]")
  totals: Option[Boolean])
    derives Schema
final case class Paged[T](items: List[T], totals: Option[Long])

trait Repository[Entity, Id]:
  def fetchOne(id: Id): Task[Option[Entity]]
  def fetchMany(page: Page): Task[Paged[Entity]]
  def insert(id: Id, entity: Entity): Task[Unit]
  def update(id: Id, entity: Entity): Task[Unit]

trait InMemoryRepository[State](entities: Ref[Map[UUID, State]]) extends Repository[State, UUID]:
  def fetchOne(id: UUID): Task[Option[State]] = entities.get.map(_.get(id))
  def fetchMany(page: Page): Task[Paged[State]] = entities.get.map(entities =>
    val items =
      entities.values
        .drop(page.number.getOrElse(0) * page.size.getOrElse(50)).take(page.size.getOrElse(50))
    Paged(items.toList, if page.totals.getOrElse(false) then Some(entities.size) else None)
  )
  def insert(id: UUID, entity: State): Task[Unit] =
    entities.update(entities => entities.updated(id, entity))
  def update(id: UUID, entity: State): Task[Unit] =
    entities.update(entities => entities.updated(id, entity))
