package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.Message;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;

import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.SubscribedClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class SimpleServer extends AbstractServer {

    private final List<SubscribedClient> SubscribersList = new ArrayList<>();

    private ConnectionToClient player1 = null;
    private ConnectionToClient player2 = null;

    private final char[][] board = new char[3][3];
    private boolean xTurn = true; // X מתחיל
    private boolean gameActive = false;

    public SimpleServer(int port) {
        super(port);
        clearBoard();
    }

    private void clearBoard() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) board[r][c] = ' ';
        }
        xTurn = true;
        gameActive = false;
    }

    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {

        // --- הודעות Message (TicTacToe) ---
        if (msg instanceof Message) {
            Message m = (Message) msg;

            if ("JOIN".equals(m.getmessType())) {
                handleJoin(client);
                return;
            }

            if ("MOVE".equals(m.getmessType())) {
                handleMove(client, m);
                return;
            }

            // אם הגיע משהו אחר — אפשר להתעלם/להדפיס
            System.out.println("Server got Message: " + m);
            return;
        }

        // --- מימוש המעבדה המקורי (Warning + subscribe strings) ---
        String msgString = msg.toString();

        if (msgString.startsWith("#warning")) {
            Warning warning = new Warning("Warning from server!");
            try {
                client.sendToClient(warning);
                System.out.format("Sent warning to client %s\n", client.getInetAddress().getHostAddress());
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else if (msgString.startsWith("add client")) {
            SubscribedClient connection = new SubscribedClient(client);
            SubscribersList.add(connection);
            try {
                client.sendToClient("client added successfully");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else if (msgString.startsWith("remove client")) {
            SubscribersList.removeIf(sc -> sc.getClient().equals(client));
        }
    }

    private void handleJoin(ConnectionToClient client) {
        // שחקן ראשון
        if (player1 == null) {
            player1 = client;
            sendGameState(client, "Waiting for another player...");
            return;
        }

        // שחקן שני
        if (player2 == null && client != player1) {
            player2 = client;
            gameActive = true;

            // Assign roles
            Message role1 = new Message("ASSIGN_ROLE");
            role1.setplayerSymbol("X");
            role1.setYourTurn(true);

            Message role2 = new Message("ASSIGN_ROLE");
            role2.setplayerSymbol("O");
            role2.setYourTurn(false);

            // State
            Message started = new Message("GAME_STATE");
            started.setText("Game started! X begins.");

            try {
                player1.sendToClient(role1);
                player2.sendToClient(role2);
                player1.sendToClient(started);
                player2.sendToClient(started);

                // send initial board
                sendBoardUpdate(-1, -1, null);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        // כבר מלא
        sendGameState(client, "Game is full.");
    }

    private void handleMove(ConnectionToClient client, Message m) {
        if (!gameActive || player1 == null || player2 == null) {
            sendGameState(client, "Game not ready yet.");
            return;
        }

        String expectedSymbol = xTurn ? "X" : "O";
        ConnectionToClient expectedClient = xTurn ? player1 : player2;

        if (client != expectedClient) {
            sendGameState(client, "Not your turn.");
            return;
        }

        int r = m.getRowIndex();
        int c = m.getColIndex();

        if (r < 0 || r > 2 || c < 0 || c > 2) {
            sendGameState(client, "Invalid cell.");
            return;
        }

        if (board[r][c] != ' ') {
            sendGameState(client, "Cell already taken.");
            return;
        }

        // apply move
        board[r][c] = expectedSymbol.charAt(0);

        // broadcast board update
        sendBoardUpdate(r, c, expectedSymbol);

        // check end
        if (checkWin(expectedSymbol.charAt(0))) {
            gameActive = false;
            sendGameOver(expectedSymbol + " wins!");
            return;
        }

        if (isBoardFull()) {
            gameActive = false;
            sendGameOver("Tie!");
            return;
        }

        // switch turn
        xTurn = !xTurn;

        // update turn flags via ASSIGN_ROLE (reuse same message type)
        Message t1 = new Message("ASSIGN_ROLE");
        t1.setplayerSymbol("X");
        t1.setYourTurn(xTurn); // אם עכשיו X תורו אז true אחרת false

        Message t2 = new Message("ASSIGN_ROLE");
        t2.setplayerSymbol("O");
        t2.setYourTurn(!xTurn);

        try {
            player1.sendToClient(t1);
            player2.sendToClient(t2);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendGameState(ConnectionToClient client, String text) {
        Message reply = new Message("GAME_STATE");
        reply.setText(text);
        try {
            client.sendToClient(reply);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendBoardUpdate(int r, int c, String symbol) {
        // נשלח לכל שחקן מה עודכן (תא+סימן) + אפשר גם טקסט
        Message upd = new Message("BOARD_UPDATE");
        upd.setRowIndex(r);
        upd.setColIndex(c);
        upd.setplayerSymbol(symbol);
        upd.setText("Board updated");

        try {
            if (player1 != null) player1.sendToClient(upd);
            if (player2 != null) player2.sendToClient(upd);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendGameOver(String text) {
        Message over = new Message("GAME_OVER");
        over.setText(text);
        try {
            if (player1 != null) player1.sendToClient(over);
            if (player2 != null) player2.sendToClient(over);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean isBoardFull() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) if (board[r][c] == ' ') return false;
        }
        return true;
    }

    private boolean checkWin(char s) {
        // rows
        for (int r = 0; r < 3; r++) {
            if (board[r][0] == s && board[r][1] == s && board[r][2] == s) return true;
        }
        // cols
        for (int c = 0; c < 3; c++) {
            if (board[0][c] == s && board[1][c] == s && board[2][c] == s) return true;
        }
        // diagonals
        if (board[0][0] == s && board[1][1] == s && board[2][2] == s) return true;
        return board[0][2] == s && board[1][1] == s && board[2][0] == s;
    }
}
