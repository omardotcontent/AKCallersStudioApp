package me.omaromar93.akcallersstudioapp.Utilities;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.stage.Window;
import me.omaromar93.akcallersstudioapp.LoadingController;
import me.omaromar93.akcallersstudioapp.MainController;
import me.omaromar93.akcallersstudioapp.Utilities.Channels.Message;
import me.omaromar93.akcallersstudioapp.Utilities.Channels.MessagesManager;
import me.omaromar93.akcallersstudioapp.Utilities.Encrypting.Key;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.Socket;
import java.security.*;
import java.util.*;

public final class ServerManager {

    public static ServerManager INSTANCE;
    private Window stage;
    private volatile boolean first;
    private volatile Object response;
    private final Key key;
    private Socket socket;
    private ObjectOutputStream out;
    private volatile boolean isReconnecting = false;
    private final int port;
    private final String host;

    private final static ByteArrayOutputStream bos = new ByteArrayOutputStream();
    final ObjectOutputStream oos;

    {
        try {
            oos = new ObjectOutputStream(bos);
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }


    public ServerManager(final String host, final int port) {
        INSTANCE = this;
        first = false;
        key = new Key();
        this.host = host;
        this.port = port;
        connectToServer(host, port);
    }

    public void sendMessage(final Object message) {
        try {
            out.writeObject(encryptObject(message));
        } catch (final IOException e) {
            onConnectionLost();
        }
    }

    private void readMessage(final Object message) {
        if (!first) {
            key.setupServerPublicKey((PublicKey) message);
            System.out.println("Exchanged public keys");
            first = true;
            LoadingController.INSTANCE.onConnectionSuccess();
            return;
        }
        response = decryptObject(message);
        synchronized (this) {
            notifyAll();
        }
        commitCommand((String) response);
    }

    private void commitCommand(final String response) {
        final String[] parts = response.split(" ");
        final String cmd = parts[0];
        switch (cmd) {
            case "messageRecieve" -> {
                final int id = Integer.parseInt(parts[1]);
                final String username = parts[2];
                final int unique_id = Integer.parseInt(parts[3]);
                final String[] messagen = new String[parts.length - 4];
                System.arraycopy(parts, 4, messagen, 0, parts.length - 4);
                final String message = String.join(" ", messagen);
                if (ClientManager.INSTANCE.getCurrentChannelID() == Integer.parseInt(parts[1])) {
                    MainController.INSTANCE.addMessage(id, username, System.currentTimeMillis(), message, unique_id);
                } else {
                    AppCore.INSTANCE.sendNotification((Stage) stage, username, message);
                }
            }
            case "alert" -> {
                final String[] messagen = new String[parts.length - 1];
                System.arraycopy(parts, 1, messagen, 0, parts.length - 1);
                final String message = String.join(" ", messagen);
                System.out.println(message);
                Platform.runLater(() -> {
                    final Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("AKCallers Studio App");
                    alert.setHeaderText("Server Alert!");
                    alert.setContentText(message);
                    alert.show();
                });
            }

            case "messageDeletion" -> {
                final Message message = MessagesManager.getMessageByUniqueID(Integer.parseInt(parts[1]));
                assert message != null;
                if(ClientManager.INSTANCE.getCurrentChannelID() == message.id()) {
                    MainController.INSTANCE.removeChatMessage(message.unique_id());
                }
            }
        }
    }

    public synchronized Object sendAndGet(final String message) {
        sendMessage(message);

        try {
            wait();
        } catch (final InterruptedException ignored) {
        }

        return response;
    }

    private byte[] serializeObject(final Object obj) throws IOException {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (final ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
            return baos.toByteArray();
        }
    }

    private Object deserializeObject(final byte[] data) throws IOException, ClassNotFoundException {
        final ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (final ObjectInputStream ois = new ObjectInputStream(bais)) {
            return ois.readObject();
        }
    }

    private byte[] encryptObject(final Object obj) {
        try {
            final KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256);
            final SecretKey aesKey = keyGen.generateKey();

            final byte[] serializedObject = serializeObject(obj);

            final Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
            final byte[] iv = new byte[12];
            new SecureRandom().nextBytes(iv);
            final GCMParameterSpec gcmSpec = new GCMParameterSpec(16 * 8, iv);
            aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec);
            final byte[] encryptedObject = aesCipher.doFinal(serializedObject);

            final Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            rsaCipher.init(Cipher.ENCRYPT_MODE, key.getServerPublicKey());
            final byte[] encryptedAesKey = rsaCipher.doFinal(aesKey.getEncoded());

            final byte[] combinedPayload = new byte[encryptedAesKey.length + iv.length + encryptedObject.length];
            System.arraycopy(encryptedAesKey, 0, combinedPayload, 0, encryptedAesKey.length);
            System.arraycopy(iv, 0, combinedPayload, encryptedAesKey.length, iv.length);
            System.arraycopy(encryptedObject, 0, combinedPayload, encryptedAesKey.length + iv.length, encryptedObject.length);

            return combinedPayload;
        } catch (final Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Object decryptObject(final Object encryptedPayload) {
        try {
            final byte[] combinedPayload = (byte[]) encryptedPayload,
                    encryptedAesKey = new byte[256];
            System.arraycopy(combinedPayload, 0, encryptedAesKey, 0, 256);

            final Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            rsaCipher.init(Cipher.DECRYPT_MODE, key.getPrivateKey());
            final byte[] aesKeyBytes = rsaCipher.doFinal(encryptedAesKey),
                    iv = new byte[12];
            System.arraycopy(combinedPayload, 256, iv, 0, 12);

            final int objectStart = 256 + 12;
            final byte[] encryptedObject = new byte[combinedPayload.length - objectStart];
            System.arraycopy(combinedPayload, objectStart, encryptedObject, 0, encryptedObject.length);

            final Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
            aesCipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(aesKeyBytes, "AES"), new GCMParameterSpec(16 * 8, iv));

            final byte[] decryptedObjectBytes = aesCipher.doFinal(encryptedObject);
            return deserializeObject(decryptedObjectBytes);
        } catch (final Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void setCurrentStage(final Window stage) {
        this.stage = stage;
    }

    private synchronized void connectToServer(final String host, final int port) {
        first = false;
        try {
            socket = new Socket(host, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            final ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            out.writeObject(key.getPublicKey());

            new Thread(() -> {
                while (!socket.isClosed()) {
                    try {
                        final Object message = in.readObject();
                        readMessage(message);
                    } catch (final IOException | ClassNotFoundException e) {
                        System.out.println("Server Disconnected..");
                        onConnectionLost();
                        return;
                    }
                }
                onConnectionLost();
            }).start();
        } catch (final IOException e) {
            onConnectionLost();
        }
    }

    private void reconnectToServer() {
        if (isReconnecting || (socket != null && socket.isConnected())) return;
        isReconnecting = true;
        System.out.println("Attempting to reconnect...");
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (socket == null || socket.isClosed()) {
                    connectToServer(host, port);
                    if (socket != null && socket.isConnected()) {
                        isReconnecting = false;
                        System.out.println("Reconnected to the server");
                        cancel();
                    }
                    return;
                }
                cancel();
            }
        }, 0, 1000);
    }

