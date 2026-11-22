

Aging is a technique that gradually raises the priority of a process the longer it waits
in the ready queue. Its purpose is to prevent starvation.

In priority scheduling (and SJF, which is priority scheduling where priority is burst length),
a steady stream of high-priority or short jobs can keep a low-priority or long job waiting indefinitely.
The scheduler always picks someone "better," so the unlucky process never runs.
Early systems reportedly had low-priority jobs waiting for a very long time because of this.

In the `handleAging()` method, the general implementation would be:

```
effectivePriority = basePriority - (waitingTime / agingInterval)
```

where:
1. *agingInterval* = 4 (constant, based on the assignment PDF),
2. *waitingTime* is the time the process has been waiting since it last dispach.
3. *effectivePriority* is the new Job priority.
