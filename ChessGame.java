import javax.swing.*;
import java.awt.*;
import java.util.Stack;

class Move {
    int startRow, startCol, endRow, endCol;
    String movedPiece, capturedPiece;
    boolean isCastlingMove = false;
    int rookStartRow, rookStartCol, rookEndRow, rookEndCol;
    String rookPiece;

    public Move(int startRow, int startCol, int endRow, int endCol, String movedPiece, String capturedPiece) {
        this.startRow = startRow;
        this.startCol = startCol;
        this.endRow = endRow;
        this.endCol = endCol;
        this.movedPiece = movedPiece;
        this.capturedPiece = capturedPiece;
    }
}

public class ChessGame {
    private static final int SIZE = 8;
    private static final String[][] INITIAL_POSITIONS = {
            {"♜", "♞", "♝", "♛", "♚", "♝", "♞", "♜"},
            {"♟", "♟", "♟", "♟", "♟", "♟", "♟", "♟"},
            {"", "", "", "", "", "", "", ""},
            {"", "", "", "", "", "", "", ""},
            {"", "", "", "", "", "", "", ""},
            {"", "", "", "", "", "", "", ""},
            {"♙", "♙", "♙", "♙", "♙", "♙", "♙", "♙"},
            {"♖", "♘", "♗", "♕", "♔", "♗", "♘", "♖"}
    };

    private JButton[][] squares = new JButton[SIZE][SIZE];
    private int selectedRow = -1, selectedCol = -1;
    private boolean whiteTurn = true;
    private int whitePoints = 0;
    private int blackPoints = 0;
    private Color lightSquareColor;
    private Color darkSquareColor;
    private Color pieceColor;

    private int[] lastMove = null;
    private Stack<Move> moveHistory = new Stack<>();
    private boolean[][] whiteKingMoved = {{false}}; // Track if white king has moved
    private boolean[][] blackKingMoved = {{false}}; // Track if black king has moved
    private boolean[][] whiteRookMoved = {{false, false}}; // Track if white rooks have moved (left, right)
    private boolean[][] blackRookMoved = {{false, false}}; // Track if black rooks have moved (left, right)

