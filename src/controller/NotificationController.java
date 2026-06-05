package controller;

import dao.NotificationDAO;
import model.Notification;
import util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationController {

    private final NotificationDAO notifDAO = new NotificationDAO();
    private final SessionManager  session  = SessionManager.getInstance();
    private VBox listBox;
    private BorderPane view;

    public NotificationController() { buildUI(); }

    private void buildUI() {
        view = new BorderPane();
        view.setPadding(new Insets(24));
        view.setStyle("-fx-background-color: #F0F4FF;");

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 16, 0));

        Label title = new Label("Your Notifications");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1A3C5E;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button markAllBtn = new Button("✓ Mark All Read");
        markAllBtn.getStyleClass().addAll("btn-outline");
        markAllBtn.setOnAction(e -> {
            notifDAO.markAllRead(session.getCurrentUser().getId());
            loadNotifications();
        });

        toolbar.getChildren().addAll(title, spacer, markAllBtn);

        listBox = new VBox(10);
        listBox.setPadding(new Insets(4));

        ScrollPane sp = new ScrollPane(listBox);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(sp, Priority.ALWAYS);

        VBox content = new VBox(0);
        content.setStyle("-fx-background-color: white; -fx-background-radius: 14px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 3);");
        content.getChildren().add(sp);
        VBox.setVgrow(content, Priority.ALWAYS);

        view.setTop(toolbar);
        view.setCenter(content);

        loadNotifications();
    }

    private void loadNotifications() {
        listBox.getChildren().clear();
        int uid = session.getCurrentUser().getId();
        List<Notification> notifs = notifDAO.findByUser(uid);

        if (notifs.isEmpty()) {
            VBox empty = new VBox(8);
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(60));
            Text icon = new Text("🔔");
            icon.setStyle("-fx-font-size: 48px;");
            Label msg = new Label("No notifications yet");
            msg.setStyle("-fx-font-size: 16px; -fx-text-fill: #718096;");
            empty.getChildren().addAll(icon, msg);
            listBox.getChildren().add(empty);
            return;
        }

        for (Notification n : notifs) {
            HBox item = new HBox(12);
            item.setPadding(new Insets(14));
            item.setStyle("-fx-background-color: " + (n.isRead() ? "#F7FAFC" : "#EBF8FF") + "; " +
                          "-fx-border-color: " + (n.isRead() ? "#E2E8F0" : "#BEE3F8") + "; " +
                          "-fx-border-radius: 10px; -fx-background-radius: 10px;");
            item.setAlignment(Pos.CENTER_LEFT);

            // Icon
            Text typeIcon = new Text(switch (n.getType()) {
                case "APPOINTMENT_REMINDER" -> "📅";
                case "SYSTEM"               -> "⚙";
                default                     -> "ℹ";
            });
            typeIcon.setStyle("-fx-font-size: 24px;");

            VBox textBox = new VBox(4);
            HBox.setHgrow(textBox, Priority.ALWAYS);

            Label titleLabel = new Label(n.getTitle());
            titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #1A3C5E;");
            if (!n.isRead()) {
                titleLabel.setStyle(titleLabel.getStyle() + "-fx-effect: null;");
            }

            Label msgLabel = new Label(n.getMessage());
            msgLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #4A5568;");
            msgLabel.setWrapText(true);

            String timeStr = n.getCreatedAt() != null
                ? n.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy  HH:mm")) : "";
            Label timeLabel = new Label(timeStr);
            timeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #A0AEC0;");

            textBox.getChildren().addAll(titleLabel, msgLabel, timeLabel);

            // Unread indicator dot
            if (!n.isRead()) {
                Label dot = new Label("●");
                dot.setStyle("-fx-text-fill: #00A896; -fx-font-size: 10px;");
                item.getChildren().addAll(dot, typeIcon, textBox);
            } else {
                item.getChildren().addAll(typeIcon, textBox);
            }

            listBox.getChildren().add(item);
        }
    }

    public BorderPane getView() { return view; }
}
