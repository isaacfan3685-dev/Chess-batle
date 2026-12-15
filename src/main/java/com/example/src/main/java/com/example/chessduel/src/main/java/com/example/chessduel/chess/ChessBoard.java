package com.example.chessduel.chess;

import java.util.ArrayList;
import java.util.List;

public class ChessBoard {
    public record Move(int from, int to) {}

    private final char[] board = new char[64];
    private boolean whiteTurn = true;

    public ChessBoard() {
        reset();
    }

    public ChessBoard(ChessBoard other) {
        System.arraycopy(other.board, 0, this.board, 0, 64);
        this.whiteTurn = other.whiteTurn;
    }

    public void reset() {
        String start =
                "rnbqkbnr" +
                "pppppppp" +
                "........" +
                "........" +
                "........" +
                "........" +
                "PPPPPPPP" +
                "RNBQKBNR";
        for (int i = 0; i < 64; i++) board[i] = start.charAt(i);
        whiteTurn = true;
    }

    public String serialize() {
        return new String(board);
    }

    public boolean isWhiteTurn() {
        return whiteTurn;
    }

    public boolean makeMove(int from, int to) {
        List<Move> legal = getLegalMoves(whiteTurn);
        boolean valid = legal.stream().anyMatch(m -> m.from == from && m.to == to);
        if (!valid) return false;
        applyRawMove(from, to);
        return true;
    }

    public void applyRawMove(int from, int to) {
        char piece = board[from];
        board[to] = piece;
        board[from] = '.';
        if (piece == 'P' && to < 8) board[to] = 'Q';
        if (piece == 'p' && to >= 56) board[to] = 'q';
        whiteTurn = !whiteTurn;
    }

    public List<Move> getLegalMoves(boolean white) {
        List<Move> pseudo = generatePseudoMoves(white);
        List<Move> legal = new ArrayList<>();
        for (Move m : pseudo) {
            ChessBoard copy = new ChessBoard(this);
            copy.applyRawMove(m.from, m.to);
            if (!copy.isKingInCheck(white)) {
                legal.add(m);
            }
        }
        return legal;
    }

    public boolean isKingInCheck(boolean white) {
        char king = white ? 'K' : 'k';
        int kingSq = -1;
        for (int i = 0; i < 64; i++) {
            if (board[i] == king) {
                kingSq = i;
                break;
            }
        }
        if (kingSq == -1) return true;
        for (Move m : generatePseudoMoves(!white)) {
            if (m.to == kingSq) return true;
        }
        return false;
    }

    private List<Move> generatePseudoMoves(boolean white) {
        List<Move> moves = new ArrayList<>();
        for (int sq = 0; sq < 64; sq++) {
            char p = board[sq];
            if (p == '.' || Character.isUpperCase(p) != white) continue;
            int r = sq / 8, c = sq % 8;
            char up = Character.toUpperCase(p);

            switch (up) {
                case 'P' -> {
                    int dir = white ? -1 : 1;
                    int startRow = white ? 6 : 1;
                    int nr = r + dir;
                    if (inBounds(nr, c) && board[nr * 8 + c] == '.') {
                        moves.add(new Move(sq, nr * 8 + c));
                        int nr2 = r + 2 * dir;
                        if (r == startRow && board[nr2 * 8 + c] == '.') {
                            moves.add(new Move(sq, nr2 * 8 + c));
                        }
                    }
                    for (int dc : new int[]{-1, 1}) {
                        int nc = c + dc;
                        if (inBounds(nr, nc)) {
                            char target = board[nr * 8 + nc];
                            if (target != '.' && Character.isUpperCase(target) != white) {
                                moves.add(new Move(sq, nr * 8 + nc));
                            }
                        }
                    }
                }
                case 'N' -> {
                    int[][] jumps = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
                    for (int[] j : jumps) addIfCanLand(moves, sq, r + j[0], c + j[1], white);
                }
                case 'K' -> {
                    for (int dr = -1; dr <= 1; dr++) {
                        for (int dc = -1; dc <= 1; dc++) {
                            if (dr != 0 || dc != 0) addIfCanLand(moves, sq, r + dr, c + dc, white);
                        }
                    }
                }
                case 'B' -> slide(moves, sq, r, c, white, new int[][]{{-1,-1},{-1,1},{1,-1},{1,1}});
                case 'R' -> slide(moves, sq, r, c, white, new int[][]{{-1,0},{1,0},{0,-1},{0,1}});
                case 'Q' -> slide(moves, sq, r, c, white, new int[][]{{-1,-1},{-1,1},{1,-1},{1,1},{-1,0},{1,0},{0,-1},{0,1}});
            }
        }
        return moves;
    }

    private void slide(List<Move> moves, int from, int r, int c, boolean white, int[][] dirs) {
        for (int[] d : dirs) {
            int nr = r + d[0], nc = c + d[1];
            while (inBounds(nr, nc)) {
                int to = nr * 8 + nc;
                char t = board[to];
                if (t == '.') {
                    moves.add(new Move(from, to));
                } else {
                    if (Character.isUpperCase(t) != white) moves.add(new Move(from, to));
                    break;
                }
                nr += d[0];
                nc += d[1];
            }
        }
    }

    private void addIfCanLand(List<Move> moves, int from, int r, int c, boolean white) {
        if (!inBounds(r, c)) return;
        int to = r * 8 + c;
        char t = board[to];
        if (t == '.' || Character.isUpperCase(t) != white) {
            moves.add(new Move(from, to));
        }
    }

    private boolean inBounds(int r, int c) {
        return r >= 0 && r < 8 && c >= 0 && c < 8;
    }

    public int evaluate() {
        int score = 0;
        for (int i = 0; i < 64; i++) {
            char p = board[i];
            int val = switch (Character.toUpperCase(p)) {
                case 'P' -> 100;
                case 'N' -> 320;
                case 'B' -> 330;
                case 'R' -> 500;
                case 'Q' -> 900;
                case 'K' -> 20000;
                default -> 0;
            };
            score += Character.isUpperCase(p) ? val : -val;
        }
        return score;
    }
            }
