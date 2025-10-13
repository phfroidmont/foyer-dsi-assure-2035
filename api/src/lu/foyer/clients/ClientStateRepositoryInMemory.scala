package lu.foyer
package clients

import zio.*

class ClientStateRepositoryInMemory(clients: Ref[Map[String, Entity[ClientState]]])
    extends StateRepository[ClientState]
    with InMemoryRepository[Entity[ClientState]](clients)

object ClientStateRepositoryInMemory:
  val layer = ZLayer.fromZIO(Ref.make(Map.empty).map(ClientStateRepositoryInMemory(_)))
