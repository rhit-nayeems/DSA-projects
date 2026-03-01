package editortrees;
public class TreeContainer {
    boolean rebalanceNeeded;
    boolean rotateNeeded;
    int rotationCount;
    int tempDoubleRotation = -1;
    char deletedChar;
    int getPosition = 0;
    StringBuilder sb = new StringBuilder();
    
    public TreeContainer() {
        this.rebalanceNeeded = true;
        this.rotateNeeded = true;
        this.rotationCount = 0;
    }
    
    public TreeContainer(int rotationCount) {
        this.rebalanceNeeded = true;
        this.rotateNeeded = true;
        this.rotationCount = rotationCount;
    }
}
