package top.wangjingxin.main;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.wangjingxin.ai.AI;
import top.wangjingxin.util.Difficulty;
import top.wangjingxin.util.ImageUtil;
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
    
    private static final int PAN_LOCAL_X = 150;
    private static final int PAN_LOCAL_Y = 40;
    private static final int PIECE_SIZE = 37;
    private static final int ALL_LOCAL_X = 300;
    private static final int ALL_LOCAL_Y = 15;
    private static final int ALL_WIDTH = 900;
    private static final int ALL_HEIGHT = 700;
    private static final int LATTICE_SIZE = 40;
    private static final int BASE_LOCAL_X = 170;
    private static final int BASE_LOCAL_Y = 58;
    
    private static final int TIMER_SECONDS = 60;
    
    private Difficulty currentDifficulty;
    private int boardSize;
    private Status[][] pieces;
    private Image background = null;
    private Graphics gBack = null;
    private Point nowPoint = null;
    private Status win = Status.NONE;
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
                if (p.x < 0 || p.x >= boardSize || p.y < 0 || p.y >= boardSize) {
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
        Color color = gBack.getColor();
        gBack.setColor(Color.blue);
        gBack.fillRect(0, 0, ALL_WIDTH, ALL_HEIGHT);
        gBack.drawImage(ImageUtil.PAN, PAN_LOCAL_X, PAN_LOCAL_Y, null);
        if (nowPoint != null && nowPoint.x >= 0 && nowPoint.x < boardSize && nowPoint.y >= 0 && nowPoint.y < boardSize) {
            Point p = point2local(nowPoint.x, nowPoint.y);
            if (pieces[nowPoint.x][nowPoint.y] == Status.NONE) {
                gBack.fillOval(p.x, p.y, PIECE_SIZE, PIECE_SIZE);
            }
        }

        gBack.setColor(color);
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (pieces[i][j] == Status.BLACK) {
                    gBack.setColor(Color.BLACK);
                    Point p = point2local(i, j);
                    gBack.fillOval(p.x, p.y, PIECE_SIZE, PIECE_SIZE);
                }
                if (pieces[i][j] == Status.WHITE) {
                    gBack.setColor(Color.WHITE);
                    Point p = point2local(i, j);
                    gBack.fillOval(p.x, p.y, PIECE_SIZE, PIECE_SIZE);
                }
            }
        }
        g.drawImage(background, 0, 0, null);
        paintComponents(g);
    }

    private Point local2point(int localX, int localY) {
        int x = (localX - BASE_LOCAL_X) / PIECE_SIZE;
        int y = (localY - BASE_LOCAL_Y) / PIECE_SIZE;
        return new Point(x, y);
    }

    private Point point2local(int x, int y) {
        return new Point((BASE_LOCAL_X + LATTICE_SIZE * x) - (PIECE_SIZE >> 1), (BASE_LOCAL_Y + LATTICE_SIZE * y) - (PIECE_SIZE >> 1));
    }
}
