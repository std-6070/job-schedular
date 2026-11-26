import java.util.*;

public class ACS implements Scheduler {
	private int Q;
	private int CS;

	private PriorityQueue<Job> arrivalQueue = new PriorityQueue<>(
			Comparator.comparingInt(Job::getArrivalTime));

	private PriorityQueue<Job> readyQueue = new PriorityQueue<>(
			Comparator.comparingInt(Job::getPriority)
				.thenComparingInt(Job::getArrivalTime));

	private PriorityQueue<Job> batchQueue = new PriorityQueue<>(
			Comparator.comparingInt(Job::getPriority));

	private LinkedList<Job> doneList = new LinkedList<>();

	private Job currentJob = null;

	private final int AGING_INTERVAL = 4;
	private final Map<Job, Integer> lastDispatchTime = new HashMap<>();
	private final Map<Job, Integer> effectivePriority = new HashMap<>();

	public ACS(Job jobs[], int Q, int CS) {
		for(Job j : jobs)
			arrivalQueue.offer(j);
		this.Q = Q;
		this.CS = CS;
	}

	@Override
	public void simulate() {
		int time = 0;

		System.out.printf("%-6s %-6s %s\n", "time", "job", "tier");

		while(!arrivalQueue.isEmpty() ||
			!readyQueue.isEmpty() ||
			!batchQueue.isEmpty() || currentJob != null) {

			admitArrivals(time);

			if(!readyQueue.isEmpty() && currentJob == null) {
				currentJob = readyQueue.poll();
			}
			
			printStep(time);
			boolean running = currentJob != null && currentJob.tick();
			time++;
			if(currentJob != null && !running) {
				currentJob.setFinishTime(time);
				doneList.add(currentJob);
				currentJob = null;
			}

			if(time % Q == 0 || currentJob == null) {
				contextSwitch(time);
				time += CS;
				handleAging(time);
			}
		}
	}

	private void printStep(int time) {
		System.out.printf("%-6d %-6s ", time, currentJob);
		System.out.print("Tier 1:[");

		if(readyQueue.isEmpty()) {
			System.out.print("Empty");
		} else {
			for(Job j : readyQueue) {
				System.out.printf("%s (rem: %d, pri: %d), ",
						j, j.getRemainingTime(), j.getPriority());
			}
		}

		System.out.println("]");

		if(batchQueue.isEmpty() && readyQueue.isEmpty()) {
			System.out.print(" ".repeat(14));
			System.out.println("Tier 2:[Empty]");
		} else if(!batchQueue.isEmpty()) {
			System.out.print(" ".repeat(14));
			System.out.print("Tier 2:[");
			for(Job j : batchQueue) {
				System.out.printf("%s (rem: %d, pri: %d), ",
						j, j.getRemainingTime(), j.getPriority());
			}
			System.out.println("]");
		}
	}

	private void admitArrivals(int time) {
		while(!arrivalQueue.isEmpty() && arrivalQueue.peek().getArrivalTime() <= time) {
			readyQueue.offer(arrivalQueue.poll());
		}
	}

	private void contextSwitch(int time) {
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
			System.out.printf("Context switch saves %s and loads %s\n",
					previousJob, currentJob);
		}
		else if (previousJob == null && currentJob != null) {
			System.out.printf("Context switch loads %s\n", currentJob);
		}
		else if (previousJob != null) {
			System.out.printf("Context switch saves %s (CPU is now idle)", previousJob);
		}
	}

	private void handleAging(int time) {
		if (currentJob != null) {
			lastDispatchTime.put(currentJob, time);
		}

		for (Job job : batchQueue) {
			lastDispatchTime.putIfAbsent(job,
					Math.max(job.getArrivalTime(), time - Q - CS));
		}

		for (Job job : readyQueue) {
			updateEffectivePriority(job, time);
		}
		for (Job job : batchQueue) {
			updateEffectivePriority(job, time);
		}

		if (!readyQueue.isEmpty() && !batchQueue.isEmpty()) {
			int bestReadyPriority = readyQueue.stream()
					.mapToInt(job -> effectivePriority.getOrDefault(job, job.getPriority()))
					.min()
					.orElse(Integer.MAX_VALUE);
			List<Job> promotedJobs = new ArrayList<>();
			for (Job job : batchQueue) {
				if (effectivePriority.getOrDefault(job, job.getPriority()) <= bestReadyPriority) {
					promotedJobs.add(job);
				}
			}
			batchQueue.removeAll(promotedJobs);
			readyQueue.addAll(promotedJobs);
		}

		PriorityQueue<Job> agedReadyQueue = new PriorityQueue<>(
				Comparator.comparingInt((Job job) -> effectivePriority.getOrDefault(job, job.getPriority()))
						.thenComparingInt(Job::getArrivalTime));
		agedReadyQueue.addAll(readyQueue);
		readyQueue = agedReadyQueue;

		PriorityQueue<Job> agedBatchQueue = new PriorityQueue<>(
				Comparator.comparingInt((Job job) -> effectivePriority.getOrDefault(job, job.getPriority())));
		agedBatchQueue.addAll(batchQueue);
		batchQueue = agedBatchQueue;
	}

	private void updateEffectivePriority(Job job, int time) {
		int lastDispatch = lastDispatchTime.getOrDefault(job, job.getArrivalTime());
		int waitingTime = Math.max(0, time - lastDispatch);
		effectivePriority.put(job, job.getPriority() - waitingTime / AGING_INTERVAL);
	}

	@Override
	public void printStatistics() {
		if (doneList.isEmpty()) {
			System.out.println("No jobs completed.");
			return;
		}

		List<Job> sortedJobs = new ArrayList<>(doneList);
		sortedJobs.sort(Comparator.comparingInt(Job::getId));

		System.out.println();
		System.out.println("ACS Scheduler Statistics");
		System.out.printf("%-8s %10s %14s %12s\n", "Job", "Finish", "Turnaround", "Waiting");
		System.out.println("-----------------------------------------------");

		double totalTurnaround = 0;
		double totalWaiting = 0;
		for (Job job : sortedJobs) {
			int turnaround = job.getTurnaroundTime();
			int waiting = job.getWaitingTime();
			System.out.printf("%-8s %10d %14d %12d\n",
					job, job.getFinishTime(), turnaround, waiting);
			totalTurnaround += turnaround;
			totalWaiting += waiting;
		}

		int jobCount = sortedJobs.size();
		System.out.println("-----------------------------------------------");
		System.out.printf("%-8s %10s %14.2f %12.2f\n", "Average", "",
				totalTurnaround / jobCount, totalWaiting / jobCount);
	}

};
