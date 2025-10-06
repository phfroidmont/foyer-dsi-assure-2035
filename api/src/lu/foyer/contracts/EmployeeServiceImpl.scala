package lu.foyer
package contracts

import java.util.UUID
import zio.*
import lu.foyer.clients.Address
import scala.math.BigDecimal.RoundingMode
import java.util.Currency
import lu.foyer.clients.Country

object EmployeeServiceImpl extends EmployeeService:

  def fetchOne(subject: String): Either[String, Employee] =
    if subject == "usr:top" then
      Right(
        Employee(
          subject,
          EmployeeDisplayName.assume("MEIER Christoph"),
          Email.assume("top@foyer.lu")
        )
      )
    else Left("Invalid Employee")

  val layer = ZLayer.succeed(EmployeeServiceImpl)
