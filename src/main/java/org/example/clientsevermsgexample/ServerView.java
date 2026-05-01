package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

public class ServerView implements Initializable {

    @FXML private Button button_send;
    @FXML private TextField tf_message;
    @FXML private VBox vbox_messages;
    @FXML private ScrollPane sp_main;

    private DataOutputStream dos;
    private volatile boolean running = true;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        button_send.setDisable(true);
        button_send.setOnAction(e -> sendMessage());
        tf_message.setOnAction(e -> sendMessage());

        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(6666)) {
                appendMessage("Waiting for client to connect...", false, true);
                Socket clientSocket = serverSocket.accept();
                appendMessage("Client connected!", false, true);

                DataInputStream dis = new DataInputStream(clientSocket.getInputStream());
                dos = new DataOutputStream(clientSocket.getOutputStream());

                Platform.runLater(() -> button_send.setDisable(false));

                while (running) {
                    try {
                        String msg = dis.readUTF();
                        appendMessage(msg, false, false);
                    } catch (Exception e) {
                        if (running) appendMessage("Connection closed.", false, true);
                        break;
                    }
                }
            } catch (Exception e) {
                appendMessage("Server error: " + e.getMessage(), false, true);
            }
        }, "server-accept-thread").start();
    }

    private void sendMessage() {
        String text = tf_message.getText().trim();
        if (text.isEmpty() || dos == null) return;
        try {
            dos.writeUTF(text);
            dos.flush();
            appendMessage(text, true, false);
            tf_message.clear();
        } catch (Exception e) {
            appendMessage("Send error: " + e.getMessage(), false, true);
        }
    }

    private void appendMessage(String text, boolean mine, boolean isSystem) {
        Platform.runLater(() -> {
            Label lbl = new Label(isSystem ? "[" + text + "]" : text);
            lbl.setWrapText(true);
            lbl.setMaxWidth(320);
            lbl.setPadding(new Insets(6, 10, 6, 10));

            if (isSystem) {
                lbl.setStyle("-fx-text-fill: gray; -fx-font-style: italic; -fx-font-size: 11;");
            } else if (mine) {
                lbl.setStyle("-fx-background-color: #DCF8C6; -fx-background-radius: 10; -fx-font-size: 13;");
            } else {
                lbl.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-font-size: 13;");
            }

            HBox row = new HBox(lbl);
            row.setPadding(new Insets(4, 8, 4, 8));
            if (isSystem) row.setAlignment(Pos.CENTER);
            else if (mine) row.setAlignment(Pos.CENTER_RIGHT);
            else row.setAlignment(Pos.CENTER_LEFT);

            vbox_messages.getChildren().add(row);
            sp_main.layout();
            sp_main.setVvalue(1.0);
        });
    }
}
