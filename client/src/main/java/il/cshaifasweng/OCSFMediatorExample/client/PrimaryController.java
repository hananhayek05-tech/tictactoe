package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.client.MessageEvent;
import il.cshaifasweng.OCSFMediatorExample.entities.Message;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;

public class PrimaryController {

    @FXML private Label statusLabel;
    @FXML private Label roleLabel;
    @FXML private Button moveButton;

    // 3x3 buttons
    @FXML private Button b00; @FXML private Button b01; @FXML private Button b02;
    @FXML private Button b10; @FXML private Button b11; @FXML private Button b12;
    @FXML private Button b20; @FXML private Button b21; @FXML private Button b22;

    private void styleButton(Button b) {
        b.setPrefSize(110, 110);
        b.setStyle("""
        -fx-font-size: 36px;
        -fx-font-weight: bold;
        -fx-background-color: #ffb3d9;
        -fx-text-fill: #800040;
        -fx-background-radius: 18;
        """);
    }

    private String mySymbol = "?";
    private boolean myTurn = false;

    @FXML
    void initialize() {
        styleButton(b00); styleButton(b01); styleButton(b02);
        styleButton(b10); styleButton(b11); styleButton(b12);
        styleButton(b20); styleButton(b21); styleButton(b22);

        EventBus.getDefault().register(this);

        // חיבור כמו במעבדה
        try {
            SimpleClient.getClient().openConnection();
            SimpleClient.getClient().sendToServer("add client");
        } catch (IOException e) {
            e.printStackTrace();
        }

        // join game
        SimpleClient.getClient().joinGame();

        Platform.runLater(() -> {
            statusLabel.setText("Waiting for server...");
            roleLabel.setText("Role: ?");
            setBoardDisabled(true);
            moveButton.setDisable(true);
        });
    }

    @FXML
    private void sendWarning() {
        try {
            SimpleClient.getClient().sendToServer("#warning");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // אופציונלי: כפתור "Make Move" לא חובה — אצלך כבר קיים, נשאיר אותו רק להצגה
    @FXML
    private void makeMove() {
        // לא עושה כלום; המהלך קורה בלחיצה על תא בלוח
    }

    // לחיצות על תאי הלוח
    @FXML private void click00(){ Clicked(0,0); }
    @FXML private void click01(){ Clicked(0,1); }
    @FXML private void click02(){ Clicked(0,2); }
    @FXML private void click10(){ Clicked(1,0); }
    @FXML private void click11(){ Clicked(1,1); }
    @FXML private void click12(){ Clicked(1,2); }
    @FXML private void click20(){ Clicked(2,0); }
    @FXML private void click21(){ Clicked(2,1); }
    @FXML private void click22(){ Clicked(2,2); }

    private void Clicked(int r, int c) {
        if (!myTurn) return;
        SimpleClient.getClient().sendMove(r, c);
    }

    private Button getCell(int r, int c) {
        if (r==0 && c==0) return b00;
        if (r==0 && c==1) return b01;
        if (r==0 && c==2) return b02;
        if (r==1 && c==0) return b10;
        if (r==1 && c==1) return b11;
        if (r==1 && c==2) return b12;
        if (r==2 && c==0) return b20;
        if (r==2 && c==1) return b21;
        return b22;
    }

    private void setBoardDisabled(boolean disabled) {
        b00.setDisable(disabled);
        b01.setDisable(disabled);
        b02.setDisable(disabled);
        b10.setDisable(disabled);
        b11.setDisable(disabled);
        b12.setDisable(disabled);
        b20.setDisable(disabled);
        b21.setDisable(disabled);
        b22.setDisable(disabled);
    }

    private void updateRoleAndTurnUI() {
        String turnText = myTurn ? "Your turn" : "Not your turn";
        roleLabel.setText("Role: " + mySymbol + " | " + turnText);
        moveButton.setDisable(!myTurn);
        setBoardDisabled(!myTurn);
    }

    // ====== EventBus handlers ======

    @Subscribe
    public void onMessageEvent(MessageEvent event) {
        Message m = event.getMessage();

        if ("GAME_STATE".equals(m.getmessType())) {
            Platform.runLater(() -> statusLabel.setText(m.getText()));
            return;
        }

        if ("ASSIGN_ROLE".equals(m.getmessType())) {
            mySymbol = (m.getplayerSymbol() == null ? "?" : m.getplayerSymbol());
            myTurn = m.isYourTurn();
            Platform.runLater(this::updateRoleAndTurnUI);
            return;
        }

        if ("BOARD_UPDATE".equals(m.getmessType())) {
            int r = m.getRowIndex();
            int c = m.getColIndex();
            String sym = m.getplayerSymbol();
            if (r >= 0 && c >= 0 && sym != null) {
                Platform.runLater(() -> {
                    Button cell = getCell(r,c);
                    if (cell.getText() == null || cell.getText().isEmpty()) {
                        cell.setText(sym);
                        cell.setDisable(true); // תא תפוס
                    }
                });
            }
            return;
        }

        if ("GAME_OVER".equals(m.getmessType())) {
            Platform.runLater(() -> {
                statusLabel.setText(m.getText());
                myTurn = false;
                updateRoleAndTurnUI();
                // ננעל הכל
                setBoardDisabled(true);
            });
        }
    }

    @Subscribe
    public void onWarningEvent(WarningEvent event) {
        Platform.runLater(() -> statusLabel.setText("Warning: " + event.getWarning().getMessage()));
    }
}
