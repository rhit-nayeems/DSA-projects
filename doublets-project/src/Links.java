import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

public class Links implements LinksInterface {
	private HashMap<String, HashSet<String>> map;
	private HashSet<String> dictionary;

	public Links(String filename) throws FileNotFoundException {
		map = new HashMap<>();
		dictionary = new HashSet<>();
		Scanner scanner = new Scanner(new File(filename));

		// read all words into dictionary
		while (scanner.hasNext()) {
			String word = scanner.next().toLowerCase(); 
			dictionary.add(word);
		}
		scanner.close();

		// for each word create valid neighbors
		for (String word : dictionary) {
			map.put(word, generateNeighbors(word));
		}
	}
	// generate all valid 1 letter different neighbors for a word
	private HashSet<String> generateNeighbors(String word) {
		HashSet<String> neighbors = new HashSet<>();
		char[] chars = word.toCharArray();

		for (int i = 0; i < chars.length; i++) {
			char initial = chars[i];
			for (char c = 'a'; c <= 'z'; c++) {
				if (c != initial) {
					chars[i] = c;
					String candidate = new String(chars);
					if (dictionary.contains(candidate)) {
						neighbors.add(candidate);
					}
				}
			}
			chars[i] = initial;
		}
		return neighbors;
	}

	@Override
	public Set<String> getCandidates(String word) {
		if (!dictionary.contains(word.toLowerCase())) {
			return null; 
		}
		return map.get(word.toLowerCase());
	}

	@Override
	public boolean exists(String word) {
		return dictionary.contains(word.toLowerCase());
	}

	@Override
	public String toString() {
		return map.toString(); 
	}
}


