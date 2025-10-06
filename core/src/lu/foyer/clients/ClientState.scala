package lu.foyer
package clients

import zio.schema.*
import zio.schema.annotation.caseName
import zio.schema.annotation.discriminatorName

import java.time.LocalDate

@discriminatorName("statusType")
sealed trait ClientState derives Schema
object ClientState:

  @caseName("actif")
  final case class Actif(
    lastName: ClientLastName,
    firstName: ClientFirstName,
    birthDate: ClientBirthDate,
    drivingLicenseDate: Option[ClientDrivingLicenseDate],
    phoneNumber: Option[PhoneNumberInput],
    email: Option[Email],
    address: Option[Address])
      extends ClientState derives Schema:

    def update(e: ClientEvent.Updated) =
      ClientState.Actif(
        e.lastName.getOrElse(lastName),
        e.firstName.getOrElse(firstName),
        e.birthDate.getOrElse(birthDate),
        e.drivingLicenseDate.orElse(drivingLicenseDate),
        e.phoneNumber.orElse(phoneNumber),
        e.email.orElse(email),
        e.address.orElse(address)
      )
    def disable(e: ClientEvent.Disabled) =
      ClientState.Inactif(
        lastName,
        firstName,
        birthDate,
        drivingLicenseDate,
        phoneNumber,
        email,
        address
      )
  end Actif

  @caseName("inactif")
  final case class Inactif(
    lastName: ClientLastName,
    firstName: ClientFirstName,
    birthDate: ClientBirthDate,
    drivingLicenseDate: Option[ClientDrivingLicenseDate],
    phoneNumber: Option[PhoneNumberInput],
    email: Option[Email],
    address: Option[Address])
      extends ClientState derives Schema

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
end ClientState