    public ChessGame(String theme) {
        switch (theme) {
            case "Classic":
                lightSquareColor = new Color(240, 217, 181);
                darkSquareColor = new Color(181, 136, 99);
                pieceColor = Color.BLACK;
                break;
            case "Modern":
                lightSquareColor = new Color(232, 235, 239);
                darkSquareColor = new Color(125, 135, 150);
                pieceColor = Color.BLACK;
                break;
            case "Dark":
                lightSquareColor = new Color(64, 64, 64);
                darkSquareColor = new Color(32, 32, 32);
                pieceColor = Color.WHITE;
                break;
            default:
                lightSquareColor = Color.WHITE;
                darkSquareColor = Color.GRAY;
                pieceColor = Color.BLACK;
        }

        JFrame frame = new JFrame("Chess Game - " + theme + " Theme");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel boardPanel = new JPanel(new GridLayout(SIZE, SIZE));
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                squares[row][col] = new JButton(INITIAL_POSITIONS[row][col]);
                squares[row][col].setFont(new Font("Serif", Font.BOLD, 40));
                squares[row][col].setBackground((row + col) % 2 == 0 ? lightSquareColor : darkSquareColor);
                squares[row][col].setForeground(pieceColor);
                int r = row, c = col;
                squares[row][col].addActionListener(e -> handleClick(r, c));
                boardPanel.add(squares[row][col]);
            }
        }

        frame.add(boardPanel, BorderLayout.CENTER);

        JButton undoButton = new JButton("Undo");
        undoButton.setFont(new Font("Arial", Font.BOLD, 16));
        undoButton.setBackground(new Color(52, 152, 219));
        undoButton.setForeground(Color.WHITE);
        undoButton.setFocusPainted(false);
        undoButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        undoButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        undoButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                undoButton.setBackground(new Color(41, 128, 185));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                undoButton.setBackground(new Color(52, 152, 219));
            }
        });

        undoButton.addActionListener(e -> undoLastMove());
        frame.add(undoButton, BorderLayout.SOUTH);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
    }

    private void handleClick(int row, int col) {
        if (selectedRow == -1 && selectedCol == -1) {
            if (!squares[row][col].getText().isEmpty() && isCorrectTurn(row, col)) {
                selectedRow = row;
                selectedCol = col;
                squares[row][col].setBackground(Color.YELLOW);
                showValidMoves(row, col);
            }
        } else {
            if (isValidMove(selectedRow, selectedCol, row, col)) {
                
                // --- SAVE STATE (for reverting illegal moves) ---
                String[][] boardSnapshot = new String[SIZE][SIZE];
                for (int i = 0; i < SIZE; i++) {
                    for (int j = 0; j < SIZE; j++) {
                        boardSnapshot[i][j] = squares[i][j].getText();
                    }
                }
                boolean wKMoved = whiteKingMoved[0][0];
                boolean bKMoved = blackKingMoved[0][0];
                boolean wRMovedL = whiteRookMoved[0][0];
                boolean wRMovedR = whiteRookMoved[0][1];
                boolean bRMovedL = blackRookMoved[0][0];
                boolean bRMovedR = blackRookMoved[0][1];

                Move move = new Move(selectedRow, selectedCol, row, col, 
                                   squares[selectedRow][selectedCol].getText(), 
                                   squares[row][col].getText());

                // --- EXECUTE MOVE TENTATIVELY ---
                if (isCastlingMove(selectedRow, selectedCol, row, col)) {
                    performCastling(selectedRow, selectedCol, row, col, move);
                }

                boolean enPassant = isEnPassant(selectedRow, selectedCol, row, col);
                if (enPassant) {
                    int capturedRow = whiteTurn ? row + 1 : row - 1;
                    squares[capturedRow][col].setText("");
                }

                updatePieceMovementStatus(selectedRow, selectedCol, row, col);
                movePiece(selectedRow, selectedCol, row, col);

                // --- VALIDATE SELF-CHECK ---
                if (isCheck(whiteTurn)) {
                    // ILLEGAL MOVE: Revert changes
                    for (int i = 0; i < SIZE; i++) {
                        for (int j = 0; j < SIZE; j++) {
                            squares[i][j].setText(boardSnapshot[i][j]);
                        }
                    }
                    whiteKingMoved[0][0] = wKMoved;
                    blackKingMoved[0][0] = bKMoved;
                    whiteRookMoved[0][0] = wRMovedL;
                    whiteRookMoved[0][1] = wRMovedR;
                    blackRookMoved[0][0] = bRMovedL;
                    blackRookMoved[0][1] = bRMovedR;
                    
                    JOptionPane.showMessageDialog(null, "Illegal Move: You cannot leave your King in check!");
                    resetBoardColors();
                    selectedRow = -1;
                    selectedCol = -1;
                    return;
                }

                // If valid, handle promotion *after* validation to avoid UI popup on illegal moves
                if (isPawnPromotion(row, col)) {
                    promotePawn(row, col);
                }

                String targetPiece = move.capturedPiece;
                if (!targetPiece.isEmpty()) {
                    int pieceValue = getPieceValue(targetPiece);
                    if (whiteTurn) {
                        whitePoints += pieceValue;
                    } else {
                        blackPoints += pieceValue;
                    }
                    JOptionPane.showMessageDialog(null, "Points Updated!\nWhite: " + whitePoints + "\nBlack: " + blackPoints);
                }

                moveHistory.push(move);

                // Check opponent status
                checkGameStatus(!whiteTurn);

                lastMove = new int[]{selectedRow, selectedCol, row, col};
                whiteTurn = !whiteTurn;
            }
            resetBoardColors();
            selectedRow = -1;
            selectedCol = -1;
        }
    }

    private void checkGameStatus(boolean isWhiteTurn) {
        boolean inCheck = isCheck(isWhiteTurn);
        boolean hasMoves = hasLegalMoves(isWhiteTurn);

        if (inCheck) {
            if (!hasMoves) {
                JOptionPane.showMessageDialog(null, (isWhiteTurn ? "White" : "Black") + " is in CHECKMATE! " + (isWhiteTurn ? "Black" : "White") + " wins!");
                System.exit(0);
            } else {
                JOptionPane.showMessageDialog(null, (isWhiteTurn ? "White" : "Black") + " is in CHECK!");
            }
        } else {
            if (!hasMoves) {
                JOptionPane.showMessageDialog(null, "Stalemate! The game is a DRAW.");
                System.exit(0);
            }
        }
    }

    private boolean hasLegalMoves(boolean isWhite) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (!squares[r][c].getText().isEmpty() && isCorrectTurn(r, c) == isWhite) {
                    for (int nr = 0; nr < SIZE; nr++) {
                        for (int nc = 0; nc < SIZE; nc++) {
                            if (isValidMove(r, c, nr, nc)) {
                                // Simulate move
                                String temp = squares[nr][nc].getText();
                                String startPiece = squares[r][c].getText();
                                
                                squares[nr][nc].setText(startPiece);
                                squares[r][c].setText("");

                                boolean stillCheck = isCheck(isWhite);

                                // Revert move
                                squares[r][c].setText(startPiece);
                                squares[nr][nc].setText(temp);

                                if (!stillCheck) return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    private void updatePieceMovementStatus(int startRow, int startCol, int endRow, int endCol) {
        String piece = squares[startRow][startCol].getText();
        if (piece.equals("♔")) {
            whiteKingMoved[0][0] = true;
        } else if (piece.equals("♚")) {
            blackKingMoved[0][0] = true;
        } else if (piece.equals("♖")) {
            if (startCol == 0) whiteRookMoved[0][0] = true; // Left rook
            if (startCol == 7) whiteRookMoved[0][1] = true; // Right rook
        } else if (piece.equals("♜")) {
            if (startCol == 0) blackRookMoved[0][0] = true; // Left rook
            if (startCol == 7) blackRookMoved[0][1] = true; // Right rook
        }
    }

    private boolean isCastlingMove(int startRow, int startCol, int endRow, int endCol) {
        String piece = squares[startRow][startCol].getText();
        if (!piece.equals("♔") && !piece.equals("♚")) return false;

        int rowDiff = Math.abs(endRow - startRow);
        int colDiff = Math.abs(endCol - startCol);

        // Castling involves moving the king two squares horizontally
        if (rowDiff == 0 && colDiff == 2) {
            // Determine if it's kingside or queenside castling
            int direction = (endCol > startCol) ? 1 : -1;
            int rookCol = (direction == 1) ? 7 : 0;
            
            // Check if the rook is still in its initial position
            String rook = squares[startRow][rookCol].getText();
            if (whiteTurn) {
                if (!rook.equals("♖")) return false;
                if (whiteKingMoved[0][0]) return false;
                if ((rookCol == 0 && whiteRookMoved[0][0]) || (rookCol == 7 && whiteRookMoved[0][1])) return false;
            } else {
                if (!rook.equals("♜")) return false;
                if (blackKingMoved[0][0]) return false;
                if ((rookCol == 0 && blackRookMoved[0][0]) || (rookCol == 7 && blackRookMoved[0][1])) return false;
            }

            // Check if squares between king and rook are empty
            int step = (direction == 1) ? 1 : -1;
            for (int col = startCol + step; col != rookCol; col += step) {
                if (!squares[startRow][col].getText().isEmpty()) {
                    return false;
                }
            }

            // Check if king is not in check and doesn't pass through check
            if (isCheck(whiteTurn)) return false;
            
            // Check intermediate squares for attack
            for (int col = startCol; col != endCol; col += step) {
                if (col != startCol && isSquareUnderAttack(startRow, col, whiteTurn)) {
                    return false;
                }
            }

            return true;
        }
        return false;
    }

    private boolean isSquareUnderAttack(int row, int col, boolean isWhite) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (!squares[r][c].getText().isEmpty() && isCorrectTurn(r, c) != isWhite) {
                    if (isValidMove(r, c, row, col)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void performCastling(int startRow, int startCol, int endRow, int endCol, Move move) {
        int direction = (endCol > startCol) ? 1 : -1;
        int rookCol = (direction == 1) ? 7 : 0;
        int newRookCol = (direction == 1) ? endCol - 1 : endCol + 1;

        // Set castling move information
        move.isCastlingMove = true;
        move.rookStartRow = startRow;
        move.rookStartCol = rookCol;
        move.rookEndRow = startRow;
        move.rookEndCol = newRookCol;
        move.rookPiece = squares[startRow][rookCol].getText();

        // Move the rook
        squares[startRow][newRookCol].setText(squares[startRow][rookCol].getText());
        squares[startRow][rookCol].setText("");
    }

    private void showValidMoves(int row, int col) {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (isValidMove(row, col, i, j)) {
                    squares[i][j].setBackground(new Color(144, 238, 144));
                }
            }
        }
    }

    private void undoLastMove() {
        if (!moveHistory.isEmpty()) {
            Move lastMove = moveHistory.pop();
            // Revert the move
            squares[lastMove.startRow][lastMove.startCol].setText(lastMove.movedPiece);
            squares[lastMove.endRow][lastMove.endCol].setText(lastMove.capturedPiece);

            // Revert castling if it was a castling move
            if (lastMove.isCastlingMove) {
                squares[lastMove.rookStartRow][lastMove.rookStartCol].setText(lastMove.rookPiece);
                squares[lastMove.rookEndRow][lastMove.rookEndCol].setText("");
            }

            // Switch turns back
            whiteTurn = !whiteTurn;

            // Reset board colors
            resetBoardColors();
        } else {
            JOptionPane.showMessageDialog(null, "No moves to undo!");
        }
    }

    private boolean isEnPassant(int startRow, int startCol, int endRow, int endCol) {
        String piece = squares[startRow][startCol].getText();
        if (!piece.equals("♙") && !piece.equals("♟")) return false;

        if (Math.abs(startCol - endCol) == 1 && squares[endRow][endCol].getText().isEmpty()) {
            if (lastMove != null) {
                int lastStartRow = lastMove[0];
                int lastEndRow = lastMove[2];
                int lastEndCol = lastMove[3];

                String lastPiece = squares[lastEndRow][lastEndCol].getText();
                if (lastPiece.equals("♙") || lastPiece.equals("♟")) {
                    if (Math.abs(lastStartRow - lastEndRow) == 2 && lastEndRow == startRow && lastEndCol == endCol) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isPawnPromotion(int row, int col) {
        String piece = squares[row][col].getText();
        return (piece.equals("♙") && row == 0) || (piece.equals("♟") && row == 7);
    }

    private void promotePawn(int row, int col) {
        String[] options = {"Queen", "Bishop", "Knight", "Rook"};
        int choice = JOptionPane.showOptionDialog(null, "Choose a piece to promote your pawn to:", "Pawn Promotion",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        String promotedPiece;
        switch (choice) {
            case 0: promotedPiece = whiteTurn ? "♕" : "♛"; break;
            case 1: promotedPiece = whiteTurn ? "♗" : "♝"; break;
            case 2: promotedPiece = whiteTurn ? "♘" : "♞"; break;
            case 3: promotedPiece = whiteTurn ? "♖" : "♜"; break;
            default: promotedPiece = whiteTurn ? "♕" : "♛";
        }
        squares[row][col].setText(promotedPiece);
    }

    private boolean isKingCaptured(int row, int col) {
        String targetPiece = squares[row][col].getText();
        return targetPiece.equals("♔") || targetPiece.equals("♚");
    }

    private boolean isCorrectTurn(int row, int col) {
        String piece = squares[row][col].getText();
        return (whiteTurn && piece.matches("[♙♖♘♗♕♔]")) || (!whiteTurn && piece.matches("[♟♜♞♝♛♚]"));
    }

    private boolean isValidMove(int startRow, int startCol, int endRow, int endCol) {
        String piece = squares[startRow][startCol].getText();
        if (piece.isEmpty()) return false;

        String targetPiece = squares[endRow][endCol].getText();
        if (!targetPiece.isEmpty() && isSameColor(piece, targetPiece)) return false;

        int rowDiff = Math.abs(endRow - startRow);
        int colDiff = Math.abs(endCol - startCol);

        switch (piece) {
            case "♙":
                if (startCol == endCol && endRow == startRow - 1 && targetPiece.isEmpty()) return true;
                if (startRow == 6 && startCol == endCol && endRow == 4 && targetPiece.isEmpty() && 
                    squares[startRow-1][startCol].getText().isEmpty()) return true;
                if (Math.abs(startCol - endCol) == 1 && endRow == startRow - 1 && !targetPiece.isEmpty()) return true;
                if (isEnPassant(startRow, startCol, endRow, endCol)) return true;
                break;
            case "♟":
                if (startCol == endCol && endRow == startRow + 1 && targetPiece.isEmpty()) return true;
                if (startRow == 1 && startCol == endCol && endRow == 3 && targetPiece.isEmpty() && 
                    squares[startRow+1][startCol].getText().isEmpty()) return true;
                if (Math.abs(startCol - endCol) == 1 && endRow == startRow + 1 && !targetPiece.isEmpty()) return true;
                if (isEnPassant(startRow, startCol, endRow, endCol)) return true;
                break;
            case "♖": case "♜":
                if (startRow == endRow || startCol == endCol) {
                    return isPathClear(startRow, startCol, endRow, endCol);
                }
                break;
            case "♘": case "♞":
                return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
            case "♗": case "♝":
                if (rowDiff == colDiff) {
                    return isPathClear(startRow, startCol, endRow, endCol);
                }
                break;
            case "♕": case "♛":
                if (rowDiff == colDiff || startRow == endRow || startCol == endCol) {
                    return isPathClear(startRow, startCol, endRow, endCol);
                }
                break;
            case "♔": case "♚":
                if (rowDiff <= 1 && colDiff <= 1) return true;
                if (rowDiff == 0 && colDiff == 2) {
                    return isCastlingMove(startRow, startCol, endRow, endCol);
                }
                break;
        }
        return false;
    }

    private boolean isPathClear(int startRow, int startCol, int endRow, int endCol) {
        int rowStep = Integer.compare(endRow, startRow);
        int colStep = Integer.compare(endCol, startCol);
        
        int currentRow = startRow + rowStep;
        int currentCol = startCol + colStep;
        
        while (currentRow != endRow || currentCol != endCol) {
            if (!squares[currentRow][currentCol].getText().isEmpty()) {
                return false;
            }
            currentRow += rowStep;
            currentCol += colStep;
        }
        return true;
    }

    private boolean isSameColor(String piece1, String piece2) {
        return (piece1.matches("[♙♖♘♗♕♔]") && piece2.matches("[♙♖♘♗♕♔]")) ||
               (piece1.matches("[♟♜♞♝♛♚]") && piece2.matches("[♟♜♞♝♛♚]"));
    }

    private void movePiece(int startRow, int startCol, int endRow, int endCol) {
        String piece = squares[startRow][startCol].getText();
        squares[endRow][endCol].setText(piece);
        squares[startRow][startCol].setText("");
    }

    private boolean isCheck(boolean forWhite) {
        int kingRow = -1, kingCol = -1;
        String kingSymbol = forWhite ? "♔" : "♚";

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (squares[row][col].getText().equals(kingSymbol)) {
                    kingRow = row;
                    kingCol = col;
                    break;
                }
            }
        }

        if (kingRow == -1) return true; // Should not happen, but effectively checkmate if king missing

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (!squares[row][col].getText().isEmpty() && isCorrectTurn(row, col) != forWhite) {
                    if (isValidMove(row, col, kingRow, kingCol)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isCheckmate(boolean forWhite) {
        if (!isCheck(forWhite)) return false;
        return !hasLegalMoves(forWhite);
    }

    private void resetBoardColors() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                squares[row][col].setBackground((row + col) % 2 == 0 ? lightSquareColor : darkSquareColor);
                squares[row][col].setForeground(pieceColor);
            }
        }
    }

    private int getPieceValue(String piece) {
        switch (piece) {
            case "♙": case "♟": return 1;
            case "♘": case "♞": return 3;
            case "♗": case "♝": return 3;
            case "♖": case "♜": return 5;
            case "♕": case "♛": return 9;
            case "♔": case "♚": return 0;
            default: return 0;
        }
    }

    public static void main(String[] args) {
        String theme = args.length > 0 ? args[0] : "Classic";
        new ChessGame(theme);
    }
}