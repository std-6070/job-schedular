import java.util.*;

public class ACSSimulator1 implements Scheduler {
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

	// a list of terminated processes
	public static LinkedList<Job> doneList = new LinkedList<>();

	// current running job
	public static Job currentJob = null;

	public static void main(String args[]) {
		/* ACS-01
		 *
		 * Fix: Allow Job() constructor to receive input.
		 * The input should be in the same order as Job() constructor
		 */
		Job j1 = new Job(1, 0, 4, 2);
		Job j2 = new Job(2, 1, 7, 3);
		Job j3 = new Job(3, 3, 2, 1);

		arrivalQueue.offer(j1);
		arrivalQueue.offer(j2);
		arrivalQueue.offer(j3);

		simulate();
		printStatistics();
	}
	
	@Override
	public static void simulate() {
		/* ACS-02
		 *
		 * Implement: Main loop scheduler. And print meaningful messages.
		 */
		
		int time = 0;

		// used for printing output
		boolean printJobName = true;

		// Total: 14 Space
		// 6 for time
		// space
		// 6 for Job ID
		// space
		// The rest for tier status
		System.out.printf("%-6s %-6s %s\n", "time", "job", "tier");

		while(!arrivalQueue.isEmpty() ||
			!readyQueue.isEmpty() ||
			!batchQueue.isEmpty() || currentJob != null) {
			
			while(!arrivalQueue.isEmpty() && arrivalQueue.peek().getArrivalTime() <= time) {
				readyQueue.offer(arrivalQueue.poll());
			}

			// usually this will be called only once when
			// the program gets here the first time.
			if(!readyQueue.isEmpty() && currentJob == null) {
				currentJob = readyQueue.poll();
			}
			
			System.out.printf("%-6d %-6s ", time, printJobName ? "J" + currentJob.getId() : "");
			printJobName = false;

			System.out.print("              ");
			System.out.print("Tier 1:[");

			if(readyQueue.isEmpty()) {
				System.out.print("Empty");
			} else {
				for(Job j : readyQueue) {
					System.out.printf("%s (rem: %d, pri: %d), ",
							"J" + j.getId(), j.getRemainingTime(), j.getPriority());
				}
			}

			System.out.print("]\n");

			if(batchQueue.isEmpty() && readyQueue.isEmpty()) {
				System.out.print("              ");
				System.out.print("Tier 2:[");
				System.out.print("Empty");
			} else if(!batchQueue.isEmpty()) {
				System.out.print("              ");
				System.out.print("Tier 2:[");
				for(Job j : batchQueue) {
					System.out.printf("%s (rem: %d, pri: %d), ",
							"J" + j.getId(), j.getRemainingTime(), j.getPriority());
				}
				System.out.print("]\n");
			}

			if(currentJob != null) {
				boolean running = currentJob.tick();
				if(!running) {
					currentJob.setFinishTime(time);
					doneList.add(currentJob);
					currentJob = null;

					printJobName = true;
				}
			}

			time++;
			if(time % Q == 0 || currentJob == null) {
				contextSwitch(time);

				// simulate context switch time
				time += CS;

				handleAging(time);
			}
		}
	}

	public static void contextSwitch(int time) {
		  Job previousJob = currentJob;
 
    if (previousJob != null && previousJob.isBatch()) {
        return;
    }
 
    if (previousJob != null) {
        previousJob.markAsBatch();
        batchQueue.offer(previousJob);
        currentJob = null;
    }

    
    if (!readyQueue.isEmpty()) {
        currentJob = readyQueue.poll();
    }
   
    else if (!batchQueue.isEmpty()) {
        currentJob = batchQueue.poll();
    }

    if (previousJob != null && currentJob != null) {
        System.out.println(
            "Context switch saves J" + previousJob.getId()
            + " and loads J" + currentJob.getId()
        );
    }
    else if (previousJob == null && currentJob != null) {
        System.out.println(
            "Context switch loads J" + currentJob.getId()
        );
    }
    else if (previousJob != null) {
        System.out.println(
            "Context switch saves J" + previousJob.getId()
            + " (CPU is now idle)"
        );
    }
	}

	// the aging mechanism tier 3
	// called by simulate()
	public static void handleAging(int time) {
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
