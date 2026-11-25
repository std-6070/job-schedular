public class Job {
    private final int id;
    private final int arrivalTime;
    private final int burstTime;
    private int priority;
    private int remainingTime;
    private int finishTime;
    private boolean isBatch;

    public Job(int id, int arrivalTime, int burstTime, int priority) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.remainingTime = burstTime;
        this.finishTime = -1;
        this.isBatch = false;
    }

    public boolean tick() {
        if (remainingTime > 0) {
            remainingTime--;
        }
        return remainingTime > 0;
    }

    public int getId() {
        return id;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public int getPriority() {
        return priority;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public int getTurnaroundTime() {
        return finishTime - arrivalTime;
    }

    public int getWaitingTime() {
        return finishTime - arrivalTime - burstTime;
    }

    public void setFinishTime(int time) {
        finishTime = time;
    }

    public void markAsBatch() {
        isBatch = true;
    }

    public boolean isBatch() {
        return isBatch;
    }
}
