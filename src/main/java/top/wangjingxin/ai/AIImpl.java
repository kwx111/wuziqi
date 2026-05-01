package top.wangjingxin.ai;

import org.springframework.stereotype.Component;
import top.wangjingxin.util.Difficulty;
import top.wangjingxin.util.Status;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static top.wangjingxin.util.Status.BLACK;
import static top.wangjingxin.util.Status.NONE;
import static top.wangjingxin.util.Status.WHITE;

/**
 * Created by 王镜鑫 on 2017/1/24 15:06.
 */
@Component
public class AIImpl implements AI{//电脑黑子，人物白子。
    private Random random = new Random();

    public boolean win(int p, int q, Status[][] now, int boardSize) {
        int maxIndex = boardSize - 1;
        int n = 1, m, P, Q;
        P = p;
        Q = q;
        Status k = now[p][q];
        while (n != 5) {
            m = 0;
            while (k == now[p][q]) {
                m++;
                if (m == 5) return true;
                Point point = yiWei(n, p, q);
                p = point.x;
                q = point.y;
                if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) break;
            }
            n += 4;
            m--;
            p = P;
            q = Q;
            while (k == now[p][q]) {
                m++;
                if (m == 5) return true;
                Point point = yiWei(n, p, q);
                p = point.x;
                q = point.y;
                if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) break;
            }
            n -= 3;
            p = P;
            q = Q;
        }
        return false;
    }

    public Point doIt(Status[][] now, Difficulty difficulty, int boardSize) {
        if (difficulty.isWeakAI()) {
            return doItWeak(now, boardSize);
        }
        return doItStrong(now, boardSize);
    }

    private Point doItStrong(Status[][] now, int boardSize) {
        int i, j, k, max = 0, I = 0, J = 0;
        for (i = 0; i < boardSize; i++)
            for (j = 0; j < boardSize; j++)
                if (now[i][j] == Status.NONE) {
                    k = value(i, j, now, boardSize);
                    if (k >= max) {
                        I = i;
                        J = j;
                        max = k;
                    }
                }
        return new Point(I, J);
    }

    private Point doItWeak(Status[][] now, int boardSize) {
        List<Point> candidates = new ArrayList<>();
        int maxValue = -1;
        
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (now[i][j] == Status.NONE) {
                    int k = valueWeak(i, j, now, boardSize);
                    if (k > maxValue) {
                        maxValue = k;
                        candidates.clear();
                        candidates.add(new Point(i, j));
                    } else if (k == maxValue) {
                        candidates.add(new Point(i, j));
                    }
                }
            }
        }
        
        if (candidates.isEmpty()) {
            return getRandomEmptyPoint(now, boardSize);
        }
        
        if (candidates.size() == 1) {
            return candidates.get(0);
        }
        
        if (random.nextDouble() < 0.3) {
            return getRandomEmptyPoint(now, boardSize);
        }
        
        return candidates.get(random.nextInt(candidates.size()));
    }

    private Point getRandomEmptyPoint(Status[][] now, int boardSize) {
        List<Point> emptyPoints = new ArrayList<>();
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (now[i][j] == Status.NONE) {
                    emptyPoints.add(new Point(i, j));
                }
            }
        }
        if (emptyPoints.isEmpty()) {
            return new Point(0, 0);
        }
        return emptyPoints.get(random.nextInt(emptyPoints.size()));
    }

    private int value(int p, int q, Status[][] now, int boardSize) {
        int n = 1, k = 0, k1, k2, K1, K2, X1, Y1, Z1, X2, Y2, Z2, temp;
        int[][][] a = {{{40, 400, 4000, 1000000}, {6, 10, 600, 1000000}, {20, 120, 200, 0}, {6, 10, 500, 0}},
                       {{30, 300, 4000, 5000},  {2, 8,  300, 80000},  {26, 160, 0, 0},   {4, 20, 300, 0}}};
        while (n != 5) {
            k1 = chessType(n, p, q, now, boardSize);
            n += 4;
            k2 = chessType(n, p, q, now, boardSize);
            n -= 3;
            if (k1 > k2)
            {
                temp = k1;
                k1 = k2;
                k2 = temp;
            }
            K1 = k1;
            K2 = k2;
            Z1 = k1 % 10;
            Z2 = k2 % 10;
            k1 /= 10;
            k2 /= 10;
            Y1 = k1 % 10;
            Y2 = k2 % 10;
            k1 /= 10;
            k2 /= 10;
            X1 = k1 % 10;
            X2 = k2 % 10;
            if (K1 == -1) {
                if (K2 < 0) {
                    k += 0;
                    continue;
                } else k += a[X2][Y2][Z2] + 5;
                continue;
            }
            if (K1 == -2) {
                if (K2 < 0) {
                    k += 0;
                    continue;
                } else k += a[X2][Y2][Z2] / 2;
                continue;
            }
            if (K1 == -3) {
                if (K2 < 0) {
                    k += 0;
                    continue;
                } else k += a[X2][Y2][Z2] / 3;
                continue;
            }

            if (((K1 > -1 && K1 < 4) && ((K2 > -1 && K2 < 4) || (K2 > 9 && K2 < 14))) || ((K1 > 99 && K1 < 104) && ((K2 > 99 && K2 < 104) || (K2 > 109 && K2 < 114)))) {
                if (Z1 + Z2 >= 2) {
                    k += a[X2][Y2][3];
                    continue;
                } else {
                    k += a[X2][Y1][Z1 + Z2 + 1];
                    continue;
                }
            }

            if (((K1 > 9 && K1 < 14) && (K2 > 9 && K2 < 14)) || ((K1 > 109 && K1 < 114) && (K2 > 109 && K2 < 114))) {
                if (Z1 + Z2 >= 2) {
                    k += 100000;
                    continue;
                } else {
                    k += 0;
                    continue;
                }
            }

            if (((K1 > -1 && K1 < 4) && ((K2 > 99 && K2 < 104) || (K2 > 109 && K2 < 114))) || ((K1 > 9 && K1 < 14) && ((K2 > 99 && K2 < 104) || (K2 > 109 && K2 < 114)))) {
                if (Z1 == 3 || Z2 == 3) {
                    k += 100000;
                } else {
                    k += a[X2][Y2][Z2] + a[X1][Y1][Z1] / 4;
                }
            } else {
                k += a[X1][Y1][Z1] + a[X2][Y2][Z2];
            }
        }
        return k;
    }

    private int valueWeak(int p, int q, Status[][] now, int boardSize) {
        int n = 1, k = 0, k1, k2, K1, K2, X1, Y1, Z1, X2, Y2, Z2, temp;
        int[][][] a = {{{20, 100, 500, 10000}, {3, 5, 100, 10000}, {10, 30, 50, 0}, {3, 5, 100, 0}},
                       {{15, 80, 500, 8000},  {1, 4,  50, 4000},  {13, 40, 0, 0},   {2, 10, 50, 0}}};
        while (n != 5) {
            k1 = chessType(n, p, q, now, boardSize);
            n += 4;
            k2 = chessType(n, p, q, now, boardSize);
            n -= 3;
            if (k1 > k2)
            {
                temp = k1;
                k1 = k2;
                k2 = temp;
            }
            K1 = k1;
            K2 = k2;
            Z1 = k1 % 10;
            Z2 = k2 % 10;
            k1 /= 10;
            k2 /= 10;
            Y1 = k1 % 10;
            Y2 = k2 % 10;
            k1 /= 10;
            k2 /= 10;
            X1 = k1 % 10;
            X2 = k2 % 10;
            if (K1 == -1) {
                if (K2 < 0) {
                    k += 0;
                    continue;
                } else k += a[X2][Y2][Z2] + 5;
                continue;
            }
            if (K1 == -2) {
                if (K2 < 0) {
                    k += 0;
                    continue;
                } else k += a[X2][Y2][Z2] / 2;
                continue;
            }
            if (K1 == -3) {
                if (K2 < 0) {
                    k += 0;
                    continue;
                } else k += a[X2][Y2][Z2] / 3;
                continue;
            }

            if (((K1 > -1 && K1 < 4) && ((K2 > -1 && K2 < 4) || (K2 > 9 && K2 < 14))) || ((K1 > 99 && K1 < 104) && ((K2 > 99 && K2 < 104) || (K2 > 109 && K2 < 114)))) {
                if (Z1 + Z2 >= 2) {
                    k += a[X2][Y2][3];
                    continue;
                } else {
                    k += a[X2][Y1][Z1 + Z2 + 1];
                    continue;
                }
            }

            if (((K1 > 9 && K1 < 14) && (K2 > 9 && K2 < 14)) || ((K1 > 109 && K1 < 114) && (K2 > 109 && K2 < 114))) {
                if (Z1 + Z2 >= 2) {
                    k += 1000;
                    continue;
                } else {
                    k += 0;
                    continue;
                }
            }

            if (((K1 > -1 && K1 < 4) && ((K2 > 99 && K2 < 104) || (K2 > 109 && K2 < 114))) || ((K1 > 9 && K1 < 14) && ((K2 > 99 && K2 < 104) || (K2 > 109 && K2 < 114)))) {
                if (Z1 == 3 || Z2 == 3) {
                    k += 1000;
                } else {
                    k += a[X2][Y2][Z2] + a[X1][Y1][Z1] / 4;
                }
            } else {
                k += a[X1][Y1][Z1] + a[X2][Y2][Z2];
            }
        }
        return k;
    }

    private int chessType(int n, int p, int q, Status[][] now, int boardSize) {
        int maxIndex = boardSize - 1;
        int k = 0, m = 0;
        Point point = yiWei(n, p, q);
        p = point.x;
        q = point.y;
        Status status = Status.NONE;
        if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
            k = -2;
        } else
            status = now[p][q];
        switch (status) {
            case BLACK: {
                m++;
                point = yiWei(n, p, q);
                p = point.x;
                q = point.y;
                if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
                    k = m + 9;
                    return k;
                }
                while (now[p][q] == BLACK) {
                    m++;
                    point = yiWei(n, p, q);
                    p = point.x;
                    q = point.y;
                    if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
                        k = m + 9;
                        return k;
                    }
                }
                if (now[p][q] == NONE)
                    k = m - 1;
                else k = m + 9;
            }
            break;
            case WHITE: {
                m++;
                point = yiWei(n, p, q);
                p = point.x;
                q = point.y;
                if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
                    k = m + 109;
                    return k;
                }
                while (now[p][q] == WHITE) {
                    m++;
                    point = yiWei(n, p, q);
                    p = point.x;
                    q = point.y;
                    if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
                        k = m + 109;
                        return k;
                    }
                }
                if (now[p][q] == NONE)
                    k = m + 99;
                else k = m + 109;
            }
            break;
            case NONE: {
                point = yiWei(n, p, q);
                p = point.x;
                q = point.y;
                if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
                    k = -3;
                    return k;
                }
                switch (now[p][q]) {
                    case BLACK: {
                        m++;
                        point = yiWei(n, p, q);
                        p = point.x;
                        q = point.y;
                        if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
                            k = m + 29;
                            return k;
                        }
                        while (now[p][q] == BLACK) {
                            m++;
                            point = yiWei(n, p, q);
                            p = point.x;
                            q = point.y;
                            if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
                                k = m + 29;
                                return k;
                            }
                        }
                        if (now[p][q] == NONE)
                            k = m + 19;
                        else k = m + 29;
                    }
                    break;
                    case WHITE: {
                        m++;
                        point = yiWei(n, p, q);
                        p = point.x;
                        q = point.y;
                        if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
                            k = m + 129;
                            return k;
                        }
                        while (now[p][q] == WHITE) {
                            m++;
                            point = yiWei(n, p, q);
                            p = point.x;
                            q = point.y;
                            if (p < 0 || p > maxIndex || q < 0 || q > maxIndex) {
                                k = m + 129;
                                return k;
                            }
                        }
                        if (now[p][q] == NONE)
                            k = m + 119;
                        else k = m + 129;
                    }
                    break;
                    case NONE:
                        k = -1;
                        break;
                }
            }
            break;
        }
        return k;
    }

    private Point yiWei(int n, int i, int j) {
        switch (n) {
            case 1:
                i++;
                break;
            case 2:
                i++;
                j++;
                break;
            case 3:
                j++;
                break;
            case 4:
                i--;
                j++;
                break;
            case 5:
                i--;
                break;
            case 6:
                i--;
                j--;
                break;
            case 7:
                j--;
                break;
            case 8:
                i++;
                j--;
                break;
        }
        return new Point(i, j);
    }
}
