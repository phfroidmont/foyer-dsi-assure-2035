package lu.foyer
package contracts

import java.util.UUID
import zio.*

class ContractEventRepositoryInMemory(events: Ref[Map[UUID, Event[ContractEvent]]])
    extends EventRepository[ContractEvent]
    with InMemoryRepository[Event[ContractEvent]](events):
  def fetchOne(entityId: UUID, eventId: UUID): Task[Option[Event[ContractEvent]]] =
    events.get.map(_.get(eventId))
  def fetchMany(entityId: UUID, page: Page): Task[Paged[Event[ContractEvent]]] =
    events.get
      .map(entities =>
        val items = entities.values
          .filter(_.entityId == entityId)
          .drop(page.number.getOrElse(0) * page.size.getOrElse(50))
          .take(page.size.getOrElse(50))
        Paged(items.toList, if page.totals.getOrElse(false) then Some(entities.size) else None)
      )

object ContractEventRepositoryInMemory:
  val layer = ZLayer.fromZIO(Ref.make(Map.empty).map(ContractEventRepositoryInMemory(_)))
