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
