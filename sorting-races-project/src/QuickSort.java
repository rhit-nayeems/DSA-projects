public class QuickSort {

	private static final int INSERTION_SORT_THRESHOLD = 10;

	public static void quickSort(int[] array) {
		quickSort(array, 0, array.length - 1);
	}

	private static void quickSort(int[] array, int left, int right) {

		if (right - left < INSERTION_SORT_THRESHOLD) {
			insertionSort(array, left, right);
			return;
		}

		if (left < right) {
			int pivotIdx = median(array, left, right);
			swap(array, left, pivotIdx);

			int pivotFinalIndex = divide(array, left, right);
			quickSort(array, left, pivotFinalIndex - 1);
			quickSort(array, pivotFinalIndex + 1, right);
		}
	}

	private static int divide(int[] array, int left, int right) {
		int pivot = array[right];
		int i = left;

		for (int j = left; j < right; j++) {
			if (array[j] <= pivot) {
				swap(array, i, j);
				i++;
			}
		}
		swap(array, i, right);
		return i;
	}

	private static int median(int[] array, int left, int right) {
		int middle = left + (right - left) / 2;

		if (array[middle] < array[left]) {
			swap(array, left, middle);
		}
		if (array[right] < array[left]) {
			swap(array, left, right);
		}
		if (array[right] < array[middle]) {
			swap(array, middle, right);
		}

		return middle;
	}

	private static void swap(int[] array, int i, int j) {
		if (i != j) {
			int temp = array[i];
			array[i] = array[j];
			array[j] = temp;
		}
	}

	private static void insertionSort(int[] array, int left, int right) {
		for (int i = left + 1; i <= right; i++) {
			int current = array[i];
			int j = i;
			while (j > left && array[j - 1] > current) {
				array[j] = array[j - 1];
				j--;
			}
			array[j] = current;
		}
	}
}
