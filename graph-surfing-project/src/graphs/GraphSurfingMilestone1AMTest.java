package graphs;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;


/**
 * Milestone 1 Adjacency Matrix tests
 * 
 * 
 * @author Nate Chenette. Improved lazy iterator speed tests by Henry Nunns. Refactor by Randyn Tarnoff.
 * 
 */
@SuppressWarnings("static-access")
public class GraphSurfingMilestone1AMTest {

    private static GraphSurfingMilestone1TestCore Core;

	private static GraphSurfingMilestone1TestCore.Points m1points = new GraphSurfingMilestone1TestCore.Points(0);
	private static final int MAX_POINTS = 44;

	// MILESTONE 1
	// Implement the following methods first:
	// - the constructor taking a Set of data
	// - the addEdge method

	@Test
	public void testConstructorAndSize() {
		Graph<String> g = new AdjacencyMatrixGraph<String>(new HashSet<String>()); // create empty graph
		assertEquals(0, g.size());
		g = new AdjacencyMatrixGraph<String>(Core.getThreeVerticesToAdd()); // create graph with three vertices
		assertEquals(3, g.size());
		m1points.add(3*Core.m1weight);
	}
	
	@Test
	public void testAddEdge() {
		Graph<String> g = new AdjacencyMatrixGraph<String>(Core.getThreeVerticesToAdd()); // create graph with three vertices
		Core.helperTestAddEdge(g, m1points);
	}

    
	// The following tests will work once these features are implemented correctly:
	// - The constructor taking a Set of data
	// - The addEdge method
	
	@Test
	public void testHasEdge() {
		Core.helperTestHasEdge(Core.makeExampleAMGraph(), Core.makeExample2AMGraph(), m1points);
	}

	@Test
	public void testNumEdges() {
		Graph<String> g = Core.makeExampleAMGraph();
		assertEquals(8, g.numEdges());
		Graph<Integer> g2 = Core.makeExample2AMGraph();
		assertEquals(9, g2.numEdges());
		m1points.add(1.5*Core.m1weight);
	}
	
	@Test
	public void testInDegree() {
		Core.helperTestInDegree(Core.makeExampleAMGraph(), m1points);
	}

	@Test
	public void testOutDegree() {
		Core.helperTestOutDegree(Core.makeExampleAMGraph(), m1points);
	}

	@Test
	public void testHasVertex() {
		Core.helperTestHasVertex(Core.makeExampleAMGraph(), Core.makeExample2AMGraph(), m1points);
	}

	@Test
	public void testKeySet() {
		Core.helperTestKeySet(Core.makeExampleAMGraph(), Core.makeExample2AMGraph(), m1points);
	}
	
	@Test
	public void testRemoveEdge() {
		Core.helperTestRemoveEdge(Core.makeExampleAMGraph(), m1points);
	}

	@Test
	public void testSuccessorSet() {
		Core.helperTestSuccessorSet(Core.makeExampleAMGraph(), m1points);
	}

	@Test
	public void testPredecessorSet() {
		Core.helperTestPredecessorSet(Core.makeExampleAMGraph(), m1points);
	}

	@Test
	public void testSuccessorIterator() {
		Core.helperTestSuccessorIterator(Core.makeExampleAMGraph(), m1points);
	}

	@Test
	public void testPredecessorIterator() {
		Core.helperTestPredecessorIterator(Core.makeExampleAMGraph(), m1points);
	}

	@Test
	public void testSuccessorIteratorIsLazy() {
		assertTrue(Core.speedTestsOn);
		int numVertices = 10000;
		Set<Integer> keySet = new HashSet<Integer>();
		for (int i = 0; i < numVertices; i++) {
			keySet.add(i); // add 10000 vertices
		}
		Graph<Integer> g = new AdjacencyMatrixGraph<Integer>(keySet);
		for (int j = 0; j < numVertices; j++) {
			g.addEdge(0, j);  // add edges from 0 to all other vertices
		}
		// Run the speed test for iterator construction and first next()
		long startTime = System.currentTimeMillis();
		// Repeat the following 1000 times to make sure inefficiency is apparent
		for (int i = 0; i < 1000; i++) {
			Iterator<Integer> it = g.successorIterator(0);
			it.next();
		}
		long endTime = System.currentTimeMillis();
		long time = endTime - startTime;
		System.out.printf("AdjMatrix SuccessorIterator time for construction and first "
				+ "next:   %3d ms%n",time);
		assertTrue(time < 50); // testing indicated that no lazy iterator should ever
							   // take longer than 5 ms, while non-lazy could take hundreds
		m1points.add(1.0*Core.m1weight);
	}

	@Test
	public void testPredecessorIteratorIsLazy() {
		assertTrue(Core.speedTestsOn);
		int numVertices = 10000;
		Set<Integer> keySet = new HashSet<Integer>();
		for (int i = 0; i < numVertices; i++) {
			keySet.add(i); // add 10000 vertices
		}
		Graph<Integer> g = new AdjacencyMatrixGraph<Integer>(keySet);
		for (int j = 0; j < numVertices; j++) {
			g.addEdge(j, 0);  // add edges from all other vertices to 0
		}
		// Run the speed test for iterator construction and first next()
		long startTime = System.currentTimeMillis();
		// Repeat the following 1000 times to make sure inefficiency is apparent
		for (int i = 0; i < 1000; i++) {
			Iterator<Integer> it = g.predecessorIterator(0);
			it.next();
		}
		long endTime = System.currentTimeMillis();
		long time = endTime - startTime;
		System.out.printf("AdjMatrix PredecessorIterator time for construction and first "
				+ "next: %3d ms%n",time);
		assertTrue(time < 50); // testing indicated that no lazy iterator should ever
							   // take longer than 5 ms, while non-lazy could take hundreds
		m1points.add(1.0*Core.m1weight);
	}
	

	@AfterAll
	public static void printSummary() {
		System.out.print("\n ===============     ");
		System.out.print("Total AM M1 points: ");
		System.out.print(m1points + "/" + MAX_POINTS);
		System.out.println("       ===============");
	}
}
