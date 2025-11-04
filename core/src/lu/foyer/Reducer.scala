package lu.foyer

trait Reducer[Event, State]:
  def fromEmpty: PartialFunction[Event, State]
  def fromState: PartialFunction[(State, Event), State]

  def reduce(event: Event): Option[State] =
    fromEmpty.lift(event)

  def reduce(state: State, event: Event): Option[State] =
    fromState.lift((state, event))
