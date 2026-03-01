import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

public class PQPerformanceTest {
	private static LinksInterface testGraph;
	Doublets doublets;
	private static double sPoints = 0;

	@BeforeAll
	public static void setUpBeforeClass() throws Exception {
		testGraph = new Links("../DoubletsData/english.cleaned.all.35.txt");
	}

	@BeforeEach
	public void setUp() throws Exception {
		doublets = new Doublets(testGraph);
	}

	@Test
	public void PriorityQueueTests() {
		comparePriorityQueueAndQueueResult("bear", "head", 3);
		sPoints += 4;
		comparePriorityQueueAndQueueResult("boat", "ship", 6);
		sPoints += 4;
		comparePriorityQueueAndQueueResult("snowy", "flake", 8);
		sPoints += 4;
		comparePriorityQueueAndQueueResult("iced", "warm", 10);
		sPoints += 4;
		comparePriorityQueueAndQueueResult("slow", "fast", 7);
		sPoints += 4;
	}

	private void comparePriorityQueueAndQueueResult(String start, String end, int minLength) {
		ChainManager queueManager = new QueueChainManager();
		Long beforeTime = System.currentTimeMillis();
		Chain queueChain = doublets.findChain(start, end, queueManager);
		Long afterTime = System.currentTimeMillis();
		Long totalTime = afterTime - beforeTime;
		assertTrue(totalTime < 25000, "Your QueueChainManager is taking too much time for this test to be meaningful.");
		assertNotNull(queueChain);
		assertEquals(minLength, queueChain.length());
		assertChain(start, end, queueChain);

		ChainManager priorityQueueManager = new PriorityQueueChainManager(end);
		Chain priorityQueueChain = doublets.findChain(start, end, priorityQueueManager);
		assertChain(start, end, priorityQueueChain);

		assertEquals(minLength, priorityQueueChain.length(), "Priority Queue's chain should also be the shortest");
		assertTrue(priorityQueueManager.getNumberOfNexts() <= queueManager.getNumberOfNexts(),
				"Priority queue should perform better than Queue: NumberOfNexts()");
		assertTrue(priorityQueueManager.maxSize() <= queueManager.maxSize(),
				"Priority queue should perform better than Queue: maxSize()");
	}

	// You may find it helpful to remove the Timeout while debugging.
	@Timeout(value=1000, unit=TimeUnit.MILLISECONDS)
	@Test
	public void NoPathTest() {
		assertNoResult("awake", "sleep");
		assertNoResult("angry", "happy");
		sPoints += 3;

	}

	private void assertNoResult(String start, String end) {
		ChainManager manager = new QueueChainManager();
		Chain chain = doublets.findChain(start, end, manager);
		assertNull(chain);

		manager = new StackChainManager();
		chain = doublets.findChain(start, end, manager);
		assertNull(chain);

		manager = new PriorityQueueChainManager(end);
		chain = doublets.findChain(start, end, manager);
		assertNull(chain);
	}

	private void assertChain(String start, String end, Chain chain) {
		Iterator<String> itr = chain.iterator();
		String pre = itr.next(), next;
		assertEquals(start, pre);
		while (itr.hasNext()) {
			next = itr.next();
			if (!assertDiffByOne(pre, next))
				fail(pre + " and " + next + " diff more than one character");
			pre = next;
		}
		assertEquals(end, pre);
	}

	private boolean assertDiffByOne(String pre, String next) {
		assertEquals(pre.length(), next.length());
		boolean x = false;
		for (int i = 0; i < pre.length(); i++) {
			if (pre.charAt(i) != next.charAt(i)) {
				if (x) {
					return false;
				} else {
					x = true;
				}
			}
		}
		return x;
	}
	
	@AfterAll
	public static void printScore() {
		System.out.printf("Dict35 tests (includes PriQ) %.0f/23\n", sPoints);
	}
}
