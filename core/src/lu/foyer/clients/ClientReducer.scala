package lu.foyer
package clients

object ClientReducer extends Reducer[ClientEvent, ClientState]:

  def reduce(event: ClientEvent): Option[ClientState] = event match
    case e: ClientEvent.Created =>
      Some(
        ClientState.Actif(
          e.lastName,
          e.firstName,
          e.birthDate,
          e.drivingLicenseDate,
          e.phoneNumber,
          e.email,
          e.address
        )
      )
    case _: ClientEvent.Updated  => None
    case _: ClientEvent.Disabled => None

  def reduce(state: ClientState, event: ClientEvent): Option[ClientState] = (state, event) match
    case (s: ClientState.Actif, e: ClientEvent.Updated) =>
      Some(
        ClientState.Actif(
          e.lastName.getOrElse(s.lastName),
          e.firstName.getOrElse(s.firstName),
          e.birthDate.getOrElse(s.birthDate),
          e.drivingLicenseDate.orElse(s.drivingLicenseDate),
          e.phoneNumber.orElse(s.phoneNumber),
          e.email.orElse(s.email),
          e.address.orElse(s.address)
        )
      )
    case (s: ClientState.Actif, _: ClientEvent.Disabled) =>
      Some(
        ClientState.Inactif(
          s.lastName,
          s.firstName,
          s.birthDate,
          s.drivingLicenseDate,
          s.phoneNumber,
          s.email,
          s.address
        )
      )
    case _ => None
end ClientReducer