    private void onConnectionLost() {
        if (socket != null && socket.isConnected()) {
            try {
                socket.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        if (stage != null) {
            AnimationManager.INSTANCE.playToNode(
                    List.of("fade", "scaleX", "scaleY", "blur"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_IN),
                    List.of(1f, 1f, 1f, 0f), List.of(0f, 1.5f, 1.5f, 100f),
                    stage.getScene().getRoot(),
                    1,
                    0, () -> AppCore.INSTANCE.changeScene((Stage) stage, "/Pages/loading.fxml", false));
        }
        reconnectToServer();
    }

    public boolean isValidUser(final String email, final String password) {
        final String response = (String) sendAndGet("logincheck " + email + " " + password);
        return "Login successful".equals(response);
    }

    public String getDisplayname(final String email) {
        return (String) sendAndGet("getDisplayName " + email);
    }

    public String getUsername(final String email) {
        return (String) sendAndGet("getUsername " + email);
    }

    public List<String> getChannels() {
        final String response = (String) sendAndGet("getChannels");
        return List.of(response.replace("[", "")
                .replace("]", "")
                .replace(" ", "")
                .split(","));
    }

    public List<String> getMessages(final int id) {
        final String response = (String) sendAndGet("getMessages " + id);
        return List.of(response.replace("[", "")
                .replace("]", "")
                .split("\\|"));
    }

    public void sendChannelMessage(final String message, final String username, final int id) {
        sendMessage("sendChannelMessage %d %s %s"
                .formatted(id, username, message));
    }

    public void deleteMessage(final int unique_id) {
        sendMessage("deleteMessage %d "
                .formatted(unique_id));
    }
}