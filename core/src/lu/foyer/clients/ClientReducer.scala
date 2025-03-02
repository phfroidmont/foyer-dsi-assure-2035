package lu.foyer
package clients

import zio.*

class ClientReducer() extends Reducer[ClientEvent, ClientState]:

  override val fromEmpty =
    case e: ClientEvent.Created => ClientState.create(e)

  override val fromState =
    case (s: ClientState.Actif, e: ClientEvent.Updated)  => s.update(e)
    case (s: ClientState.Actif, e: ClientEvent.Disabled) => s.disable(e)

object ClientReducer:
  val layer: ULayer[Reducer[ClientEvent, ClientState]] = ZLayer.succeed(ClientReducer())
