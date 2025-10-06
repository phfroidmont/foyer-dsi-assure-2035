package lu.foyer
package clients

import zio.schema.*
import zio.schema.annotation.caseName
import zio.schema.annotation.discriminatorName

import java.time.LocalDate

@discriminatorName("eventType")
sealed trait ClientEvent derives Schema
object ClientEvent:

  @caseName("created")
  final case class Created(
    lastName: ClientLastName,
    firstName: ClientFirstName,
    birthDate: ClientBirthDate,
    drivingLicenseDate: Option[ClientDrivingLicenseDate],
    phoneNumber: Option[PhoneNumberInput],
    email: Option[Email],
    address: Option[Address])
      extends ClientEvent derives Schema

  @caseName("updated")
  final case class Updated(
    lastName: Option[ClientLastName],
    firstName: Option[ClientFirstName],
    birthDate: Option[ClientBirthDate],
    drivingLicenseDate: Option[ClientDrivingLicenseDate],
    phoneNumber: Option[PhoneNumberInput],
    email: Option[Email],
    address: Option[Address])
      extends ClientEvent derives Schema

  @caseName("disabled")
  final case class Disabled(reason: ClientDisabledReason) extends ClientEvent derives Schema
