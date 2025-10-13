package lu.foyer
package clients

import zio.*

class ClientEventRepositoryInMemory(events: Ref[Map[String, Event[ClientEvent]]])
    extends EventRepository[ClientEvent]
    with InMemoryRepository[Event[ClientEvent]](events):
  def fetchOne(entityId: String, eventId: String): Task[Option[Event[ClientEvent]]] =
    events.get.map(_.get(eventId))
  def fetchMany(entityId: String, page: Page): Task[Paged[Event[ClientEvent]]] =
    events.get
      .map(entities =>
        val items = entities.values
          .filter(_.entityId == entityId)
          .drop(page.number.getOrElse(0) * page.size.getOrElse(50))
          .take(page.size.getOrElse(50))
        Paged(items.toList, if page.totals.getOrElse(true) then Some(entities.size) else None)
      )

object ClientEventRepositoryInMemory:
  val layer = ZLayer.fromZIO(Ref.make(Map.empty).map(ClientEventRepositoryInMemory(_)))
