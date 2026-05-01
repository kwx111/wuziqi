package top.wangjingxin.main;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.wangjingxin.ai.AI;
import top.wangjingxin.util.Difficulty;
import top.wangjingxin.util.Status;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Created by 王镜鑫 on 2017/1/24 15:06.
 */
@Component
public class ControllerAndView extends JFrame {
    @Autowired
    private AI ai;
    @Autowired
    private WelcomePage welcomePage;
    
    private static final int ALL_LOCAL_X = 300;
    private static final int ALL_LOCAL_Y = 15;
    private static final int ALL_WIDTH = 900;
    private static final int ALL_HEIGHT = 700;
    
    private static final int BOARD_PADDING = 50;
    private static final int TIMER_SECONDS = 60;
    
    private Difficulty currentDifficulty;
    private int boardSize;
    private int latticeSize;
    private int pieceSize;
    private int boardStartX;
    private int boardStartY;
    private int boardWidth;
    private int boardHeight;
    
    private Status[][] pieces;
    private Image background = null;
    private Graphics gBack = null;
    private Point nowPoint = null;
    private Random random = new Random();
    
    private int remainingSeconds = TIMER_SECONDS;
    private Timer countdownTimer;
    private boolean isPlayerTurn = true;
    private JLabel timerLabel;

    public void launch() {
        launch(Difficulty.HARD);
    }
    
