package editortrees;

import java.util.ArrayList;

/**
 * A node in a height-balanced binary tree with rank. Except for the NULL_NODE,
 * one node cannot belong to two different trees.
 * 
 * @author Haoyuan Fan, Sk Nayeem
 */
public class Node {

	enum Code {
		SAME, LEFT, RIGHT;

		// Used in the displayer and debug string
		public String toString() {
			switch (this) {
			case LEFT:
				return "/";
			case SAME:
				return "=";
			case RIGHT:
				return "\\";
			default:
				throw new IllegalStateException();
			}
		}
		
	}

	// The fields would normally be private, but for the purposes of this class,
	// we want to be able to test the results of the algorithms in addition to the
	// "publicly visible" effects

	char data;
	Node left, right; // subtrees
	int rank; // inorder position of this node within its own subtree.
	Code balance;

	DisplayableNodeWrapper displayableNodeWrapper;

	// Feel free to add other fields that you find useful.
	// You probably want a NULL_NODE, but you can comment it out if you decide
	// otherwise.
	// The NULL_NODE uses the "null character", \0, as it's data and null children,
	// but they could be anything since you shouldn't ever actually refer to them in
	// your code.
	static final Node NULL_NODE = new Node();
	// Node parent; You may want parent, but think twice: keeping it up-to-date
	// takes effort too, maybe more than it's worth.
	private Node() {
		this.data = '\0';
		this.left = this.right = this;   
		this.balance = Code.SAME;
		this.rank = -1;
		this.displayableNodeWrapper = null;
	}

	public Node(char data, Node left, Node right) {
		this.data = data;
		this.left  = (left  == null)  ? NULL_NODE : left;
		this.right = (right == null)  ? NULL_NODE : right;
		this.rank = 0;
	
		this.balance = Code.SAME;               
		this.displayableNodeWrapper = new DisplayableNodeWrapper(this);
	}
	

	public Node(char data) {
		// Make a leaf
		this(data, NULL_NODE, NULL_NODE);
	}

	// Provided to you to enable testing, please don't change.
	int slowHeight() {
		if (this == NULL_NODE) {
			return -1;
		}
		return Math.max(left.slowHeight(), right.slowHeight()) + 1;
	}

	// Provided to you to enable testing, please don't change.
	public int slowSize() {
		if (this == NULL_NODE) {
			return 0;
		}
		return left.slowSize() + right.slowSize() + 1;
	}
	public class RankContainer {
		int numNodes;
		boolean match;

		public RankContainer(int numNodes, boolean match) {
			this.numNodes = numNodes;
			this.match = match;
		}
	}
	public RankContainer ranksMatchLeftSubtreeSize() {
		// TODO Auto-generated method stub
		if (this == NULL_NODE) {
			return new RankContainer(0, true);
		}
		
		boolean matching;
		RankContainer lh = left.ranksMatchLeftSubtreeSize();
		RankContainer rh = right.ranksMatchLeftSubtreeSize();
		int numNodes = lh.numNodes + rh.numNodes + 1;
	
	
		if (lh.match == true  && lh.numNodes == rank && rh.match == true) {
			matching = true;
		} else {
			matching = false;
		}
		return new RankContainer(numNodes, matching);
	}

	public boolean hasLeft() {
		return this.left != NULL_NODE;
	}

	public boolean hasRight() {
		return this.right != NULL_NODE;
	}

	public boolean hasParent() {
		return false;
	}

	public Node getParent() {
		return NULL_NODE;
	}

	
	public void toDebugString(StringBuilder sb) {
		// TODO Auto-generated method stub
		if (this == NULL_NODE) {
			return;
		}
		sb.append(this.data).append(this.rank);
		if (balance == Code.LEFT) {
			sb.append('/');
		} else if (balance == Code.RIGHT) {
			sb.append('\\');
		} else {
			sb.append('=');
		}
		sb.append(", ");
		left.toDebugString(sb);
		right.toDebugString(sb);
	}

