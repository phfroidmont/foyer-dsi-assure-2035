package lu.foyer
package clients

import java.util.UUID
import zio.*

class ClientStateRepositoryInMemory(clients: Ref[Map[UUID, Entity[ClientState]]])
    extends StateRepository[ClientState]
    with InMemoryRepository[Entity[ClientState]](clients)

object ClientStateRepositoryInMemory:
  val layer = ZLayer.fromZIO(Ref.make(Map.empty).map(ClientStateRepositoryInMemory(_)))
