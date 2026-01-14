package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class Message implements Serializable {
    private String messType;     // JOIN, MOVE, ASSIGN_ROLE, GAME_STATE, BOARD_UPDATE, GAME_OVER
    private String text;         // הודעת מצב
    private int rowIndex = -1;
    private int colIndex = -1;
    private String playerSymbol; // "X" / "O"
    private boolean yourTurn;

    public Message(String messType) {
        this.messType = messType;
    }

    public String getmessType() { return messType; }
    public void setmessType(String messType) { this.messType = messType; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public int getRowIndex() { return rowIndex; }
    public void setRowIndex(int rowIndex) { this.rowIndex = rowIndex; }

    public int getColIndex() { return colIndex; }
    public void setColIndex(int colIndex) { this.colIndex = colIndex; }

    public String getplayerSymbol() { return playerSymbol; }
    public void setplayerSymbol(String playerSymbol) { this.playerSymbol = playerSymbol; }

    public boolean isYourTurn() { return yourTurn; }
    public void setYourTurn(boolean yourTurn) { this.yourTurn = yourTurn; }

    @Override
    public String toString() {
        return "Message{type=" + messType +
                ", text=" + text +
                ", row=" + rowIndex +
                ", col=" + colIndex +
                ", symbol=" + playerSymbol +
                ", yourTurn=" + yourTurn +
                "}";
    }
}
