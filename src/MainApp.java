import controller.AppNavigator;
import controller.LoginController;
import controller.MainController;
import thread.AppointmentReminderThread;
import util.DatabaseConnection;
import util.SessionManager;
import util.VoiceAnnouncer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;
    private static Scene  primaryScene;   // ONE scene, never replaced
    private static StackPane sceneRoot;   // we only swap children of this

    private static final AppointmentReminderThread reminderThread = new AppointmentReminderThread();

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // App icon
        try {
            Image appIcon = new Image(
                MainApp.class.getResourceAsStream("/resources/icon.png")
            );
            stage.getIcons().add(appIcon);
        } catch (Exception e) {
            System.out.println("Could not load icon: " + e.getMessage());
        }

        // ONE root StackPane — we swap its child, never the Scene
        sceneRoot = new StackPane();
        sceneRoot.setStyle("-fx-background-color:#0D1424;");

        // ONE Scene — created once, never replaced
        primaryScene = new Scene(sceneRoot);

        stage.setScene(primaryScene);
        stage.setTitle("MedCare Pro — Health Assistance System");
        stage.setMinWidth(1280);
        stage.setMinHeight(780);
        stage.setMaximized(true);
        stage.show();

        // Register navigation
        AppNavigator.register(
            MainApp::showLogin,
            MainApp::showMain,
            MainApp::showRegister
        );

        // Check DB
        if (DatabaseConnection.getInstance().getConnection() == null) {
            showDbError();
            return;
        }

        // Start background reminder thread
        reminderThread.start();

        showLogin();
    }

    // ── Navigation — only swaps the child of sceneRoot ───────────────────

    public static void showLogin() {
        try {
            LoginController login = new LoginController();
            swapRoot(login.getView());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showRegister() {
        try {
            controller.RegistrationController reg = new controller.RegistrationController();
            swapRoot(reg.getView());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showMain() {
        try {
            MainController main = new MainController();
            swapRoot(main.getView());

            // Wire appointment reminder → voice + alert
            reminderThread.setOnReminder(msg -> {
                VoiceAnnouncer.speakAppointment(msg);
                javafx.scene.control.Alert alert =
                    new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                try {
                    Stage alertStage = (Stage) alert.getDialogPane().getScene().getWindow();
                    Image icon = new Image(MainApp.class.getResourceAsStream("/resources/icon.png"));
                    alertStage.getIcons().add(icon);
                } catch (Exception ignored) {}
                alert.setTitle("🔔 Appointment Reminder");
                alert.setHeaderText("Upcoming Appointment");
                alert.setContentText(msg);
                alert.show();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Core method: replaces the single child of sceneRoot.
     * The Stage, Scene, and window size never change.
     */
    private static void swapRoot(javafx.scene.Parent newRoot) {
        // Make the new page fill the entire scene
        StackPane.setAlignment(newRoot, Pos.CENTER);
        newRoot.prefWidth(primaryScene.getWidth());
        newRoot.prefHeight(primaryScene.getHeight());

        // Bind the new root to always fill the scene dimensions
        if (newRoot instanceof javafx.scene.layout.Region) {
            javafx.scene.layout.Region region = (javafx.scene.layout.Region) newRoot;
            region.prefWidthProperty().bind(sceneRoot.widthProperty());
            region.prefHeightProperty().bind(sceneRoot.heightProperty());
        }

        sceneRoot.getChildren().setAll(newRoot);
    }

    // ── DB error screen ───────────────────────────────────────────────────

    private void showDbError() {
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color:linear-gradient(to bottom right,#1A0533,#0A1628);-fx-padding:80;");

        Text icon = new Text("⚠");
        icon.setStyle("-fx-font-size:64px;-fx-fill:#E84393;");
        Text t1 = new Text("Database Connection Failed");
        t1.setStyle("-fx-font-size:26px;-fx-fill:white;-fx-font-weight:bold;");
        Text t2 = new Text(
            "MySQL is not running, or the credentials in DatabaseConnection.java are wrong.\n" +
            "Please run database_schema.sql in MySQL Workbench first,\n" +
            "then update the password in src/util/DatabaseConnection.java"
        );
        t2.setStyle("-fx-font-size:15px;-fx-fill:#94A3B8;-fx-text-alignment:center;");
        t2.setWrappingWidth(560);
        Text hint = new Text("Default: username=root, password=your_mysql_password, database=health_db");
        hint.setStyle("-fx-font-size:12px;-fx-fill:#6B7DB3;");
        box.getChildren().addAll(icon, t1, t2, hint);

        StackPane root = new StackPane(box);
        root.setStyle("-fx-background-color:linear-gradient(to bottom right,#1A0533,#0A1628);");
        swapRoot(root);
    }

    @Override
    public void stop() {
        reminderThread.stop();
        DatabaseConnection.getInstance().close();
        SessionManager.getInstance().logout();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
