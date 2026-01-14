package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.Message;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;
import il.cshaifasweng.OCSFMediatorExample.client.ocsf.ObservableClient;
import org.greenrobot.eventbus.EventBus;

import java.io.IOException;


public class SimpleClient extends ObservableClient {

    private static SimpleClient client = null;

    private SimpleClient(String host, int port) {
        super(host, port);
    }

    public static SimpleClient getClient() {
        if (client == null) {
            client = new SimpleClient("localhost", 3000);
        }
        return client;
    }

    public void joinGame() {
        try {
            System.out.println("CLIENT sending JOIN Message");
            sendToServer(new Message("JOIN"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendMove(int r, int c) {
        try {
            il.cshaifasweng.OCSFMediatorExample.entities.Message mess =
                    new il.cshaifasweng.OCSFMediatorExample.entities.Message("MOVE");
            mess.setRowIndex(r);
            mess.setColIndex(c);
            sendToServer(mess);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void handleMessageFromServer(Object msg) {

        if (msg instanceof Warning) {
            EventBus.getDefault().post(new WarningEvent((Warning) msg));
            return;
        }

        if (msg instanceof Message) {
            EventBus.getDefault().post(new MessageEvent((Message) msg));
            return;
        }

        System.out.println(msg.toString());
    }
}
