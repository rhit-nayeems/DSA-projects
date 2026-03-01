package graphs;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

/**
 * Complete test cases for Milestone 2
 * 
 * 
 * @author Nate Chenette. Refactor by Randyn Tarnoff.
 * 
 */
@SuppressWarnings("static-access")
public class GraphSurfingMilestone2AMTest {

    private static GraphSurfingMilestone2TestCore Core;

	private static GraphSurfingMilestone2TestCore.Points m2points = new GraphSurfingMilestone2TestCore.Points(0);
	private static final int MAX_POINTS = 20;
    

	@Test
	public void testAMStronglyConnectedComponentExampleGraphs() {
		Core.helperTestStronglyConnectedComponentExampleGraphs(Core.makeExampleAMGraph(), Core.makeExample2AMGraph(), m2points);
	}

	@Test
	public void testAMShortestPathExampleGraphs() {
		Core.helperTestShortestPathExampleGraphs(Core.makeExampleAMGraph(), Core.makeExample2AMGraph(), m2points);
	}


	@AfterAll
	public static void printSummary() {
		System.out.print("\n ===============     ");
		System.out.print("Total AM M2 points: ");
		System.out.print(m2points + "/" + MAX_POINTS);
		System.out.println("       ===============");
	}
}