	public BC checkBalance() {
		// TODO Auto-generated method stub
		if (this == NULL_NODE) {
			return new BC(0, true);
		}
		boolean balanced;
		BC lc = left.checkBalance();
		BC rc = right.checkBalance();
		int height = Math.max(lc.height, rc.height) + 1;
		int tilt = lc.height - rc.height;
		
		if (lc.balanced && rc.balanced && Math.abs(tilt) <= 1) {
			if (balance == Code.RIGHT && tilt != -1) {
				balanced = false;
			} else if (balance == Code.SAME && tilt != 0) {
				balanced = false;
			} else if (balance == Code.LEFT && tilt != 1) {
				balanced = false;
			} else {
				balanced = true;
			}
		} else {
			balanced = false;
		}
		return new BC(height, balanced);
	}
	public class BC {
		int height;
		boolean balanced;

		public BC (int height, boolean balanced) {
			this.height = height;
			this.balanced = balanced;
		}
	}
	public int fastHeight() {
		// TODO Auto-generated method stub
		if (this == NULL_NODE) {
			return 0;
		} else if (balance == Code.RIGHT) {
			return right.fastHeight() + 1;
		} else {
			return left.fastHeight() + 1;
		}
	}


	public Node addAtPosition(char ch, int pos, TreeContainer container) {
		// If current node is null, create a new leaf node
		if (this == NULL_NODE) {
			return new Node(ch);
		}

		// Insertion goes to the right if position is greater than current rank
		if (pos > this.rank) {
			// Recur into right subtree, adjust position for nodes skipped
			this.right = this.right.addAtPosition(ch, pos - this.rank - 1, container);

			// After insertion, if rebalancing is needed, update balance and rotate
			if (container.rebalanceNeeded) {
				switch (this.balance) {
					case SAME:
						// Now right subtree is heavier
						this.balance = Code.RIGHT;
						break;
					case LEFT:
						// Heights become equal again
						this.balance = Code.SAME;
						container.rebalanceNeeded = false;
						break;
					case RIGHT:
						// Need to rotate
						if (container.rotateNeeded) {
							container.rebalanceNeeded = false;
							container.rotateNeeded = false;
							// Single or double left rotation based on child's balance
							if (this.right.balance == Code.RIGHT) {
								container.rotationCount++;
								return singleLeftRotation(this);
							} else if (this.right.balance == Code.LEFT) {
								// Determine type of double rotation
								if (this.right.left.balance == Code.LEFT) {
									container.tempDoubleRotation = 0;
								} else if (this.right.left.balance == Code.RIGHT) {
									container.tempDoubleRotation = 1;
								}
								container.rotationCount += 2;
								return doubleLeftRotation(this, container);
							}
						}
						break;
				}
			}

		} else { // Insertion goes to the left or at this node
			// Increase rank because new node will be in left subtree
			this.rank++;
			// Recur into left subtree
			this.left = this.left.addAtPosition(ch, pos, container);

			// Handle rebalancing after left insertion
			if (container.rebalanceNeeded) {
				switch (this.balance) {
					case SAME:
						// Left subtree is now heavier
						this.balance = Code.LEFT;
						break;
					case RIGHT:
						// Heights become equal again
						this.balance = Code.SAME;
						container.rebalanceNeeded = false;
						break;
					case LEFT:
						// Need to rotate
						if (container.rotateNeeded) {
							container.rebalanceNeeded = false;
							container.rotateNeeded = false;
							// Single or double right rotation based on child's balance
							if (this.left.balance == Code.LEFT) {
								container.rotationCount++;
								return singleRightRotation(this);
							} else if (this.left.balance == Code.RIGHT) {
								// Determine type of double rotation
								if (this.left.right.balance == Code.RIGHT) {
									container.tempDoubleRotation = 0;
								} else if (this.left.right.balance == Code.LEFT) {
									container.tempDoubleRotation = 1;
								}
								container.rotationCount += 2;
								return doubleRightRotation(this, container);
							}
						}
						break;
				}
			}
		}

		// Return updated subtree root
		return this;
	}
	
	
	public Node singleLeftRotation(Node node) {
		Node newRoot = node.right;
		node.right = newRoot.left;
		newRoot.left = node;
		
		newRoot.balance = Code.SAME;
		newRoot.left.balance = Code.SAME;
	    
		newRoot.rank += (node.rank + 1);
		
		return newRoot;
	}
	
	public Node doubleLeftRotation(Node node, TreeContainer container) {
		node.right = singleRightRotation(node.right);
		node = singleLeftRotation(node);
		if(container.tempDoubleRotation == 0)
			node.right.balance = Code.RIGHT;
		else if(container.tempDoubleRotation == 1)
			node.left.balance = Code.LEFT;
		return node;
	}

