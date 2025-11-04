package lu.foyer

import zio.*
import zio.schema.Schema

import lu.foyer.auth.UserInfo

final case class Entity[T](entityId: String, data: T, version: Long)
final case class Event[T](entityId: String, data: T, eventId: String)

trait StateRepository[Data] extends Repository[Entity[Data], String]
trait EventRepository[Data] extends Repository[Event[Data], String]:
  def fetchOne(entityId: String, eventId: String): Task[Option[Event[Data]]]
  def fetchMany(entityId: String, page: Page): Task[Paged[Event[Data]]]

trait Reducer[Event, State]:
  def fromEmpty: PartialFunction[Event, State]
  def fromState: PartialFunction[(State, Event), State]

  def reduce(event: Event): Option[State] =
    fromEmpty.lift(event)

  def reduce(state: State, event: Event): Option[State] =
    fromState.lift((state, event))