    public void launch(Difficulty difficulty) {
        this.currentDifficulty = difficulty;
        this.boardSize = difficulty.getBoardSize();
        this.pieces = new Status[boardSize][boardSize];
        this.remainingSeconds = TIMER_SECONDS;
        this.isPlayerTurn = true;
        
        calculateBoardDimensions();
        
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                pieces[i][j] = Status.NONE;
            }
        }
        
        setBounds(ALL_LOCAL_X, ALL_LOCAL_Y, ALL_WIDTH, ALL_HEIGHT);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(null);
        
        JButton backButton = new JButton("返回主页");
        backButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        backButton.setBounds(750, 20, 120, 30);
        backButton.setBackground(new Color(139, 69, 19));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopTimer();
                goToWelcomePage();
            }
        });
        add(backButton);
        
        timerLabel = new JLabel("剩余时间: 60秒");
        timerLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        timerLabel.setBounds(20, 20, 180, 30);
        timerLabel.setForeground(new Color(139, 69, 19));
        add(timerLabel);
        
        JLabel difficultyLabel = new JLabel(difficulty == Difficulty.EASY ? "简单模式 (15x15)" : "困难模式 (20x20)");
        difficultyLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        difficultyLabel.setBounds(20, 55, 200, 25);
        difficultyLabel.setForeground(new Color(101, 67, 33));
        add(difficultyLabel);
        
        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (!isPlayerTurn) {
                    return;
                }
                Point p = local2point(e.getX(), e.getY());
                if (p == null || p.x < 0 || p.x >= boardSize || p.y < 0 || p.y >= boardSize) {
                    return;
                }
                if (pieces[p.x][p.y] != Status.NONE) {
                    return;
                }
                resetTimer();
                playerMove(p.x, p.y);
            }
        });
        
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                nowPoint = local2point(e.getX(), e.getY());
            }
        });
        
        new Thread(() -> {
            while (true) {
                repaint();
                try {
                    Thread.sleep(58);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
        
        setVisible(true);
        
        int n = JOptionPane.showConfirmDialog(null, "您要先手吗？", "请选择", JOptionPane.YES_NO_OPTION);
        if (n == 1) {
            isPlayerTurn = false;
            int center = boardSize / 2;
            pieces[center][center] = Status.BLACK;
            isPlayerTurn = true;
            resetTimer();
        } else {
            resetTimer();
        }
        
        startTimer();
    }
    
    private void calculateBoardDimensions() {
        int availableWidth = ALL_WIDTH - 2 * BOARD_PADDING;
        int availableHeight = ALL_HEIGHT - 2 * BOARD_PADDING;
        
        int maxLatticeByWidth = availableWidth / boardSize;
        int maxLatticeByHeight = availableHeight / boardSize;
        
        latticeSize = Math.min(maxLatticeByWidth, maxLatticeByHeight);
        latticeSize = Math.max(latticeSize, 25);
        latticeSize = Math.min(latticeSize, 40);
        
        pieceSize = latticeSize - 3;
        
        boardWidth = (boardSize - 1) * latticeSize;
        boardHeight = (boardSize - 1) * latticeSize;
        
        boardStartX = (ALL_WIDTH - boardWidth) / 2;
        boardStartY = (ALL_HEIGHT - boardHeight) / 2;
    }
    
    private void playerMove(int x, int y) {
        pieces[x][y] = Status.WHITE;
        if (ai.win(x, y, pieces, boardSize)) {
            stopTimer();
            judge(1);
            return;
        }
        
        isPlayerTurn = false;
        Point p = ai.doIt(pieces, currentDifficulty, boardSize);
        pieces[p.x][p.y] = Status.BLACK;
        if (ai.win(p.x, p.y, pieces, boardSize)) {
            stopTimer();
            judge(2);
            return;
        }
        
        isPlayerTurn = true;
        resetTimer();
    }
    
    private void randomPlayerMove() {
        List<Point> emptyPoints = new ArrayList<>();
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (pieces[i][j] == Status.NONE) {
                    emptyPoints.add(new Point(i, j));
                }
            }
        }
        
        if (!emptyPoints.isEmpty()) {
            Point randomPoint = emptyPoints.get(random.nextInt(emptyPoints.size()));
            playerMove(randomPoint.x, randomPoint.y);
        }
    }
    
    private void startTimer() {
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        
        countdownTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (remainingSeconds > 0 && isPlayerTurn) {
                    remainingSeconds--;
                    updateTimerLabel();
                    
                    if (remainingSeconds == 0) {
                        randomPlayerMove();
                    }
                }
            }
        });
        countdownTimer.start();
    }
    
    private void stopTimer() {
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
    }
    
    private void resetTimer() {
        remainingSeconds = TIMER_SECONDS;
        updateTimerLabel();
    }
    
    private void updateTimerLabel() {
        if (timerLabel != null) {
            if (remainingSeconds <= 10) {
                timerLabel.setForeground(Color.RED);
            } else {
                timerLabel.setForeground(new Color(139, 69, 19));
            }
            timerLabel.setText("剩余时间: " + remainingSeconds + "秒");
        }
    }
    
    private void goToWelcomePage() {
        setVisible(false);
        welcomePage.launch();
    }

    private void judge(int a) {
        int n = JOptionPane.showConfirmDialog(null, "是否重新开始？", (a == 1 ? "白棋" : "黑棋") + "赢了", JOptionPane.YES_NO_OPTION);
        if (n == 0) {
            for (int i = 0; i < boardSize; i++) {
                for (int j = 0; j < boardSize; j++) {
                    pieces[i][j] = Status.NONE;
                }
            }
            int nn = JOptionPane.showConfirmDialog(null, "您要先手吗？", "请选择", JOptionPane.YES_NO_OPTION);
            if (nn == 1) {
                isPlayerTurn = false;
                int center = boardSize / 2;
                pieces[center][center] = Status.BLACK;
                isPlayerTurn = true;
            }
            isPlayerTurn = true;
            resetTimer();
            startTimer();
        } else {
            System.exit(0);
        }
    }

    @Override
    public void update(Graphics g) {
        paint(g);
    }
    
    @Override
    public void paint(Graphics g) {
        if (background == null) {
            background = createImage(ALL_WIDTH, ALL_HEIGHT);
            gBack = background.getGraphics();
        }
        
        gBack.setColor(new Color(245, 222, 179));
        gBack.fillRect(0, 0, ALL_WIDTH, ALL_HEIGHT);
        
        drawChessboard(gBack);
        
        if (nowPoint != null && nowPoint.x >= 0 && nowPoint.x < boardSize && nowPoint.y >= 0 && nowPoint.y < boardSize) {
            if (pieces[nowPoint.x][nowPoint.y] == Status.NONE) {
                Point p = point2local(nowPoint.x, nowPoint.y);
                gBack.setColor(new Color(100, 100, 100, 100));
                gBack.fillOval(p.x, p.y, pieceSize, pieceSize);
            }
        }

        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (pieces[i][j] == Status.BLACK) {
                    gBack.setColor(Color.BLACK);
                    Point p = point2local(i, j);
                    gBack.fillOval(p.x, p.y, pieceSize, pieceSize);
                }
                if (pieces[i][j] == Status.WHITE) {
                    gBack.setColor(Color.WHITE);
                    Point p = point2local(i, j);
                    gBack.fillOval(p.x, p.y, pieceSize, pieceSize);
                    gBack.setColor(Color.LIGHT_GRAY);
                    gBack.drawOval(p.x, p.y, pieceSize, pieceSize);
                }
            }
        }
        
        g.drawImage(background, 0, 0, null);
        paintComponents(g);
    }
    
    private void drawChessboard(Graphics g) {
        g.setColor(new Color(139, 69, 19));
        g.fillRect(boardStartX - 20, boardStartY - 20, boardWidth + 40, boardHeight + 40);
        
        g.setColor(new Color(205, 175, 149));
        g.fillRect(boardStartX - 15, boardStartY - 15, boardWidth + 30, boardHeight + 30);
        
        g.setColor(new Color(101, 67, 33));
        for (int i = 0; i < boardSize; i++) {
            int x = boardStartX + i * latticeSize;
            g.drawLine(x, boardStartY, x, boardStartY + boardHeight);
        }
        for (int j = 0; j < boardSize; j++) {
            int y = boardStartY + j * latticeSize;
            g.drawLine(boardStartX, y, boardStartX + boardWidth, y);
        }
        
        drawStarPoints(g);
    }
    
    private void drawStarPoints(Graphics g) {
        g.setColor(Color.BLACK);
        int starSize = latticeSize / 4;
        
        int center = boardSize / 2;
        drawStarPoint(g, center, center, starSize);
        
        if (boardSize >= 15) {
            int offset = boardSize / 4;
            drawStarPoint(g, center - offset, center - offset, starSize);
            drawStarPoint(g, center + offset, center - offset, starSize);
            drawStarPoint(g, center - offset, center + offset, starSize);
            drawStarPoint(g, center + offset, center + offset, starSize);
        }
    }
    
    private void drawStarPoint(Graphics g, int x, int y, int size) {
        Point p = point2local(x, y);
        int centerX = p.x + pieceSize / 2;
        int centerY = p.y + pieceSize / 2;
        g.fillOval(centerX - size / 2, centerY - size / 2, size, size);
    }

    private Point local2point(int localX, int localY) {
        int halfLattice = latticeSize / 2;
        
        int relativeX = localX - boardStartX;
        int relativeY = localY - boardStartY;
        
        if (relativeX < -halfLattice || relativeX > boardWidth + halfLattice ||
            relativeY < -halfLattice || relativeY > boardHeight + halfLattice) {
            return null;
        }
        
        int x = Math.round((float) relativeX / latticeSize);
        int y = Math.round((float) relativeY / latticeSize);
        
        x = Math.max(0, Math.min(boardSize - 1, x));
        y = Math.max(0, Math.min(boardSize - 1, y));
        
        int expectedX = boardStartX + x * latticeSize;
        int expectedY = boardStartY + y * latticeSize;
        
        if (Math.abs(localX - expectedX) > halfLattice || Math.abs(localY - expectedY) > halfLattice) {
            return null;
        }
        
        return new Point(x, y);
    }

    private Point point2local(int x, int y) {
        int centerX = boardStartX + x * latticeSize;
        int centerY = boardStartY + y * latticeSize;
        
        return new Point(centerX - pieceSize / 2, centerY - pieceSize / 2);
    }
}
