import java.util.*;

public class ACSSimulator1 {

	/* ACS-00
	 *
	 * Refactoring: These two variables decide the project. The assignment requires
	 * multiple test cases with different values for these two.
	 *
	 * It would be as easy as copying this whole file with a different file name,
	 * and changing these two variables with different values to see the output result
	 */
	public static final int Q = 3;
	public static final int CS = 0;

	public static PriorityQueue<Job> arrivalQueue = new PriorityQueue<>(
			Comparator.comparingInt(Job::getArrivalTime));

	// tier-1 queue
	public static PriorityQueue<Job> readyQueue = new PriorityQueue<>(
			Comparator.comparingInt(Job::getPriority)
				.thenComparingInt(Job::getArrivalTime));
	
	// tier-2 queue
	public static PriorityQueue<Job> batchQueue = new PriorityQueue<>(
			Comparator.comparingInt(Job::getPriority));

	// a list of termintated processes
	public static LinkedList<Job> doneList = new LinkedList<>();

	// current running job
	public static Job currentJob = null;

	public static void main(String args[]) {
		/* ACS-01
		 *
		 * Fix: Allow Job() constructor to receive input.
		 * The input should be in the same order as Job() constructor
		 */
		Job j1 = new Job(0, 4, 2);
		Job j2 = new Job(1, 7, 3);
		Job j3 = new Job(3, 2, 1);

		arrivalQueue.offer(j1);
		arrivalQueue.offer(j2);
		arrivalQueue.offer(j3);

		simulate();
		printStatistics();
	}

	public static void simulate() {
		/* ACS-02
		 *
		 * Implement: Main loop scheduler.
		 */
	}

	public static void contextSwitch(int time) {
		/* ACS-03
		 *
		 * Implement: Context Switching. Change the `currentJob` variable. Decide
		 * which Job gets into readyQueue (teir 1) or batchQueue (teir 2) queues.
		 */

		/* ACS-04
		 *
		 * Implement: Print appropriate and pretty message similar to that in
		 * the assignment. Indicaing the switching process.
		 */
	}

	// the aging mechanism tier 3
	// called by simulate()
	public static void handleAging() {
		/* ACS-05
		 *
		 * Implement: An Aging/Ageing mechanism algorithm.
		 * See `doc/AGING.md`
		 */
	}

	public static void printStatistics() {
		/* ACS-06
		 *
		 * Implement: Print a pretty result table showing 
		 * each job finish time, turnaround time, and waiting time.
		 * Inspired from the assignment PDF file.
		 */

		/* ACS-07
		 *
		 * Implement: Print the average turnaround time, and
		 * the average waiting time of the scheduler, similar to the PDF file.
		 */
	}
};
