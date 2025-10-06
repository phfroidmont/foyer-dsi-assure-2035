package lu.foyer
package contracts

import zio.schema.*
import java.util.Currency

opaque type EmployeeDisplayName <: String = String
object EmployeeDisplayName extends NonBlankString[EmployeeDisplayName]

final case class Employee(uid: String, displayName: EmployeeDisplayName, email: Email)
    derives Schema
