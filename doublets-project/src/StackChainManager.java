import java.util.EmptyStackException;
import java.util.Stack;

public class StackChainManager extends ChainManager {
	private Stack<Chain> s;

	public StackChainManager() {
		this.s = new Stack<>();
	}
	@Override
	public void add(Chain chain) {
		// TODO Auto-generated method stub
		this.s.push(chain);
	}

	@Override
	public Chain next() {
		// TODO Auto-generated method stub
		try {
			return this.s.pop();
		} catch (EmptyStackException e) {
			return null;
		}
	}

	@Override
	public boolean isEmpty() {
		// TODO Auto-generated method stub
		return this.s.isEmpty();
	}

}