	public Node singleRightRotation(Node node) {
		Node newRoot = node.left;
		node.left = newRoot.right;
		newRoot.right = node;
		
	    newRoot.balance = Code.SAME;
	    newRoot.right.balance = Code.SAME;
	 
		newRoot.right.rank -= (newRoot.rank + 1);
	
		return newRoot;
	}
	
	public Node doubleRightRotation(Node node, TreeContainer container) {
		node.left = singleLeftRotation(node.left);
		node = singleRightRotation(node);

		if(container.tempDoubleRotation == 0)
			node.left.balance = Code.LEFT;
		else if(container.tempDoubleRotation == 1)
			node.right.balance = Code.RIGHT;
		return node;
	}

	public Node Str(String s, int start, int end) {
		if (start > end) {
			return Node.NULL_NODE;
		}

		int mid = (start + end) / 2;
		Node node = new Node(s.charAt(mid));

		node.left = Str(s, start, mid - 1);
		node.right = Str(s, mid + 1, end);

		node.rank = node.left == NULL_NODE ? 0 : node.left.slowSize();

		if (node.left.slowHeight() > node.right.slowHeight()) {
			node.balance = Code.LEFT;
		} else if (node.left.slowHeight() < node.right.slowHeight()) {
			node.balance = Code.RIGHT;
		} else {
			node.balance = Code.SAME;
		}

		return node;
	}
	public void preOrderTraversalWithRanks(StringBuilder sb) {
		if (this == Node.NULL_NODE) {
			return;
		}
		int leftSize = (this.left != Node.NULL_NODE) ? this.left.slowSize() : 0;
		sb.append(this.data).append(leftSize).append(", ");
		this.left.preOrderTraversalWithRanks( sb);
		this.right.preOrderTraversalWithRanks(sb);
	}
	public char getAtPosition(int pos) {
		int leftSize = this.rank;

		if (pos < leftSize) {
			return this.left.getAtPosition(pos);
		} else if (pos == leftSize) {
			return this.data;
		} else {
			return this.right.getAtPosition(pos - leftSize - 1);
		}
	}
	public int buildString(int pos, int length, StringBuilder sb) {
		if (this == Node.NULL_NODE || length == 0) {
			return length;
		}
		int leftSize = this.rank;

		if (pos < leftSize) {
			length = this.left.buildString(pos, length, sb);
			pos = 0; 
		} else {
			pos -= leftSize;
		}
		if (pos == 0 && length > 0) {
			sb.append(this.data);
			length--;
		}
		pos--;

		if (length > 0) {
			length = this.right.buildString(pos, length, sb);
		}

		return length;
	}
	public Node deleteAtPosition(int pos, CharWrapper deletedChar, TreeContainer container) {
	    if (this == NULL_NODE) {
	        return NULL_NODE;
	    }

	    if (pos < this.rank) {
	  
	        this.left = this.left.deleteAtPosition(pos, deletedChar, container);
	        this.rank--;
	        
	    
	        if (container.rebalanceNeeded) {
	            return rebalanceAfterLeftDeletion(container);
	        }
	    } else if (pos > this.rank) {
	      
	        this.right = this.right.deleteAtPosition(pos - this.rank - 1, deletedChar, container);
	        
	        if (container.rebalanceNeeded) {
	            return rebalanceAfterRightDeletion(container);
	        }
	    } else {
	       
	        deletedChar.value = this.data;
	        
	        // Handle different cases
	        if (this.left == NULL_NODE && this.right == NULL_NODE) {
	        
	            container.rebalanceNeeded = true;
	            return NULL_NODE;
	        } else if (this.left == NULL_NODE) {
	       
	            container.rebalanceNeeded = true;
	            return this.right;
	        } else if (this.right == NULL_NODE) {
	      
	            container.rebalanceNeeded = true;
	            return this.left;
	        } else {
	    
	            SuccessorWrapper successor = new SuccessorWrapper();
	            this.right = this.right.deleteSuccessor(successor, container);
	            this.data = successor.value;
	            
	       
	            if (container.rebalanceNeeded) {
	                return rebalanceAfterRightDeletion(container);
	            }
	        }
	    }
	    
	    return this;
	}

