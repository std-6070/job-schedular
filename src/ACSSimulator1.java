public class ACSSimulator1 {
	public static void main(String args[]) {
		Job jobs[] = {
			new Job(1, 0, 4, 2),
			new Job(2, 1, 7, 3),
			new Job(3, 3, 2, 1),
		};

		Scheduler scheduler = new ACS(jobs, 3, 0);
		scheduler.simulate();
		scheduler.printStatistics();
	}
};
