package lu.foyer
package contracts

import zio.*
import zio.Console.*
import zio.http.*
import zio.http.codec.*
import zio.http.codec.PathCodec.path
import zio.http.endpoint.*
import zio.schema.*

import java.net.URI
import java.time.LocalDate
import java.util.UUID

class ContractController(
  val commandEngine: CommandEngine[ContractCommand, ContractEvent, ContractState])
    extends CommandEngineController[ContractCommand, ContractEvent, ContractState]:
  override val onthology   = "org:example:insurance:contract"
  override val entityName  = "contracts"
  override val allEntities = List("clients", "contracts")

object ContractController:
  val layer = ZLayer.fromFunction(ContractController.apply)
