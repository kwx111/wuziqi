package top.wangjingxin.main;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.wangjingxin.util.Difficulty;
import top.wangjingxin.util.GameSaver;
import top.wangjingxin.util.GameState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

@Component
public class MenuPage extends JFrame {
    private static final int ALL_WIDTH = 900;
    private static final int ALL_HEIGHT = 700;
    private Image background = null;
    private Graphics gBack = null;
    
    @Autowired
    private ControllerAndView controllerAndView;
    
    @Autowired
    private WelcomePage welcomePage;
    
    private Difficulty selectedDifficulty = Difficulty.HARD;

    public void launch() {
        getContentPane().removeAll();
        setBounds(300, 15, ALL_WIDTH, ALL_HEIGHT);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(null);
        
        JLabel difficultyLabel = new JLabel("选择难度：");
        difficultyLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        difficultyLabel.setBounds(300, 200, 130, 35);
        difficultyLabel.setForeground(new Color(139, 69, 19));
        add(difficultyLabel);
        
        JRadioButton easyButton = new JRadioButton("简单模式 (15x15, 较弱AI)");
        easyButton.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        easyButton.setBounds(440, 200, 230, 35);
        easyButton.setBackground(new Color(245, 222, 179));
        easyButton.setFocusPainted(false);
        easyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedDifficulty = Difficulty.EASY;
            }
        });
        add(easyButton);
        
        JRadioButton hardButton = new JRadioButton("困难模式 (20x20, 普通AI)");
        hardButton.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        hardButton.setBounds(440, 240, 230, 35);
        hardButton.setBackground(new Color(245, 222, 179));
        hardButton.setFocusPainted(false);
        hardButton.setSelected(true);
        hardButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedDifficulty = Difficulty.HARD;
            }
        });
        add(hardButton);
        
        ButtonGroup difficultyGroup = new ButtonGroup();
        difficultyGroup.add(easyButton);
        difficultyGroup.add(hardButton);
        
        int buttonY = 300;
        int buttonHeight = 50;
        int buttonWidth = 200;
        int centerX = (ALL_WIDTH - buttonWidth) / 2;
        int spacing = 20;
        
        boolean hasSavedGame = GameSaver.hasSavedGame();
        
        if (hasSavedGame) {
            JButton continueButton = new JButton("继续游戏");
            continueButton.setFont(new Font("微软雅黑", Font.BOLD, 20));
            continueButton.setBounds(centerX, buttonY, buttonWidth, buttonHeight);
            continueButton.setBackground(new Color(34, 139, 34));
            continueButton.setForeground(Color.WHITE);
            continueButton.setFocusPainted(false);
            continueButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    continueGame();
                }
            });
            add(continueButton);
            buttonY += buttonHeight + spacing;
        }
        
        JButton startButton = new JButton("开始新游戏");
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 20));
        startButton.setBounds(centerX, buttonY, buttonWidth, buttonHeight);
        startButton.setBackground(new Color(139, 69, 19));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                goToGamePage();
            }
        });
        add(startButton);
        buttonY += buttonHeight + spacing;
        
        JButton backButton = new JButton("返回主页");
        backButton.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        backButton.setBounds(centerX, buttonY, buttonWidth, buttonHeight - 10);
        backButton.setBackground(new Color(101, 67, 33));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                goToWelcomePage();
            }
        });
        add(backButton);
        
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
        validate();
        repaint();
    }
    
    private void continueGame() {
        GameState gameState = GameSaver.loadGame();
        if (gameState == null) {
            JOptionPane.showMessageDialog(null, "没有找到保存的游戏！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        setVisible(false);
        controllerAndView.launch(gameState);
    }
    
    private void goToGamePage() {
        setVisible(false);
        controllerAndView.launch(selectedDifficulty);
    }
    
    private void goToWelcomePage() {
        setVisible(false);
        welcomePage.launch();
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
        
        drawChessboardBackground(gBack);
        
        gBack.setColor(new Color(139, 69, 19));
        gBack.setFont(new Font("微软雅黑", Font.BOLD, 48));
        String title = "五子棋";
        FontMetrics fm = gBack.getFontMetrics();
        int titleX = (ALL_WIDTH - fm.stringWidth(title)) / 2;
        gBack.drawString(title, titleX, 160);
        
        g.drawImage(background, 0, 0, null);
        paintComponents(g);
    }
    
    private void drawChessboardBackground(Graphics g) {
        int startX = 100;
        int startY = 80;
        int endX = 800;
        int endY = 620;
        int cellSize = 30;
        
        g.setColor(new Color(205, 175, 149));
        for (int x = startX; x <= endX; x += cellSize) {
            g.drawLine(x, startY, x, endY);
        }
        for (int y = startY; y <= endY; y += cellSize) {
            g.drawLine(startX, y, endX, y);
        }
        
        g.setColor(Color.BLACK);
        int centerX = (startX + endX) / 2;
        int centerY = (startY + endY) / 2;
        drawStarPoint(g, centerX, centerY);
        drawStarPoint(g, centerX - 8 * cellSize, centerY - 8 * cellSize);
        drawStarPoint(g, centerX + 8 * cellSize, centerY - 8 * cellSize);
        drawStarPoint(g, centerX - 8 * cellSize, centerY + 8 * cellSize);
        drawStarPoint(g, centerX + 8 * cellSize, centerY + 8 * cellSize);
        
        drawSamplePiece(g, 150, 150, Color.BLACK);
        drawSamplePiece(g, 750, 150, Color.WHITE);
        drawSamplePiece(g, 150, 550, Color.WHITE);
        drawSamplePiece(g, 750, 550, Color.BLACK);
    }
    
    private void drawStarPoint(Graphics g, int x, int y) {
        int size = 8;
        g.fillOval(x - size/2, y - size/2, size, size);
    }
    
    private void drawSamplePiece(Graphics g, int x, int y, Color color) {
        int pieceSize = 25;
        g.setColor(color);
        g.fillOval(x - pieceSize/2, y - pieceSize/2, pieceSize, pieceSize);
        
        if (color == Color.BLACK) {
            g.setColor(Color.WHITE);
            g.fillOval(x - pieceSize/4, y - pieceSize/4, pieceSize/4, pieceSize/4);
        } else {
            g.setColor(Color.LIGHT_GRAY);
            g.drawOval(x - pieceSize/2, y - pieceSize/2, pieceSize, pieceSize);
        }
    }
}
