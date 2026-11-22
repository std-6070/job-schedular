@startuml
class Job {
    -int id
    -int arrivalTime
    -int burstTime
    -int priority
    -int remainingTime
    -int finishTime
    -bool isBatch
    +Job(id: int, arrivalTime: int, burstTime: int, priority: int)
    +tick(): boolean
    +getId() : int
    +getArrivalTime(): int
    +getBurstTime(): int
    +getRemainingTime(): int
    +getPriority(): int
    +getFinishTime(): int
    +getTurnaroundTime(): int
    +getWaitingTime(): int
    +setFinishTime(time : int): void
    +markAsBatch(): void
    +isBatch(): bool
}

note right of Job
    remainingTime is initially set to burstTime.
    tick() decrements remainingTime and returns
    false if remainingTime is zero.
    getTurnaroundTime() = finishTime - arrivalTime
    getWaitingTime() = finishTime - arrivalTime - burstTime
    isBatch indicates the job is CPU-bound
end note
@enduml   note for Job "tick() returns true if burstTime becomes 0."
