package com.example.chessduel.client;

import com.example.chessduel.net.PlayerMovePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ChessScreen extends Screen {
    private static final int CELL_SIZE = 28;

    private final String mobName;
    private final int skillLevel;
    private String boardState;
    private String statusText = "Ваш ход (белые)";
    private boolean finished = false;
    private int selectedSquare = -1;

    public ChessScreen(String mobName, int skillLevel, String initialBoard) {
        super(Text.literal("Шахматная дуэль"));
        this.mobName = mobName;
        this.skillLevel = skillLevel;
        this.boardState = initialBoard;
    }

    public void updateBoard(String newBoard, String status, boolean finished) {
        this.boardState = newBoard;
        this.statusText = status;
        this.finished = finished;
        this.selectedSquare = -1;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        int boardPx = CELL_SIZE * 8;
        int startX = (this.width - boardPx) / 2;
        int startY = (this.height - boardPx) / 2;

        String header = mobName + " [Уровень ИИ: " + skillLevel + "/5]";
        context.drawCenteredTextWithShadow(this.textRenderer, header, this.width / 2, startY - 24, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, statusText, this.width / 2, startY + boardPx + 10, 0xFFDD55);

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                int sq = r * 8 + c;
                int x = startX + c * CELL_SIZE;
                int y = startY + r * CELL_SIZE;

                boolean light = (r + c) % 2 == 0;
                int color = (sq == selectedSquare)
                        ? 0xFF55AA55
                        : (light ? 0xFFF0D9B5 : 0xFFB58863);

                context.fill(x, y, x + CELL_SIZE, y + CELL_SIZE, color);

                char piece = boardState.charAt(sq);
                if (piece != '.') {
                    String symbol = pieceToUnicode(piece);
                    int pieceColor = Character.isUpperCase(piece) ? 0xFFFFFFFF : 0xFF1A1A1A;
                    context.drawCenteredTextWithShadow(
                            this.textRenderer,
                            symbol,
                            x + CELL_SIZE / 2,
                            y + (CELL_SIZE - 8) / 2,
                            pieceColor
                    );
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (finished || button != 0) return super.mouseClicked(mouseX, mouseY, button);

        int boardPx = CELL_SIZE * 8;
        int startX = (this.width - boardPx) / 2;
        int startY = (this.height - boardPx) / 2;

        int col = (int) ((mouseX - startX) / CELL_SIZE);
        int row = (int) ((mouseY - startY) / CELL_SIZE);

        if (col >= 0 && col < 8 && row >= 0 && row < 8) {
            int clickedSq = row * 8 + col;
            char piece = boardState.charAt(clickedSq);

            if (selectedSquare == -1) {
                if (piece != '.' && Character.isUpperCase(piece)) {
                    selectedSquare = clickedSq;
                }
            } else if (selectedSquare == clickedSq) {
                selectedSquare = -1;
            } else if (piece != '.' && Character.isUpperCase(piece)) {
                selectedSquare = clickedSq;
            } else {
                ClientPlayNetworking.send(new PlayerMovePayload(selectedSquare, clickedSq));
                selectedSquare = -1;
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private String pieceToUnicode(char p) {
        return switch (p) {
            case 'K' -> "♔";
            case 'Q' -> "♕";
            case 'R' -> "♖";
            case 'B' -> "♗";
            case 'N' -> "♘";
            case 'P' -> "♙";
            case 'k' -> "♚";
            case 'q' -> "♛";
            case 'r' -> "♜";
            case 'b' -> "♝";
            case 'n' -> "♞";
            case 'p' -> "♟";
            default -> "";
        };
    }
}
