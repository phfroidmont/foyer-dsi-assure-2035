package lu.foyer
package contracts

import zio.*

class ContractStateRepositoryInMemory(clients: Ref[Map[String, Entity[ContractState]]])
    extends StateRepository[ContractState]
    with InMemoryRepository[Entity[ContractState]](clients)

object ContractStateRepositoryInMemory:
  val layer = ZLayer.fromZIO(Ref.make(Map.empty).map(ContractStateRepositoryInMemory(_)))
