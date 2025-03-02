package lu.foyer
package clients

import java.util.UUID
import zio.*

class ClientEventRepositoryInMemory(events: Ref[Map[UUID, Event[ClientEvent]]])
    extends EventRepository[ClientEvent]
    with InMemoryRepository[Event[ClientEvent]](events):
  def fetchOne(entityId: UUID, eventId: UUID): Task[Option[Event[ClientEvent]]] =
    events.get.map(_.get(eventId))
  def fetchMany(entityId: UUID, page: Page): Task[Paged[Event[ClientEvent]]] =
    events.get
      .map(entities =>
        val items = entities.values
          .filter(_.entityId == entityId)
          .drop(page.number.getOrElse(0) * page.size.getOrElse(50))
          .take(page.size.getOrElse(50))
        Paged(items.toList, if page.totals.getOrElse(false) then Some(entities.size) else None)
      )

object ClientEventRepositoryInMemory:
  val layer = ZLayer.fromZIO(Ref.make(Map.empty).map(ClientEventRepositoryInMemory(_)))
