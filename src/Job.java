public class Job {

    private final int id;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;

    private int remainingTime;
    private int finishTime = -1;
    private boolean isBatchFlag = false;

    public Job(int id, int arrivalTime, int burstTime, int priority) {
        this.id            = id;
        this.arrivalTime   = arrivalTime;
        this.burstTime     = burstTime;
        this.priority      = priority;
        this.remainingTime = burstTime;
    }

    public boolean tick() {
        remainingTime--;
        return remainingTime > 0;
    }

    public void setFinishTime(int time) {
        this.finishTime = time;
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

    // turnaround = finishTime - arrivalTime
    public int getTurnaroundTime() {
        return finishTime - arrivalTime;
    }

    // waiting = turnaround - burstTime
    public int getWaitingTime() {
        return getTurnaroundTime() - burstTime;
    }

    @Override
    public String toString() {
        return "J" + id;
    }
}
