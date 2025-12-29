# Chess Master ♟️

A robust, feature-rich Chess game built with **Java** and **Swing**. This application implements standard chess rules including strict move validation, castling, en passant, pawn promotion, and comprehensive check/checkmate/stalemate detection.

![Chess Master Poster](Chess.jpeg)

## 🚀 Features

*   **Complete Chess Logic**: Fully implements standard rules for all pieces.
*   **Strict Move Validation**: prevents "Kingside suicide" (moving into check), moving pinned pieces, and illegal castling.
*   **Game Status Detection**:
    *   **Check**: Visual and textual alerts.
    *   **Checkmate**: Ends the game with a win/loss announcement.
    *   **Stalemate**: Correctly identifies draw conditions when the King is safe but no legal moves exist.
*   **Special Moves**:
    *   **Castling** (Kingside & Queenside).
    *   **En Passant**.
    *   **Pawn Promotion** (GUI dialog to choose Queen, Rook, Bishop, or Knight).
*   **Themes**: Switch between **Classic**, **Modern**, and **Dark** visual themes.
*   **Undo Functionality**: Revert moves to correct mistakes or analyze plays.
*   **Score Tracking**: Real-time point calculation based on captured pieces.

## 🛠️ Tech Stack

*   **Language**: Java (JDK 8+)
*   **GUI Framework**: Java Swing / AWT
*   **Logic**: Custom strict-validation engine

## 📦 Installation & Run

### Prerequisites
*   Java Development Kit (JDK) installed on your system.

### Steps to Run

1.  **Clone the Repository**
    ```bash
    git clone https://github.com/yourusername/ChessMaster.git
    cd ChessMaster
    ```

2.  **Compile the Project**
    Navigate to the source directory (where `StartMenu.java` is located):
    ```bash
    javac *.java
    ```

3.  **Run the Game**
    Execute the main class:
    ```bash
    java StartMenu
    ```

## 🎮 How to Play

1.  **Start Menu**: Click "Start Game" to begin or "Rules of Chess" to learn the basics.
2.  **Theme Selection**: Choose your preferred board aesthetic.
3.  **Movement**:
    *   Click a piece to select it (highlighted in yellow).
    *   Valid moves will be highlighted in green light.
    *   Click a target square to move.
4.  **Winning**: Checkmate your opponent's King!

## 📸 Screenshots

*(Add screenshots of your Classic, Modern, and Dark themes here)*

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📜 License

This project is open-source and available under the [MIT License](LICENSE).