	private Node rebalanceAfterLeftDeletion(TreeContainer container) {
		 if (this.balance == Code.LEFT) {
		        this.balance = Code.SAME;
		        container.rebalanceNeeded = true;
		    } else if (this.balance == Code.SAME) {
		        this.balance = Code.RIGHT;
		        container.rebalanceNeeded = false;
		    } else if (this.balance == Code.RIGHT) {
				Code childBal = this.right.balance; 

		        if (this.right.balance == Code.LEFT) {
					Code grandBal = this.right.left.balance; 
		            container.rotationCount += 2;
		            Node newRoot = doubleLeftRotation(this, container);
		            switch (grandBal) {
						case LEFT:
							newRoot.balance = Code.SAME;
							newRoot.left.balance = Code.SAME;
							newRoot.right.balance = Code.RIGHT;
							break;
						case RIGHT:
							newRoot.balance = Code.SAME;
							newRoot.left.balance = Code.LEFT;
							newRoot.right.balance = Code.SAME;
							break;
						default: // SAME
							newRoot.balance = Code.SAME;
							newRoot.left.balance = Code.SAME;
							newRoot.right.balance = Code.SAME;
							break;
					}
		            container.rebalanceNeeded = true;
		            return newRoot;
		        } else {
		            container.rotationCount++;
		            Node newRoot = singleLeftRotation(this);
		            if (childBal == Code.SAME) {
		                newRoot.balance = Code.LEFT;
		                this.balance = Code.RIGHT;
		                container.rebalanceNeeded = false;
		            } else {
		                newRoot.balance = Code.SAME;
		                this.balance = Code.SAME;
		                container.rebalanceNeeded = true;
		            }
		            return newRoot;
		        }
		    }
		    return this;
	}

	private Node rebalanceAfterRightDeletion(TreeContainer container) {
		 if (this.balance == Code.RIGHT) {
		        this.balance = Code.SAME;
		        container.rebalanceNeeded = true;
		    } else if (this.balance == Code.SAME) {
		        this.balance = Code.LEFT;
		        container.rebalanceNeeded = false;
		    } else if (this.balance == Code.LEFT) {
				Code childBal = this.left.balance; 
		        if (this.left.balance == Code.RIGHT) {
					Code grandBal = this.left.right.balance;
		            container.rotationCount += 2;
		            Node newRoot = doubleRightRotation(this, container);
					switch (grandBal) {
						case RIGHT:
							newRoot.balance = Code.SAME;
							newRoot.left.balance = Code.LEFT;
							newRoot.right.balance = Code.SAME;
							break;
						case LEFT:
							newRoot.balance = Code.SAME;
							newRoot.left.balance = Code.SAME;
							newRoot.right.balance = Code.RIGHT;
							break;
						default: // SAME
							newRoot.balance = Code.SAME;
							newRoot.left.balance = Code.SAME;
							newRoot.right.balance = Code.SAME;
							break;
					}
		            container.rebalanceNeeded = true;
		            return newRoot;
		        } else {
		            container.rotationCount++;
		            Node newRoot = singleRightRotation(this);
		            if (childBal == Code.SAME) {
		                newRoot.balance = Code.RIGHT;
		                this.balance = Code.LEFT;
		                container.rebalanceNeeded = false;
		            } else {// childBal == LEFT
		                newRoot.balance = Code.SAME;
		                this.balance = Code.SAME;
		                container.rebalanceNeeded = true;
		            }
		            return newRoot;
		        }
		    }
		    return this;
	}

	private Node deleteSuccessor(SuccessorWrapper successor, TreeContainer container) {
	    if (this.left == NULL_NODE) {
	  
	        successor.value = this.data;
	        container.rebalanceNeeded = true;
	        return this.right;
	    } else {
	
	        this.left = this.left.deleteSuccessor(successor, container);
	        this.rank--;
	        

	        if (container.rebalanceNeeded) {
	            return rebalanceAfterLeftDeletion(container);
	        }
	        return this;
	    }
	}

	public static class SuccessorWrapper {
	    char value;
	}
	public static class CharWrapper {
	    char value;
	}

	
	// You will probably want to add more constructors and many other
	// recursive methods here. I added 47 of them - most were tiny helper methods
	// to make the rest of the code easy to understand. My longest method was
	// delete(): 20 lines of code other than } lines. Other than delete() and one of
	// its helpers, the others were less than 10 lines long. Well-named helper
	// methods are more effective than comments in writing clean code.
	
	// TODO: By the end of milestone 1, consider if you want to use the graphical debugger. See
	// the unit test throwing an error and the README.txt file.
}