package me.omaromar93.akcallersstudioapp;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import me.omaromar93.akcallersstudioapp.Utilities.*;
import me.omaromar93.akcallersstudioapp.Utilities.Channels.ChannelManager;
import me.omaromar93.akcallersstudioapp.Utilities.Channels.Message;
import me.omaromar93.akcallersstudioapp.Utilities.Channels.MessagesManager;
import me.omaromar93.akcallersstudioapp.Utilities.Data.Data;
import me.omaromar93.akcallersstudioapp.Utilities.Data.DataManager;
import org.controlsfx.control.PopOver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MainController {

    @FXML
    private BorderPane main;

    @FXML
    private Text dn;

    @FXML
    private Text un;

    @FXML
    private HBox profilebar;

    @FXML
    private VBox channels;

    @FXML
    private VBox chat;

    @FXML
    private Text channelname;

    @FXML
    private Button settings;

    @FXML
    private TextArea TextBox;

    @FXML
    private ScrollPane scroll;

    @FXML
    private ImageView Emoji;

    @FXML
    private Button EmojiButton;

    @FXML
    private TilePane addedImages;

    static final PopOver popOver = new PopOver();


    static final PopOver emojiPopOver = new PopOver();

    private static final Clipboard clipboard = Clipboard.getSystemClipboard();
    private static final ClipboardContent content = new ClipboardContent();

    List<File> files = null;

    private static final ExecutorService executor = Executors.newFixedThreadPool(10);

    static final Pattern p = Pattern.compile("(?<scheme>[a-zA-Z][a-zA-Z0-9+.-]+)://(?:(?<username>[^\\s:@/]+)(?::(?<passwd>[^\\s:@/]*))?@)?(?<host>(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}|(?:\\d{1,3}\\.){3}\\d{1,3}|[a-fA-F0-9:]+:[a-fA-F0-9:]+)(?<port>:\\d+)?(?<path>/[^\\s?#]*)?(?<query>\\?[^\\s#]*)?(?<fragment>#\\S*)?");

    static final HBox profile;

    static {
        try {
            profile = FXMLLoader.load(Objects.requireNonNull(MainController.class.getResource("/Pages/userprofile.fxml")));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static final VBox imagePreview;

    static {
        try {
            imagePreview = FXMLLoader.load(Objects.requireNonNull(MainController.class.getResource("/Pages/imagePreview.fxml")));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void setupPopOver(final PopOver popOver) {
        popOver.setAutoFix(true);
        popOver.setAutoHide(true);
        popOver.setHideOnEscape(true);
        popOver.setDetachable(false);
        popOver.setCornerRadius(20);
        popOver.setArrowSize(0);
    }

    public void removeChatMessage(final int unique_id) {
        for (final Node message : chat.getChildren()) {
            final VBox msg = (VBox) message;
            if (msg.getChildren().get(1).getId().equalsIgnoreCase(String.valueOf(unique_id))) {
                Platform.runLater(() -> chat.getChildren().remove(message));
                return;
            }
        }
    }

    private void setupEmojiPopOver() {
        emojiPopOver.setTitle("Emojis");

        final TilePane emojiPane = new TilePane();
        emojiPane.setPrefColumns(10);
        emojiPane.setTileAlignment(Pos.CENTER);

        final List<String> emojis = Arrays.asList(
                "😀", "😁", "😂", "🤣", "😃", "😄", "😅", "😆", "😉", "😊", "😋", "😎", "😍", "😘", "🥰",
                "😗", "😙", "🥲", "😚", "🙂", "🤗", "🤩", "🤔", "🫡", "🤨", "😐", "😑", "😶", "🫥",
                "😶‍🌫️", "🙄", "😏", "😣", "😥", "😮", "🤐", "😯", "😪", "😫", "🥱", "😴", "😌", "😛",
                "😜", "😝", "🤤", "😒", "😓", "😔", "😕", "🫤", "🙃", "🫠", "🤑", "😲", "☹", "🙁", "😖",
                "😞", "😟", "😤", "😢", "😭", "😦", "😧", "😨", "😩", "🤯", "😬", "😮‍💨", "😰", "😱", "🥵",
                "🥶", "😳", "🤪", "😵", "😵‍💫", "🥴", "😠", "😡", "🤬", "😷", "🤒", "🤕", "🤢", "🤮", "🤧",
                "😇", "🥳", "🥸", "🥺", "🥹", "🤠", "🤡", "🤥", "🫨", "🤫", "🤭", "🫢", "🫣", "🧐", "🤓",
                "😈", "👿", "👹", "👺", "💀", "☠", "👻", "👽", "👾", "🤖", "💩", "😺", "😸", "😹", "😻",
                "😼", "😽", "🙀", "😿", "😾", "🙈", "🙉", "🙊", "🐵", "🐶", "🐺", "🐱", "🦁", "🐯", "🦒",
                "🦊", "🦝", "🐮", "🐷", "🐗", "🐭", "🐹", "🐰", "🐻", "🐻‍❄️", "🐨", "🐼", "🐸", "🦓", "🐴",
                "🫎", "🫏", "🦄", "🐔", "🐲", "🐽", "🐾", "🐒", "🦍", "🦧", "🦮", "🐩", "🐕", "🐈", "🐈‍⬛",
                "🐅", "🐆", "🐎", "🦌", "🦬", "🦛", "🐂", "🐃", "🐄", "🐖", "🐏", "🐑", "🐐", "🐪", "🐫",
                "🦙", "🦘", "🦥", "🦨", "🦡", "🐘", "🦣", "🐀", "🦔", "🐇", "🐿", "🦫", "🦎", "🐊", "🐢",
                "🐍", "🐉", "🦕", "🦖", "🦦", "🦈", "🐬", "🦭", "🐋", "🐟", "🐠", "🐡", "🦐", "🦑", "🐙",
                "🦞", "🦀", "🪸", "🪼", "🦆", "🐓", "🦃", "🦅", "🕊", "🦢", "🦜", "🐦‍⬛", "🪿", "🦩", "🦚",
                "🦉", "🦤", "🪶", "🐦", "🐧", "🐥", "🐤", "🦇", "🦋", "🐌", "🐛", "🦟", "🪰", "🪱", "🦗",
                "🐜", "🪳", "🐝", "🪲", "🐞", "🦂", "🕸", "🦠", "🧞‍♀️", "🧞‍♂️", "🧞", "🧟‍♀️", "🧟‍♂️",
                "🧌", "🗣", "👤", "👥", "🫂", "👁", "👀", "🦴", "🦷", "👄", "🫦", "🧠", "🫀", "🫁", "🦾",
                "🦿", "🤺", "👣", "⛷️"
        );

        for (final String emoji : emojis) {
            final Button emojiButton = new Button(emoji);
            emojiButton.setStyle("-fx-background-color: transparent; -fx-padding: 5px; -fx-font-size: 20px;");
            emojiButton.setOnMouseClicked(e -> TextBox.appendText(emoji));
            emojiPane.getChildren().add(emojiButton);
        }

        final ScrollPane scrollPane = new ScrollPane(emojiPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(400);
        scrollPane.setPrefViewportWidth(300);

        emojiPopOver.setContentNode(scrollPane);
    }


    private final Data settingsd = DataManager.INSTANCE.getorCreate("settings");

    public static MainController INSTANCE;
    final FileChooser fileChooser = new FileChooser();

    public MainController() {
        INSTANCE = this;
    }

    @FXML
    public void onUserSettings() {
        swtichtoChannel(settings, true);
        channels.getChildren().forEach(e -> e.setDisable(false));
    }

    private final Node settingspage;

    {
        try {
            settingspage = new FXMLLoader(App.class.getResource("/Pages/settings.fxml")).load();
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }

    private final ArrayList<Image> emojis = new ArrayList<>();

    {
        emojis.add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Emojis/angry.png"))));
        emojis.add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Emojis/happy.png"))));
        emojis.add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Emojis/heart-eyes.png"))));
        emojis.add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Emojis/smile.png"))));
        emojis.add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Emojis/tear.png"))));
        emojis.add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Emojis/tears.png"))));
    }

    @FXML
    public void onEmoji() {
        if (emojiPopOver.isShowing()) {
            emojiPopOver.hide();
        } else {
            popOver.setAnimated(settingsd.get("animations").equals("on"));
            AnimationManager.INSTANCE.playToNode(
                    List.of("fade", "moveY"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                    List.of(0f, 100f),
                    List.of(1f, 0f),
                    emojiPopOver.getScene().getRoot(),
                    0.5,
                    0, null);
            emojiPopOver.show(EmojiButton);
        }
    }

    @FXML
    public void onUpload() {
        fileChooser.setTitle("Upload files");
        files = fileChooser.showOpenMultipleDialog(main.getScene().getWindow());
        if(files != null) {
            for (final File file : files) {
                addedImages.getChildren().add(new Text(file.getName()));
            }
        }
    }

    @FXML
    public void onMessageSend() {
        if (TextBox.getText().isEmpty())
            return;
        try {
            TextBox.setDisable(true);
            ServerManager.INSTANCE.sendChannelMessage(escapeSpecialCharacters(TextBox.getText()),
                    ClientManager.INSTANCE.getUsername(),
                    ClientManager.INSTANCE.getCurrentChannelID());
        } catch (final NullPointerException ignored) {
            TextBox.setDisable(false);
        }
    }


    public VBox executeMessage(Message message) {
        final VBox temp;
        final HBox msg;
        final HBox content;
        final TilePane attachments;
        if (message.username().equalsIgnoreCase(ClientManager.INSTANCE.getUsername()) && settingsd.get("layout").equalsIgnoreCase("off")) {
            try {
                temp = new FXMLLoader(App.class.getResource("/Pages/templateclient.fxml")).load();
                content = (HBox) temp.getChildren().get(0);
                msg = (HBox) temp.getChildren().get(1);
                attachments = (TilePane) temp.getChildren().get(2);
                ((Text) msg.getChildren().get(0)).setText(message.message());
                ((Text) content.getChildren().get(0)).setText(TimeUtil.convertToCurrentDate(message.timestamp()));
                ((Text) content.getChildren().get(1)).setText(message.username());
            } catch (final IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            try {
                temp = new FXMLLoader(App.class.getResource("/Pages/template.fxml")).load();
                content = (HBox) temp.getChildren().get(0);
                msg = (HBox) temp.getChildren().get(1);
                attachments = (TilePane) temp.getChildren().get(2);
                ((Text) msg.getChildren().get(1)).setText(message.message());
                ((Text) content.getChildren().get(2)).setText(TimeUtil.convertToCurrentDate(message.timestamp()));
                ((Text) content.getChildren().get(1)).setText(message.username());
            } catch (final IOException e) {
                throw new RuntimeException(e);
            }
        }
        msg.setId(String.valueOf(message.unique_id()));
        content.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                final String[] info = ((String) ServerManager.INSTANCE.sendAndGet("getUserStatus " + message.username())).split(",");
                popOver.setContentNode(profile);
                final VBox p = (VBox) profile.getChildren().get(1);
                if (info.length > 1) {
                    popOver.setTitle(info[1]);
                    ((Text) p.getChildren().get(0)).setText(info[1]);
                } else {
                    popOver.setTitle(message.username());
                    ((Text) p.getChildren().get(0)).setText("- User Profile");
                }
                ((Text) p.getChildren().get(2)).setText(info[0]);
                ((Text) p.getChildren().get(1)).setText(message.username());
                popOver.setAnimated(settingsd.get("animations").equals("on"));
                popOver.show(content, e.getScreenX(), e.getScreenY());
            }
        });
        setupRightClickMenu(msg, message);
        if (files != null && message.username().equals(ClientManager.INSTANCE.getUsername())) {
            for (final File file : files) {
                try {
                    ServerManager.INSTANCE.sendMessage(new FileTransfer(message.id(), message.unique_id(), file.getName(), Files.readAllBytes(file.toPath())));
                } catch (final IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        files = null;
        processMessage(message, attachments);
        return temp;
    }

    private void setupRightClickMenu(final HBox msg, final Message message) {
        final ContextMenu contextMenu = new ContextMenu();
        final MenuItem copyUsername = new MenuItem("Copy username");
        final MenuItem copyText = new MenuItem("Copy Text");
        if (ClientManager.INSTANCE.getUsername().equalsIgnoreCase(message.username())) {
            final MenuItem deleteMessage = new MenuItem("Delete Message");
            deleteMessage.setOnAction(event -> ServerManager.INSTANCE.deleteMessage(message.unique_id()));
            contextMenu.getItems().add(deleteMessage);
        }

        // Add action to the menu item
        copyUsername.setOnAction(event -> {
            content.putString(message.username());
            clipboard.setContent(content);
        });

        copyText.setOnAction(event -> {
            content.putString(message.message());
            clipboard.setContent(content);
        });

        // Add the menu items to the context menu
        contextMenu.getItems().addAll(copyUsername, copyText);

        // Set the context menu to open on right-click
        msg.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                contextMenu.show(msg, e.getScreenX(), e.getScreenY());
            }
        });
    }

    public void processMessage(final Message message, final TilePane attachments) {
        executor.submit(() -> {
            previewImage(message.message(), attachments);
            if (AppCore.INSTANCE.doesMessageHaveAttachments(message.id(), message.unique_id())) {
                for (final String url : Objects.requireNonNull(AppCore.INSTANCE.getMessageAttachments(message.id(), message.unique_id()))) {
                    previewImage("http://de1.arioxa.cloud:25570/attachments/%d/%d/".formatted(message.id(), message.unique_id())
                            + url, attachments);
                }
            }
        });
    }

    private void previewImage(final String message, final TilePane attachments) {
        final Matcher m = p.matcher(message);
        while (m.find()) {
            final String url = m.group().replace("\\", "/");
            final Task<Image> loadImageTask = getImageTask(url, attachments);
            new Thread(loadImageTask).start();
        }
    }

    private Task<Image> getImageTask(final String imageUrl, final TilePane attachments) {
        final Task<Image> loadImageTask = new Task<>() {
            @Override
            protected Image call() {
                return new Image(imageUrl);
            }
        };

        loadImageTask.setOnSucceeded(e -> {
            final Image image = loadImageTask.getValue();
            final ImageView imageView = new ImageView(image);
            if (imageView.getImage().getWidth() > 200) imageView.setFitWidth(200);
            if (imageView.getImage().getHeight() > 200) imageView.setFitHeight(200);
            imageView.setPreserveRatio(true);
            attachments.getChildren().add(imageView);
            AnimationManager.INSTANCE.playToNode(
                    List.of("scaleX", "scaleY"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                    List.of(0f, 0f),
                    List.of(1f, 1f),
                    imageView,
                    0.5,
                    0, null);

            imageView.setOnMouseClicked(mouse -> {
                popOver.setContentNode(imagePreview);
                popOver.setTitle("Image Preview");
                ((Text) imagePreview.getChildren().get(1)).setText("Image Preview.");
                popOver.setAnimated(settingsd.get("animations").equals("on"));
                final Pane p = (Pane) imagePreview.getChildren().get(0);
                ((ImageView) p.getChildren().get(0)).setImage(imageView.getImage());
                ((ImageView) p.getChildren().get(0)).setY(0);
                ((ImageView) p.getChildren().get(0)).setX(0);
                p.getChildren().get(0).setLayoutX(0);
                p.getChildren().get(0).setLayoutY(0);
                if (popOver.isShowing() && Objects.equals(popOver.getTitle(), "Image Preview")) popOver.hide();
                else popOver.show(imageView, mouse.getScreenX(), mouse.getScreenY());
            });
        });

        loadImageTask.setOnFailed(e -> System.out.println("Failed to load image: " + imageUrl));
        return loadImageTask;
    }

    public void addMessage(final int id, final String username, final long timestamp, final String m, final int unique_id) {
        final Message message = MessagesManager.addNewMessage(id, username, timestamp, m, unique_id);
        final VBox temp = executeMessage(message);
        Platform.runLater(() -> {
            TextBox.setText("");
            TextBox.setDisable(false);
            addedImages.getChildren().clear();
            chat.getChildren().add(temp);
            AnimationManager.INSTANCE.playToNode(
                    List.of("fade", "moveY"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                    List.of(0f, 100f),
                    List.of(1f, 0f),
                    temp,
                    0.5,
                    0, null);
            scroll.layout();
            scroll.setVvalue(temp.getHeight());
        });
    }

    final static String specialCharacters = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";

    private static String escapeSpecialCharacters(final String text) {
        final StringBuilder escapedText = new StringBuilder();

        for (final char c : text.toCharArray()) {
            if (specialCharacters.indexOf(c) != -1) {
                escapedText.append('\\').append(c);
            } else {
                escapedText.append(c);
            }
        }

        return escapedText.toString();
    }

    @FXML
    public void initialize() {
        TextBox.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 2000 ? change : null));

        setupPopOver(popOver);
        setupPopOver(emojiPopOver);
        setupEmojiPopOver();
        Platform.runLater(() -> {
            Emoji.setOpacity(0.5);
            EmojiButton.setOnMouseEntered(e -> {
                Emoji.setImage(emojis.get(new Random().nextInt(emojis.size())));
                AnimationManager.INSTANCE.playToNode(
                        List.of("fade", "scaleX", "scaleY"),
                        List.of(AnimationManager.EasingType.BACK_OUT),
                        List.of(0.5f, 1f, 1f), List.of(1f, 1.2f, 1.2f),
                        Emoji,
                        0.25,
                        0, () -> Emoji.setOpacity(1));
            });

            EmojiButton.setOnMouseExited(e -> AnimationManager.INSTANCE.playToNode(
                    List.of("fade", "scaleX", "scaleY"),
                    List.of(AnimationManager.EasingType.BACK_OUT),
                    List.of(1f, 1.2f, 1.2f), List.of(0.5f, 1f, 1f),
                    Emoji,
                    0.25,
                    0, () -> Emoji.setOpacity(0.5)));
        });
        new ChannelManager();
        ChannelManager.INSTANCE.createInstanceChannels(ServerManager.INSTANCE.getChannels());
        Platform.runLater(() -> ServerManager.INSTANCE.setCurrentStage(main.getScene().getWindow()));
        AppCore.INSTANCE.setupTileBar(true, true, main, true);
        AnimationManager.INSTANCE.playToNode(
                List.of("fade", "scaleX", "scaleY"),
                List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                List.of(0f, 1.5f, 1.5f), List.of(1f, 1f, 1f),
                main,
                1,
                0, null);
        AnimationManager.INSTANCE.playToNode(
                List.of("moveX"),
                List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                List.of(-500f), List.of(0f),
                profilebar,
                1,
                0.5, null);
        dn.setText(ClientManager.INSTANCE.getDisplayname());
        un.setText(ClientManager.INSTANCE.getUsername());
        TextBox.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ENTER && !e.isShiftDown()) onMessageSend();
            if (e.getCode() == KeyCode.ENTER && e.isShiftDown()) TextBox.appendText("\n");
        });
        for (int i = 0; i < ChannelManager.INSTANCE.getClientChannels().size(); i++) {
            final Button button = new Button();
            button.setId(String.valueOf(ChannelManager.INSTANCE.getClientChannels().get(i).getID()));
            button.setText(ChannelManager.INSTANCE.getClientChannels().get(i).getName());
            button.setPrefWidth(Region.USE_COMPUTED_SIZE);
            button.setPrefHeight(Region.USE_COMPUTED_SIZE);
            button.setMaxWidth(Double.MAX_VALUE * 0.95);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setPadding(new Insets(10f, 10f, 10f, 10f));
            button.setOnAction(event -> swtichtoChannel(button, true));
            button.setOnMouseEntered(e ->
                    AnimationManager.INSTANCE.playToNode(
                            List.of("scaleX", "scaleY"),
                            List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                            List.of(1f, 1f),
                            List.of(1.05f, 1.05f),
                            button,
                            0.5,
                            0, null
                    ));
            button.setOnMouseExited(e ->
                    AnimationManager.INSTANCE.playToNode(
                            List.of("scaleX", "scaleY"),
                            List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                            List.of(1.05f, 1.05f),
                            List.of(1f, 1f),
                            button,
                            0.5,
                            0, null
                    ));
            channels.getChildren().add(button);
            AnimationManager.INSTANCE.playToNode(
                    List.of("fade", "scaleX", "scaleY"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                    List.of(0f, 0.2f, 0.2f), List.of(1f, 1f, 1f),
                    button,
                    1,
                    (i + 0.5) / 10, null);
        }
        swtichtoChannel((Button) channels.getChildren().get(0), false);
    }

    private void swtichtoChannel(final Button b, final boolean s) {
        if (!b.getStyle().contains("3c9500d0")) {
            for (final Node button : channels.getChildren()) {
                if (((Button) button).getText().equalsIgnoreCase(b.getText())) {
                    button.setStyle("""
                            -fx-background-color: #3c9500d0;
                              -fx-background-radius: 30px;
                              -fx-text-fill: white;""");
                    AnimationManager.INSTANCE.playToNode(
                            List.of("scaleX", "scaleY"),
                            List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                            List.of(1.2f, 1.2f),
                            List.of(1.05f, 1.05f),
                            button,
                            0.5,
                            0, () -> channels.getChildren().forEach(e -> e.setDisable(false)));
                } else {
                    button.setStyle(null);
                    button.setDisable(true);
                }
            }
            AnimationManager.INSTANCE.playToNode(
                    List.of("fade", "moveX"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_IN),
                    List.of(1f, 0f),
                    List.of(0f, 50f),
                    channelname,
                    0.5,
                    0, () -> {
                        channelname.setText(b.getText());
                        AnimationManager.INSTANCE.playToNode(
                                List.of("fade", "moveX"),
                                List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                                List.of(0f, -50f),
                                List.of(1f, 0f),
                                channelname,
                                0.5,
                                0, null);
                    }
            );
            AnimationManager.INSTANCE.playToNode(
                    List.of("fade"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                    List.of(1f),
                    List.of(0f),
                    chat,
                    0.5,
                    0, () -> {
                        AnimationManager.INSTANCE.playToNode(
                                List.of("fade"),
                                List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                                List.of(0f),
                                List.of(1f),
                                chat,
                                0.5,
                                0, null);
                        chat.getChildren().clear();
                        final Task<Void> task = new Task<>() {
                            @Override
                            protected Void call() {
                                final ArrayList<VBox> tempList = new ArrayList<>();
                                if (b != settings) {
                                    final List<Message> messagelist = MessagesManager.getmessagesByChannelID(Integer.parseInt(b.getId()));
                                    if (messagelist != null) {
                                        for (final Message message : messagelist) {
                                            final VBox temp = executeMessage(message);
                                            tempList.add(temp);
                                        }
                                    }
                                }
                                Platform.runLater(() -> {
                                    if (b == settings) {
                                        chat.getChildren().add(settingspage);
                                        channelname.setText("User Settings");
                                        ClientManager.INSTANCE.setCurrentChannelID(null);
                                    } else {
                                        chat.getChildren().addAll(tempList);
                                        ClientManager.INSTANCE.setCurrentChannelID(Integer.parseInt(b.getId()));
                                    }
                                    for (int i = 0; i < chat.getChildren().size(); i++) {
                                        AnimationManager.INSTANCE.playToNode(
                                                List.of("fade", "moveY"),
                                                List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                                                List.of(0f, 100f),
                                                List.of(1f, 0f),
                                                chat.getChildren().get(i),
                                                0.5,
                                                (i + 0.1) / 100, null);
                                    }
                                    scroll.layout();
                                    scroll.setVvalue(2.0);
                                });

                                return null;
                            }
                        };
                        new Thread(task).start();
                    }
            );
        }
        if (s) SoundHandler.INSTANCE.playSound("tap.mp3");
    }
}