package top.wangjingxin.util;

public enum Difficulty {
    EASY(15, true),
    HARD(20, false);
    
    private final int boardSize;
    private final boolean weakAI;
    
    Difficulty(int boardSize, boolean weakAI) {
        this.boardSize = boardSize;
        this.weakAI = weakAI;
    }
    
    public int getBoardSize() {
        return boardSize;
    }
    
    public boolean isWeakAI() {
        return weakAI;
    }
}
