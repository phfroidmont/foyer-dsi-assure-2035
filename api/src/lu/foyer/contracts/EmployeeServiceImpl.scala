package lu.foyer
package contracts

import zio.*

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
