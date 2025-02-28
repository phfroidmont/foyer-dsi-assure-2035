package lu.foyer

import zio.prelude.*
import zio.schema.Schema

import java.time.LocalDate

trait RefinedType[Base, New]:
  inline def assume(value: Base): New = value.asInstanceOf[New]
  def validation(value: Base): Validation[String, New]

trait RefinedString[New <: String] extends RefinedType[String, New]:
  given Schema[New] = Schema[String].transformOrFail(
    validation(_).toEither.left.map(_.toList.mkString(", ")),
    Right(_)
  )

trait RefinedLocalDate[New <: LocalDate] extends RefinedType[LocalDate, New]:
  def apply(value: LocalDate): New = assume(value)
  override def validation(value: LocalDate): Validation[String, New] =
    Validation.succeed(assume(value))
  given Schema[New] = Schema[LocalDate].transform(assume, identity)

trait NonBlankString[New <: String] extends RefinedString[New]:
  override def validation(value: String): Validation[String, New] =
    if value.isBlank then Validation.fail("Cannot be blank")
    else Validation.succeed(assume(value))
