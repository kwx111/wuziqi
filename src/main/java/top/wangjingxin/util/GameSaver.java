package top.wangjingxin.util;

import java.io.*;

public class GameSaver {
    private static final String SAVE_FILE = "wuziqi_save.dat";
    
    public static void saveGame(GameState gameState) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(gameState);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static GameState loadGame() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            return null;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            return (GameState) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public static boolean hasSavedGame() {
        File file = new File(SAVE_FILE);
        return file.exists();
    }
    
    public static void clearSavedGame() {
        File file = new File(SAVE_FILE);
        if (file.exists()) {
            file.delete();
        }
    }
}
