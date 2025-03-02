package lu.foyer
package clients

import zio.schema.*
import zio.schema.annotation.discriminatorName

import java.time.LocalDate

@discriminatorName("statusType")
enum ClientState derives Schema:
  case Actif(
    lastName: ClientLastName,
    firstName: ClientFirstName,
    birthDate: ClientBirthDate,
    drivingLicenseDate: Option[ClientDrivingLicenseDate],
    phoneNumber: Option[PhoneNumberInput],
    email: Option[Email],
    address: Option[Address])
  case Inactif(
    lastName: ClientLastName,
    firstName: ClientFirstName,
    birthDate: ClientBirthDate,
    drivingLicenseDate: Option[ClientDrivingLicenseDate],
    phoneNumber: Option[PhoneNumberInput],
    email: Option[Email],
    address: Option[Address])

object ClientState:
  def create(event: ClientEvent.Created) =
    ClientState.Actif(
      event.lastName,
      event.firstName,
      event.birthDate,
      event.drivingLicenseDate,
      event.phoneNumber,
      event.email,
      event.address
    )

extension (s: ClientState.Actif)
  def update(e: ClientEvent.Updated) =
    ClientState.Actif(
      e.lastName.getOrElse(s.lastName),
      e.firstName.getOrElse(s.firstName),
      e.birthDate.getOrElse(s.birthDate),
      e.drivingLicenseDate.orElse(s.drivingLicenseDate),
      e.phoneNumber.orElse(s.phoneNumber),
      e.email.orElse(s.email),
      e.address.orElse(s.address)
    )
  def disable(e: ClientEvent.Disabled) =
    ClientState.Inactif(
      s.lastName,
      s.firstName,
      s.birthDate,
      s.drivingLicenseDate,
      s.phoneNumber,
      s.email,
      s.address
    )
