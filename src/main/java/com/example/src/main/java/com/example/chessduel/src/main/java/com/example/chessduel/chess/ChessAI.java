package com.example.chessduel.chess;

import java.util.List;
import java.util.Random;

public class ChessAI {
    private static final Random RANDOM = new Random();

    public static ChessBoard.Move chooseBlackMove(ChessBoard board, int skillLevel) {
        List<ChessBoard.Move> legal = board.getLegalMoves(false);
        if (legal.isEmpty()) return null;

        if (skillLevel == 1 && RANDOM.nextDouble() < 0.45) {
            return legal.get(RANDOM.nextInt(legal.size()));
        }
        if (skillLevel == 2 && RANDOM.nextDouble() < 0.20) {
            return legal.get(RANDOM.nextInt(legal.size()));
        }

        int depth = switch (skillLevel) {
            case 1 -> 1;
            case 2, 3 -> 2;
            case 4 -> 3;
            default -> 4;
        };

        ChessBoard.Move bestMove = legal.get(0);
        int bestEval = Integer.MAX_VALUE;

        for (ChessBoard.Move move : legal) {
            ChessBoard copy = new ChessBoard(board);
            copy.applyRawMove(move.from(), move.to());
            int eval = minimax(copy, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, true);
            if (eval < bestEval) {
                bestEval = eval;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private static int minimax(ChessBoard board, int depth, int alpha, int beta, boolean maximizingWhite) {
        List<ChessBoard.Move> moves = board.getLegalMoves(maximizingWhite);
        if (depth == 0 || moves.isEmpty()) {
            if (moves.isEmpty()) {
                if (board.isKingInCheck(maximizingWhite)) {
                    return maximizingWhite ? -100000 - depth : 100000 + depth;
                }
                return 0;
            }
            return board.evaluate();
        }

        if (maximizingWhite) {
            int maxEval = Integer.MIN_VALUE;
            for (ChessBoard.Move m : moves) {
                ChessBoard next = new ChessBoard(board);
                next.applyRawMove(m.from(), m.to());
                int eval = minimax(next, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (ChessBoard.Move m : moves) {
                ChessBoard next = new ChessBoard(board);
                next.applyRawMove(m.from(), m.to());
                int eval = minimax(next, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }
}
