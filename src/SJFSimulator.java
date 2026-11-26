import java.util.*;

public class SJFSimulator implements Scheduler {

    /* SJF-00
     *
     * Implement: Define the variables that you will use here.
     * Make sure that variables that are constant are marked with `final`.
     */

    // NOTE (SJF-03): the declarations below are the minimum required
    // for printStatistics() to compile. SJF-00 owner should replace or expand them.
    public static final int CS = 0;
    public static final PriorityQueue<Job> arrivalQueue = new PriorityQueue<>(
            Comparator.comparingInt(Job::getArrivalTime).thenComparingInt(Job::getId));
    public static final PriorityQueue<Job> readyQueue = new PriorityQueue<>(
            Comparator.comparingInt(Job::getRemainingTime)
                    .thenComparingInt(Job::getArrivalTime)
                    .thenComparingInt(Job::getId));
    public static final LinkedList<Job> doneList = new LinkedList<>();
    public static Job currentJob = null;
    public static Job lastJob = null;
    public static int time = 0;


    public static void main(String[] args) {
        /* SJF-01
         *
         * Implement: Define a set of jobs that will be used
         * in this simulation.
         *
         * Start the simulation, then print job statistics, similar to
         * PDF.
         */
        arrivalQueue.add(new Job(1, 0, 4, 2));
        arrivalQueue.add(new Job(2, 1, 7, 3));
        arrivalQueue.add(new Job(3, 3, 2, 1));
        new SJFSimulator().simulate();
        printStatistics();
    }


    @Override
    public void simulate() {
        /* SJF-02
         *
         * Implement: Start simulation. Read `doc/SJF.md`.
         * Make sure to print appropriate messages similar to the
         * assignment PDF file.
         *
         * NOTE: Nothing will be printed and printStatistics() will show
         * "No jobs completed." until this method is implemented.
         */
        while (!arrivalQueue.isEmpty() || !readyQueue.isEmpty() || currentJob != null) {
            admitArrivals();
            if (currentJob != null && !readyQueue.isEmpty()
                    && readyQueue.peek().getRemainingTime() < currentJob.getRemainingTime()) {
                readyQueue.add(currentJob);
                currentJob = null;
            }
            if (currentJob == null && !readyQueue.isEmpty()) {
                currentJob = readyQueue.poll();
                if (lastJob != null && lastJob != currentJob) contextSwitch();
                lastJob = currentJob;
            }
            printStep();
            boolean alive = currentJob != null && currentJob.tick(time);
            time++;
            if (currentJob != null && !alive) {
                currentJob.setFinishTime(time);
                doneList.add(currentJob);
                currentJob = null;
            }
        }
    }


    private static void admitArrivals() {
        while (!arrivalQueue.isEmpty() && arrivalQueue.peek().getArrivalTime() <= time)
            readyQueue.add(arrivalQueue.poll());
    }

    private static void contextSwitch() {
        if (CS == 0) return;
        System.out.println(time + "\tContext switch saves " + lastJob + " and loads " + currentJob);
        time += CS;
        admitArrivals();
    }

    private static void printStep() {
        List<Job> sorted = new ArrayList<>(readyQueue);
        sorted.sort(readyQueue.comparator());
        StringJoiner queue = new StringJoiner(", ", "[", "]");
        for (Job j : sorted) queue.add(j + " (remaining: " + j.getRemainingTime() + ")");
        System.out.println(time + "\t" + (currentJob == null ? "Idle" : currentJob) + "\tReady: " + queue);
    }


    public static void printStatistics() {
        /* SJF-03
         *
         * Print simulation statistics after simulate() has finished.
         * Columns: Process | Finish | Turnaround | Waiting | Response
         * Footer:  Average Turnaround, Average Waiting
         */

        if (doneList.isEmpty()) {
            System.out.println("No jobs completed.");
            return;
        }

        // ── header ────────────────────────────────────────────────────────────
        System.out.println();
        System.out.println("=".repeat(60));
        System.out.printf("%-9s %8s %12s %10s %10s%n",
                "Process", "Finish", "Turnaround", "Waiting", "Response");
        System.out.println("-".repeat(60));

        // ── per-process rows (sorted by id, original doneList unchanged) ──────
        double totalTurnaround = 0;
        double totalWaiting    = 0;

        List<Job> sorted = new ArrayList<>(doneList);
        sorted.sort(Comparator.comparingInt(Job::getId));

        for (Job j : sorted) {
            int finish     = j.getFinishTime();
            int turnaround = j.getTurnaroundTime();
            int waiting    = j.getWaitingTime();
            int response   = j.getResponseTime();

            System.out.printf("%-9s %8d %12d %10d %10s%n",
                    "P" + j.getId(),
                    finish,
                    turnaround,
                    waiting,
                    response >= 0 ? Integer.toString(response) : "N/A");

            totalTurnaround += turnaround;
            totalWaiting    += waiting;
        }

        // ── averages ──────────────────────────────────────────────────────────
        int n = doneList.size();
        System.out.println("=".repeat(60));
        System.out.printf("%-6s %8s %12.2f %10.2f%n",
                "Avg", "",
                totalTurnaround / n,
                totalWaiting    / n);
        System.out.println("=".repeat(60));
    }
}
