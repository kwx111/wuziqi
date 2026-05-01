package top.wangjingxin.main;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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

    public void launch() {
        setBounds(300, 15, ALL_WIDTH, ALL_HEIGHT);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(null);
        
        JButton startButton = new JButton("开始游戏");
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 24));
        startButton.setBounds(350, 300, 200, 60);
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
        
        JButton backButton = new JButton("返回主页");
        backButton.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        backButton.setBounds(350, 400, 200, 50);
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
    }
    
    private void goToGamePage() {
        setVisible(false);
        controllerAndView.launch();
    }
    
    private void goToWelcomePage() {
        setVisible(false);
        welcomePage.launch();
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
        gBack.drawString(title, titleX, 200);
        
        g.drawImage(background, 0, 0, null);
        
        for (java.awt.Component component : getContentPane().getComponents()) {
            component.repaint();
        }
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
