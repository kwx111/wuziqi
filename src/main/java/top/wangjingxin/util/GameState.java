package top.wangjingxin.util;

import java.awt.Point;
import java.io.Serializable;
import java.util.List;

public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Difficulty difficulty;
    private Status[][] pieces;
    private int boardSize;
    private int remainingSeconds;
    private boolean isPlayerTurn;
    private Point lastPlayerMove;
    private Point lastAIMove;
    private boolean hasUndo;
    private boolean isPaused;
    
    public GameState() {
    }
    
    public Difficulty getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }
    
    public Status[][] getPieces() {
        return pieces;
    }
    
    public void setPieces(Status[][] pieces) {
        this.pieces = pieces;
    }
    
    public int getBoardSize() {
        return boardSize;
    }
    
    public void setBoardSize(int boardSize) {
        this.boardSize = boardSize;
    }
    
    public int getRemainingSeconds() {
        return remainingSeconds;
    }
    
    public void setRemainingSeconds(int remainingSeconds) {
        this.remainingSeconds = remainingSeconds;
    }
    
    public boolean isPlayerTurn() {
        return isPlayerTurn;
    }
    
    public void setPlayerTurn(boolean playerTurn) {
        isPlayerTurn = playerTurn;
    }
    
    public Point getLastPlayerMove() {
        return lastPlayerMove;
    }
    
    public void setLastPlayerMove(Point lastPlayerMove) {
        this.lastPlayerMove = lastPlayerMove;
    }
    
    public Point getLastAIMove() {
        return lastAIMove;
    }
    
    public void setLastAIMove(Point lastAIMove) {
        this.lastAIMove = lastAIMove;
    }
    
    public boolean isHasUndo() {
        return hasUndo;
    }
    
    public void setHasUndo(boolean hasUndo) {
        this.hasUndo = hasUndo;
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    public void setPaused(boolean paused) {
        isPaused = paused;
    }
}
