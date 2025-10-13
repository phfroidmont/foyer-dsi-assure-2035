package lu.foyer

enum AppError(description: String) extends Throwable(description):
  case NotFound(desc: String)   extends AppError(desc)
  case Unexpected(desc: String) extends AppError(desc)
