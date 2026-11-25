/**
 * Job — shared process unit used by ALL simulators (SJF and ACS 1-4).
 *
 * JOB
 *
 * Design contract: doc/diagrams/JOB.md
 * Formulas:
 *   turnaround = finishTime  - arrivalTime
 *   waiting    = turnaround  - burstTime
 *   response   = firstCpuTime - arrivalTime
 *
 * tick() decrements remainingTime by 1 and returns false when
 * remainingTime reaches zero (job is done), true otherwise.
 * The caller must call setFinishTime(time) right after tick() returns false.
 */
public class Job {

    private final int id;
    private final int arrivalTime;
    private final int burstTime;      // original burst — never mutated
    private final int priority;

    private int remainingTime;
    private int finishTime   = -1;   // -1 = not yet finished
    private int firstCpuTime = -1;   // wall-clock tick of first CPU dispatch
    private boolean isBatchFlag = false;

    public Job(int id, int arrivalTime, int burstTime, int priority) {
        this.id            = id;
        this.arrivalTime   = arrivalTime;
        this.burstTime     = burstTime;
        this.priority      = priority;
        this.remainingTime = burstTime;
    }

    // ── core simulation method ────────────────────────────────────────────────
    /**
     * Advance this job by one CPU tick.
     * Records the first dispatch time on the very first call.
     *
     * @param currentTime the current wall-clock time (needed to record response)
     * @return false when remainingTime reaches 0 (job finished), true otherwise
     */
    public boolean tick(int currentTime) {
        if (firstCpuTime == -1) {
            firstCpuTime = currentTime;
        }
        remainingTime--;
        return remainingTime > 0;
    }

    /**
     * Zero-arg overload kept for ACSSimulator1 compatibility
     * (ACS does not pass time to tick). Response time will be -1 for ACS jobs
     * unless ACS code calls setFirstCpuTime(time) on a job's first dispatch;
     * failing to do so means getResponseTime() will return -1 for that job.
     */
    public boolean tick() {
        remainingTime--;
        return remainingTime > 0;
    }

    public void setFinishTime(int time) {
        this.finishTime = time;
    }

    /** Called by SJFSimulator on first dispatch so response time is accurate. */
    public void setFirstCpuTime(int time) {
        if (firstCpuTime == -1) {
            firstCpuTime = time;
        }
    }

    public void markAsBatch() {
        this.isBatchFlag = true;
    }

    public int getId()            { return id; }
    public int getArrivalTime()   { return arrivalTime; }
    public int getBurstTime()     { return burstTime; }
    public int getRemainingTime() { return remainingTime; }
    public int getPriority()      { return priority; }
    public int getFinishTime()    { return finishTime; }
    public boolean isBatch()      { return isBatchFlag; }

    /** turnaround = finishTime - arrivalTime */
    public int getTurnaroundTime() {
        return finishTime - arrivalTime;
    }

    /** waiting = turnaround - burstTime */
    public int getWaitingTime() {
        return getTurnaroundTime() - burstTime;
    }

    /** response = firstCpuTime - arrivalTime  (-1 if never dispatched) */
    public int getResponseTime() {
        if (firstCpuTime == -1) return -1;
        return firstCpuTime - arrivalTime;
    }

    @Override
    public String toString() {
        return "P" + id;
    }
}
