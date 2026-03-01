import java.io.FileNotFoundException;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

/**
 * @author Haoyuan Fan
 */
public class Doublets {
	private LinksInterface links;
	
	public Doublets(LinksInterface links) {
		this.links = links;
	}

	public static void main(String[] args) throws FileNotFoundException {
		Links links = new Links("../DoubletsData/english.cleaned.all.35.txt");
		Doublets doublets = new Doublets(links);
		Scanner scanner = new Scanner(System.in);
	
		System.out.println("Doublets!");
		while (true) {

			System.out.print("Enter starting word: ");
			String start = scanner.nextLine();
			System.out.print("Enter ending word: ");
			String end = scanner.nextLine();
	
			if (!links.exists(start) || !links.exists(end)) {
				System.out.println("Invalid words. Please try again.");
				continue;
			}
	
			//System.out.print("Enter chain manager (s: stack, q: queue, p: priority, x: exit): ");
			System.out.print("Enter chain manager (s: stack, q: queue, x: exit): ");
			String choice = scanner.nextLine().trim();
			ChainManager manager;
			switch (choice) {
				case "s": manager = new StackChainManager(); break;
				case "q": manager = new QueueChainManager(); break;
				//case "p": manager = new PriorityQueueChainManager(end); break;
				case "x": System.out.println("Goodbye!"); return;
				default: System.out.println("Invalid choice."); continue;
			}
	
			Chain solution = doublets.findChain(start, end, manager);
			if (solution != null) {
				System.out.println("Solution: " + solution);
				System.out.println("Solution Length: " + solution.length());
			} else {
				System.out.println("No chain found.");
			}
		}
	}
	public Chain findChain(String start, String end, ChainManager manager) {
		if (start.length() != end.length()) {
			return null;
		}
	
		Set<String> visited = new HashSet<>();
		visited.add(start); 
	
		Chain init = new Chain().addLast(start);
		manager.add(init);
	
		while (!manager.isEmpty()) { 
			Chain chain = manager.next();
	
			String lastWord = chain.getLast();
			if (lastWord.equals(end)) {
				return chain;
			}
	
			Set<String> candidates = links.getCandidates(lastWord);
			if (candidates == null) {
				continue;
			}
	
			for (String candidate : candidates) {
				if (!visited.contains(candidate)) {
					visited.add(candidate);
	
					if (candidate.equals(end)) {
						return chain.addLast(candidate);
					}
	
					if (!chain.contains(candidate)) {
						Chain newChain = chain.addLast(candidate);
						manager.add(newChain);
					}
				}
			}
		}
		return null; 
	}

}

