import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;


/**
 * This program runs various sorts and gathers timing information on them.
 *
 * @author <<YOUR NAMES HERE>> Created May 7, 2013.
 */
public class SortRunner {
	private static Random rand = new Random(17); // uses a fixed seed for debugging. Remove the parameter later.

	/**
	 * Starts here.
	 *
	 * @param args
	 */
	public static void main(String[] args) {
		// array size must be an int. You will need to use something much larger
		int size = 1000000;

		// Each integer will have the range from [0, maxValue). If this is significantly
		// higher than size, you
		// will have small likelihood of getting duplicates.
		int maxValue = Integer.MAX_VALUE;

		// Test 1: Array of random values.
		int[] randomIntArray = getRandomIntArray(size, maxValue);
		runAllSortsForOneArray(randomIntArray);

		// TODO: Tests 2-4
		// Generate the three other types of arrays (shuffled, almost sorted, almost
		// reverse sorted)
		// and run the sorts on those as well.
		// 2. Random order, no duplicates

		int[] uniqueArray = getUniqueElementArray(size);
		runAllSortsForOneArray(uniqueArray);

		// 3. Almost sorted
		int[] almostSorted = getUniqueElementArray(size);
		Arrays.sort(almostSorted);
		swapRandomPairs(almostSorted, (int) (0.01 * size));
		runAllSortsForOneArray(almostSorted);

		// 4. Almost sorted, reversed
		int[] reversedSorted = almostSorted.clone();
		reverseInPlace(reversedSorted);
		runAllSortsForOneArray(reversedSorted);
	}

	/**
	 * 
	 * Runs all the specified sorts on the given array and outputs timing results on
	 * each.
	 *
	 * @param array
	 */
	private static void runAllSortsForOneArray(int[] array) {
		long startTime, elapsedTime;
		boolean isSorted = false;

		// TODO: Read this.
		// We prepare the arrays. This can take as long as needed to shuffle items,
		// convert
		// back and forth from ints to Integers and vice-versa, since you aren't timing
		// this
		// part. You are just timing the sort itself.

		int[] sortedIntsUsingDefaultSort = array.clone();
		Integer[] sortedIntegersUsingDefaultSort = copyToIntegerArray(array);
		Integer[] sortedIntegersUsingHeapSort = sortedIntegersUsingDefaultSort.clone();
		Integer[] sortedIntegersUsingTreeSort = sortedIntegersUsingDefaultSort.clone();
		int[] sortedIntsUsingQuickSort = array.clone();

		int size = array.length;

		// What is the default sort for ints? Read the javadoc.
		startTime = System.currentTimeMillis();
		Arrays.sort(sortedIntsUsingDefaultSort);
		elapsedTime = (System.currentTimeMillis() - startTime);
		isSorted = verifySort(sortedIntsUsingDefaultSort);
		displayResults("int", "the default sort", elapsedTime, size, isSorted);

		// What is the default sort for Integers (which are objects that wrap ints)?
		startTime = System.currentTimeMillis();
		Arrays.sort(sortedIntegersUsingDefaultSort);
		elapsedTime = (System.currentTimeMillis() - startTime);
		isSorted = verifySort(sortedIntegersUsingDefaultSort);
		displayResults("Integer", "the default sort", elapsedTime, size, isSorted);

		// Sort using the following methods, and time and verify each like done above.
		// TODO: a simple sort that uses a TreeSet but handles a few duplicates
		// gracefully.
		startTime = System.nanoTime();
		bstSort(sortedIntegersUsingTreeSort);
		elapsedTime = (System.nanoTime() - startTime) / 1_000_000;
		isSorted = verifySort(sortedIntegersUsingTreeSort);
		displayResults("Integer", "BST Sort", elapsedTime, size, isSorted);
		// TODO: your implementation of quick sort. I suggest putting this in a static
		// method in a Quicksort class.
		startTime = System.nanoTime();
		QuickSort.quickSort(sortedIntsUsingQuickSort);
		elapsedTime = (System.nanoTime() - startTime) / 1_000_000;
		isSorted = verifySort(sortedIntsUsingQuickSort);
		displayResults("int", "Custom Quicksort", elapsedTime, size, isSorted);

		// TODO: your BinaryHeap sort. You can put this sort in a static method in
		// another class.
		startTime = System.nanoTime();
		BinaryHeap.sort(sortedIntegersUsingHeapSort, Integer.class);
		elapsedTime = (System.nanoTime() - startTime) / 1_000_000;
		isSorted = verifySort(sortedIntegersUsingHeapSort);
		displayResults("Integer", "Heapsort", elapsedTime, size, isSorted);

	}

