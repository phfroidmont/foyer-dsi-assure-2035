package lu.foyer

import zio.schema.*

enum AppError(description: String) extends Throwable:
  case NotFound(desc: String)   extends AppError(desc)
  case Unexpected(desc: String) extends AppError(desc)
