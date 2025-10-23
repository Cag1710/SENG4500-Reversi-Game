public final class Player {
    private String name;
    private char symbol;
    private boolean isMyTurn;
    private boolean isLocal;

    public Player (String name, char symbol, boolean isLocal) {
        this.name = name;
        this.symbol = symbol;
        this.isLocal = isLocal;
    }

    public char getSymbol() { return symbol; }
    public String getName() { return name; }
    public boolean isLocal() { return isLocal; }
    public boolean isMyTurn() { return isMyTurn; }
    public void setMyTurn(boolean myTurn) { isMyTurn = myTurn; }
}