	private static void displayResults(String typeName, String sortName, long elapsedTime, int size, boolean isSorted) {
		if (isSorted) {
			System.out.printf("Sorted %.1e %ss using %s in %d milliseconds\n", (double) size, typeName, sortName,
					elapsedTime);
		} else {
			System.out.println("ARRAY NOT SORTED");
		}
	}

	/**
	 * Checks in O(n) time if this array is sorted.
	 *
	 * @param a An array to check to see if it is sorted.
	 */
	private static boolean verifySort(int[] a) {
		// TODO: implement this.
		for (int i = 0; i < a.length - 1; i++) {
			if (a[i+1] < a[i]) { 
				return false; 
			}
		}
		return true;
	}

	/**
	 * Checks in O(n) time if this array is sorted.
	 *
	 * @param a An array to check to see if it is sorted.
	 */
	private static boolean verifySort(Integer[] a) {
		// TODO: implement this.
		for (int i = 0; i < a.length - 1; i++) {
	        if (a[i].compareTo(a[i+1]) > 0) { 
	        	return false; 
	        	}
	    }
	    return true;
	}

	/**
	 * Copies from an int array to an Integer array.
	 *
	 * @param randomIntArray
	 * @return A clone of the primitive int array, but with Integer objects.
	 */
	private static Integer[] copyToIntegerArray(int[] ints) {
		Integer[] integers = new Integer[ints.length];
		for (int i = 0; i < ints.length; i++) {
			integers[i] = ints[i];
		}
		return integers;
	}

	/**
	 * Creates and returns an array of random ints of the given size.
	 *
	 * @return An array of random ints.
	 */
	private static int[] getRandomIntArray(int size, int maxValue) {
		int[] a = new int[size];
		for (int i = 0; i < size; i++) {
			a[i] = rand.nextInt(maxValue);
		}
		return a;
	}

	/**
	 * Creates a shuffled random array.
	 *
	 * @param size
	 * @return An array of the ints from 0 to size-1, all shuffled
	 */
	private static int[] getUniqueElementArray(int size) {
		// TODO: implement and call this method.
		ArrayList<Integer> a = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			a.add(i);
		}
		Collections.shuffle(a);
		int[] array = new int[a.size()];
		for (int i = 0; i < a.size(); i++) {
			array[i] = a.get(i);
		}
		return array;
	}
	

	public static void bstSort(Integer[] array) {
	    TreeMap<Integer, Integer> map = new TreeMap<>();

	    
	    for (int val : array) {
	        map.put(val, map.getOrDefault(val, 0) + 1);
	    }

	  
	    int index = 0;
	    for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
	        int key = entry.getKey();
	        int count = entry.getValue();
	        for (int i = 0; i < count; i++) {
	            array[index++] = key;
	        }
	    }
	}
	public static void swapRandomPairs(int[] data, int swapCount) {
		Random r = new Random();
		for (int i = 0; i < swapCount; i++) {
			int i1 = r.nextInt(data.length);
			int i2 = r.nextInt(data.length);
			int temp = data[i1];
			data[i1] = data[i2];
			data[i2] = temp;
		}
	}

	public static void reverseInPlace(int[] array) {
		int i = 0, j = array.length - 1;
		while (i < j) {
			int temp = array[i];
			array[i] = array[j];
			array[j] = temp;
			i++;
			j--;
		}
	}

}
