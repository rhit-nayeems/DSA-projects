import java.util.LinkedList;
import java.util.NoSuchElementException;

public class QueueChainManager extends ChainManager {
	
	private LinkedList<Chain> ll;

	public QueueChainManager() {
		this.ll = new LinkedList<>();
	}


	@Override
	public void add(Chain chain) {
		// TODO Auto-generated method stub
		this.ll.add(chain);
	}

	@Override
	public Chain next() {
		// TODO Auto-generated method stub
		try {
			return this.ll.removeFirst();
		} catch (NoSuchElementException e) {
			return null;
		}
	}
	

	@Override
	public boolean isEmpty() {
		// TODO Auto-generated method stub
		return this.ll.isEmpty();
	}

}


