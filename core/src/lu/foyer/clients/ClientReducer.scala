package lu.foyer
package clients

import zio.*

object ClientReducer extends Reducer[ClientEvent, ClientState]:

  override val fromEmpty =
    case e: ClientEvent.Created => ClientState.create(e)

  override val fromState =
    case (s: ClientState.Actif, e: ClientEvent.Updated)  => s.update(e)
    case (s: ClientState.Actif, _: ClientEvent.Disabled) => s.disable()

  val live = ZLayer.succeed(ClientReducer)
