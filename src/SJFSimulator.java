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
	public static PriorityQueue<Job> arrivalQueue = new PriorityQueue<>(
			Comparator.comparingInt(Job::getArrivalTime));
	public static PriorityQueue<Job> readyQueue = new PriorityQueue<>(
			Comparator.comparingInt(Job::getRemainingTime)
					  .thenComparingInt(Job::getArrivalTime));
	public static LinkedList<Job> doneList = new LinkedList<>();
	public static Job currentJob = null;


	public static void main(String[] args) {
		/* SJF-01
		 *
		 * Implement: Define a set of jobs that will be used
		 * in this simulation.
		 *
		 * Start the simulation, then print job statistics, similar to
		 * PDF.
		 */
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
