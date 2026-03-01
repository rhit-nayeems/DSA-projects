package graphs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;


/**
 * Milestone 1 Adjacency List tests
 * 
 * 
 * @author Nate Chenette. Improved lazy iterator speed tests by Henry Nunns. Refactor by Randyn Tarnoff.
 * 
 */
@SuppressWarnings("static-access")
public class GraphSurfingMilestone1ALTest {

    private static GraphSurfingMilestone1TestCore Core;

	private static GraphSurfingMilestone1TestCore.Points m1points = new GraphSurfingMilestone1TestCore.Points(0);
	private static final int MAX_POINTS = 44;

	// MILESTONE 1
	// Implement the following methods first:
	// - the constructor taking a Set of data
	// - the addEdge method

	@Test
	public void testConstructorAndSize() {
		Graph<String> g = new AdjacencyListGraph<String>(new HashSet<String>()); // create empty graph
		assertEquals(0, g.size());
		g = new AdjacencyListGraph<String>(Core.getThreeVerticesToAdd()); // create graph with three vertices
		assertEquals(3, g.size());
		m1points.add(3*Core.m1weight);
	}
	
	@Test
	public void testAddEdge() {
		Graph<String> g = new AdjacencyListGraph<String>(Core.getThreeVerticesToAdd()); // create graph with three vertices
		Core.helperTestAddEdge(g, m1points);
	}


	// The following tests will work once these features are implemented correctly:
	// - The constructor taking a Set of data
	// - The addEdge method

	@Test
	public void testHasEdge() {
		Core.helperTestHasEdge(Core.makeExampleALGraph(),Core.makeExample2ALGraph(), m1points);
	}

	@Test
	public void testNumEdges() {
		Graph<String> g = Core.makeExampleALGraph();
		assertEquals(8, g.numEdges());
		Graph<Integer> g2 = Core.makeExample2ALGraph();
		assertEquals(9, g2.numEdges());
		m1points.add(1.5*Core.m1weight);
	}
	
	@Test
	public void testInDegree() {
		Core.helperTestInDegree(Core.makeExampleALGraph(), m1points);
	}

	@Test
	public void testOutDegree() {
		Core.helperTestOutDegree(Core.makeExampleALGraph(), m1points);
	}

	@Test
	public void testHasVertex() {
		Core.helperTestHasVertex(Core.makeExampleALGraph(), Core.makeExample2ALGraph(), m1points);
	}

	@Test
	public void testKeySet() {
		Core.helperTestKeySet(Core.makeExampleALGraph(), Core.makeExample2ALGraph(), m1points);
	}
		
	@Test
	public void testRemoveEdge() {
		Core.helperTestRemoveEdge(Core.makeExampleALGraph(), m1points);
	}

	@Test
	public void testSuccessorSet() {
		Core.helperTestSuccessorSet(Core.makeExampleALGraph(), m1points);
	}

	@Test
	public void testPredecessorSet() {
		Core.helperTestPredecessorSet(Core.makeExampleALGraph(), m1points);
	}

	@Test
	public void testSuccessorIterator() {
		Core.helperTestSuccessorIterator(Core.makeExampleALGraph(), m1points);
	}

	@Test
	public void testPredecessorIterator() {
		Core.helperTestPredecessorIterator(Core.makeExampleALGraph(), m1points);
	}
	
	@Test
	public void testSuccessorIteratorIsLazy() {
		assertTrue(Core.speedTestsOn);
		int numVertices = 10000;
		Set<Integer> keySet = new HashSet<Integer>();
		for (int i = 0; i < numVertices; i++) {
			keySet.add(i); // add 10000 vertices
		}
		Graph<Integer> g = new AdjacencyListGraph<Integer>(keySet);
		for (int j = 0; j < numVertices; j++) {
			g.addEdge(0, j);  // add edges from 0 to all other vertices
		}
		
		// Run the speed test for iterator construction and first next()
		
		// check to make sure that the implementation is not extremely slow,
		// so that the more intensive test does not appear to freeze
		long startTime = System.currentTimeMillis();
		for (int i = 0; i < 100; i++) {
			Iterator<Integer> it = g.successorIterator(0);
			it.next();
		}
		long endTime = System.currentTimeMillis();
		
		assertTrue(endTime - startTime < 5);
			
		// run a much more intense test to ensure efficiency
		startTime = System.currentTimeMillis();
		for (int i = 0; i < 1000000; i++) {
			Iterator<Integer> it = g.successorIterator(0);
			it.next();
		}
		endTime = System.currentTimeMillis();
		long time = endTime - startTime;
		System.out.printf("AdjList   SuccessorIterator time for construction and first "
				+ "next:   %3d ms%n",time);
		assertTrue(time < 70); // testing indicated that no lazy iterator should  
							   // ever take much longer than 50 ms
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
		Graph<Integer> g = new AdjacencyListGraph<Integer>(keySet);
		for (int j = 0; j < numVertices; j++) {
			g.addEdge(0, j);  // add edges from 0 to all other vertices
		}
		
		// Run the speed test for iterator construction and first next()
		
		// check to make sure that the implementation is not extremely slow,
		// so that the more intensive test does not appear to freeze
		long startTime = System.currentTimeMillis();
		for (int i = 0; i < 100; i++) {
			Iterator<Integer> it = g.predecessorIterator(0);
			it.next();
		}
		long endTime = System.currentTimeMillis();
		
		assertTrue(endTime - startTime < 5);
			
		// run a much more intense test to ensure efficiency
		startTime = System.currentTimeMillis();
		for (int i = 0; i < 1000000; i++) {
			Iterator<Integer> it = g.predecessorIterator(0);
			it.next();
		}
		endTime = System.currentTimeMillis();
		long time = endTime - startTime;
		System.out.printf("AdjList   PredecessorIterator time for construction and first "
				+ "next: %3d ms%n",time);
		assertTrue(time < 70); // testing indicated that no lazy iterator should  
							   // ever take much longer than 50 ms
		m1points.add(1.0*Core.m1weight);
	}
	

	@AfterAll
	public static void printSummary() {
		System.out.print("\n ===============     ");
		System.out.print("Total AL M1 points: ");
		System.out.print(m1points + "/" + MAX_POINTS);
		System.out.println("       ===============");
	}
}
