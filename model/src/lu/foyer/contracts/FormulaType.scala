package lu.foyer
package contracts

import zio.schema.*

enum FormulaType(val maxCoverage: Long, val basePremium: BigDecimal):
  case Bronze extends FormulaType(10_000, 600)
  case Silver extends FormulaType(25_000, 900)
  case Gold   extends FormulaType(250_000, 1500)

object FormulaType:
  enum Json:
    case bronze, silver, gold

  given Schema[FormulaType] = DeriveSchema
    .gen[Json].transform(
      {
        case Json.bronze => FormulaType.Bronze
        case Json.silver => FormulaType.Silver
        case Json.gold   => FormulaType.Gold
      },
      {
        case FormulaType.Bronze => Json.bronze
        case FormulaType.Silver => Json.silver
        case FormulaType.Gold   => Json.gold
      }
    )
