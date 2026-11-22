@startuml
class Job {
    -int arrivalTime
    -int burstTime
    -int priority
    -int remainingTime
    -int finishTime
    +Job(arrivalTime: int, burstTime: int, priority: int)
    +tick(): boolean
    +getArrivalTime(): int
    +getBurstTime(): int
    +getRemainingTime(): int
    +getPriority(): int
    +getFinishTime(): int
    +getTurnaroundTime(): int
    +getWaitingTime(): int
    +setFinishTime(time : int): void
}

note right of Job
    remainingTime is initially set to burstTime.
    tick() decrements remainingTime and returns
    false if remainingTime is zero.
    getTurnaroundTime() = finishTime - arrivalTime
    getWaitingTime() = finishTime - arrivalTime - burstTime
end note
@enduml   note for Job "tick() returns true if burstTime becomes 0."
