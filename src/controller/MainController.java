package controller;

import dao.NotificationDAO;
import model.User;
import util.SessionManager;
import util.VoiceAnnouncer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class MainController {

    private BorderPane root;
    private final SessionManager  session  = SessionManager.getInstance();
    private final NotificationDAO notifDAO = new NotificationDAO();
    private Button activeNavBtn;

    // ── Design tokens ────────────────────────────────────────────────────────
    private static final String SIDEBAR   = "#060E1C";
    private static final String SIDEBAR2  = "#0A1628";
    private static final String PAGE_BG   = "#0D1424";
    private static final String TEAL      = "#00D4AA";
    private static final String BLUE      = "#1A6EFA";
    private static final String TEXT_W    = "#EEF2FF";
    private static final String TEXT_DIM  = "#4A5878";
    private static final String TEXT_MID  = "#8896B0";

    public MainController() { buildUI(); }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color:" + PAGE_BG + ";");
        root.setMaxWidth(Double.MAX_VALUE);
        root.setMaxHeight(Double.MAX_VALUE);
        root.setLeft(buildSidebar());
        showPage("dashboard");
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.setStyle(
            "-fx-background-color:linear-gradient(to bottom," + SIDEBAR + "," + SIDEBAR2 + ");" +
            "-fx-min-width:250px;-fx-pref-width:250px;" +
            "-fx-border-color:rgba(0,212,170,0.08);-fx-border-width:0 1 0 0;");

        // Brand / logo
        VBox logo = new VBox(4);
        logo.setPadding(new Insets(26, 18, 22, 18));
        logo.setStyle("-fx-border-color:rgba(255,255,255,0.05);-fx-border-width:0 0 1 0;");
        HBox logoRow = new HBox(12); logoRow.setAlignment(Pos.CENTER_LEFT);

        StackPane iconBox = new StackPane();
        iconBox.setStyle(
            "-fx-background-color:linear-gradient(to bottom right," + TEAL + "," + BLUE + ");" +
            "-fx-background-radius:13px;-fx-min-width:46px;-fx-min-height:46px;" +
            "-fx-max-width:46px;-fx-max-height:46px;" +
            "-fx-effect:dropshadow(gaussian," + TEAL + ",18,0.3,0,0);");
        Text cross = new Text("⚕");
        cross.setStyle("-fx-font-size:22px;-fx-fill:white;-fx-font-weight:bold;");
        iconBox.getChildren().add(cross);

        VBox titleBox = new VBox(2);
        Text title   = new Text("MedCare Pro");
        title.setStyle("-fx-fill:" + TEXT_W + ";-fx-font-size:18px;-fx-font-weight:bold;");
        Text subtitle = new Text("Health System");
        subtitle.setStyle("-fx-fill:" + TEAL + ";-fx-font-size:10px;-fx-font-weight:bold;");
        titleBox.getChildren().addAll(title, subtitle);
        logoRow.getChildren().addAll(iconBox, titleBox);

        HBox statusRow = new HBox(6); statusRow.setAlignment(Pos.CENTER_LEFT);
        StackPane dot = new StackPane();
        dot.setStyle("-fx-background-color:#22C55E;-fx-background-radius:4px;" +
            "-fx-min-width:8px;-fx-min-height:8px;-fx-max-width:8px;-fx-max-height:8px;");
        Text statusTxt = new Text("ONLINE  ·  " + session.getCurrentUser().getRole());
        statusTxt.setStyle("-fx-fill:#22C55E;-fx-font-size:10px;-fx-font-weight:bold;");
        statusRow.getChildren().addAll(dot, statusTxt);
        logo.getChildren().addAll(logoRow, statusRow);

        // Navigation
        VBox navItems = new VBox(2);
        navItems.setPadding(new Insets(14, 10, 0, 10));
        User user = session.getCurrentUser();

        navItems.getChildren().add(navSection("MAIN"));
        navItems.getChildren().add(navBtn("🏠", "Dashboard",    "dashboard"));
        if (user.isAdmin() || user.isDoctor())
            navItems.getChildren().add(navBtn("👤", "Patients",    "patients"));
        if (user.isAdmin() || user.isPatient())
            navItems.getChildren().add(navBtn("🩺", "Doctors",     "doctors"));
        navItems.getChildren().add(navBtn("📅", "Appointments", "appointments"));
        navItems.getChildren().add(navBtn("📋", "Health Records","records"));
        if (user.isAdmin() || user.isDoctor())
            navItems.getChildren().add(navBtn("📆", "Schedules",   "schedules"));

        if (user.isAdmin()) {
            navItems.getChildren().add(navSection("ADMINISTRATION"));
            navItems.getChildren().add(navBtn("👥", "Users",   "users"));
            navItems.getChildren().add(navBtn("📊", "Reports", "reports"));
        }

        navItems.getChildren().add(navSection("ALERTS"));
        navItems.getChildren().add(navBtn("🔔", "Notifications", "notifications"));

        // Show pending applications badge for Admin and Doctor
        if (user.isAdmin() || user.isDoctor()) {
            dao.RegistrationRequestDAO rrd = new dao.RegistrationRequestDAO();
            int pending = rrd.countPending(user.isDoctor());
            String label = "Applications" + (pending > 0 ? "  [" + pending + "]" : "");
            navItems.getChildren().add(navSection("APPLICATIONS"));
            navItems.getChildren().add(navBtn("📝", label, "applications_review"));
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // User card bottom
        VBox bottomCard = new VBox(10);
        bottomCard.setPadding(new Insets(14, 12, 14, 12));
        bottomCard.setStyle(
            "-fx-background-color:rgba(0,212,170,0.06);" +
            "-fx-background-radius:14px;" +
            "-fx-border-color:rgba(0,212,170,0.12);-fx-border-radius:14px;");
        VBox.setMargin(bottomCard, new Insets(0, 10, 16, 10));

        HBox userRow = new HBox(10); userRow.setAlignment(Pos.CENTER_LEFT);
        StackPane avatarBox = new StackPane();
        avatarBox.setStyle(
            "-fx-background-color:linear-gradient(to bottom right," + TEAL + "," + BLUE + ");" +
            "-fx-background-radius:20px;-fx-min-width:38px;-fx-min-height:38px;" +
            "-fx-max-width:38px;-fx-max-height:38px;");
        String initials = session.getCurrentUser().getUsername()
            .substring(0, Math.min(2, session.getCurrentUser().getUsername().length())).toUpperCase();
        Text avatarTxt = new Text(initials);
        avatarTxt.setStyle("-fx-fill:white;-fx-font-size:14px;-fx-font-weight:bold;");
        avatarBox.getChildren().add(avatarTxt);
        VBox userInfo = new VBox(2);
        Label uName = new Label(session.getCurrentUser().getUsername());
        uName.setStyle("-fx-text-fill:" + TEXT_W + ";-fx-font-size:13px;-fx-font-weight:bold;");
        Label uRole = new Label(session.getCurrentUser().getRole());
        uRole.setStyle("-fx-text-fill:" + TEAL + ";-fx-font-size:10px;");
        userInfo.getChildren().addAll(uName, uRole);
        userRow.getChildren().addAll(avatarBox, userInfo);

        Button logoutBtn = new Button("⏻  Sign Out");
        logoutBtn.setStyle(logoutStyle(false));
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> { session.logout(); AppNavigator.showLogin(); });
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle(logoutStyle(true)));
        logoutBtn.setOnMouseExited(e  -> logoutBtn.setStyle(logoutStyle(false)));
        bottomCard.getChildren().addAll(userRow, logoutBtn);

        sidebar.getChildren().addAll(logo, navItems, spacer, bottomCard);
        return sidebar;
    }

    private Label navSection(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:" + TEXT_DIM + ";-fx-font-size:9px;-fx-font-weight:bold;" +
            "-fx-padding:16 18 5 18;-fx-letter-spacing:2px;");
        return l;
    }

    private Button navBtn(String emoji, String label, String page) {
        Button btn = new Button(emoji + "  " + label);
        btn.setStyle(navInactive());
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnMouseEntered(e -> { if (btn != activeNavBtn) btn.setStyle(navHover()); });
        btn.setOnMouseExited(e  -> { if (btn != activeNavBtn) btn.setStyle(navInactive()); });
        btn.setOnAction(e -> {
            if (activeNavBtn != null) activeNavBtn.setStyle(navInactive());
            btn.setStyle(navActive()); activeNavBtn = btn;
            showPage(page);
        });
        if ("dashboard".equals(page)) { btn.setStyle(navActive()); activeNavBtn = btn; }
        return btn;
    }

    private String navInactive() {
        return "-fx-background-color:transparent;-fx-text-fill:" + TEXT_MID + ";" +
            "-fx-font-size:13px;-fx-alignment:CENTER_LEFT;" +
            "-fx-padding:10 14;-fx-cursor:hand;-fx-background-radius:10px;";
    }
    private String navHover() {
        return "-fx-background-color:rgba(0,212,170,0.08);-fx-text-fill:" + TEXT_W + ";" +
            "-fx-font-size:13px;-fx-alignment:CENTER_LEFT;" +
            "-fx-padding:10 14;-fx-cursor:hand;-fx-background-radius:10px;";
    }
    private String navActive() {
        return "-fx-background-color:linear-gradient(to right,rgba(0,212,170,0.22),rgba(26,110,250,0.12));" +
            "-fx-text-fill:" + TEAL + ";-fx-font-weight:bold;" +
            "-fx-font-size:13px;-fx-alignment:CENTER_LEFT;" +
            "-fx-padding:10 14;-fx-cursor:hand;-fx-background-radius:10px;" +
            "-fx-border-color:" + TEAL + ";-fx-border-width:0 0 0 2;-fx-border-radius:0;";
    }
    private String logoutStyle(boolean hov) {
        return hov
            ? "-fx-background-color:rgba(255,107,107,0.2);-fx-text-fill:#FF6B6B;" +
              "-fx-border-color:rgba(255,107,107,0.4);-fx-border-radius:9px;" +
              "-fx-background-radius:9px;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:8 16;"
            : "-fx-background-color:rgba(255,107,107,0.08);-fx-text-fill:rgba(255,107,107,0.7);" +
              "-fx-border-color:rgba(255,107,107,0.2);-fx-border-radius:9px;" +
              "-fx-background-radius:9px;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:8 16;";
    }

    private HBox buildTopBar(String pageTitle) {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(16, 28, 16, 28));
        bar.setStyle(
            "-fx-background-color:" + SIDEBAR2 + ";" +
            "-fx-border-color:rgba(0,212,170,0.08);-fx-border-width:0 0 1 0;");

        Label titleLabel = new Label(pageTitle);
        titleLabel.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_W + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ── Mute / Unmute voice reminder button ────────────────────────────
        Button muteBtn = new Button();
        muteBtn.setStyle(muteStyle(VoiceAnnouncer.isMuted()));
        muteBtn.setText(VoiceAnnouncer.isMuted() ? "🔇  Voice Off" : "🔊  Voice On");
        Tooltip muteTip = new Tooltip(VoiceAnnouncer.isMuted()
            ? "Voice reminders are muted — click to unmute"
            : "Voice reminders are on — click to mute");
        muteBtn.setTooltip(muteTip);
        muteBtn.setOnAction(e -> {
            VoiceAnnouncer.toggleMute();
            boolean nowMuted = VoiceAnnouncer.isMuted();
            muteBtn.setText(nowMuted ? "🔇  Voice Off" : "🔊  Voice On");
            muteBtn.setStyle(muteStyle(nowMuted));
            muteTip.setText(nowMuted
                ? "Voice reminders are muted — click to unmute"
                : "Voice reminders are on — click to mute");
        });
        muteBtn.setOnMouseEntered(e -> muteBtn.setStyle(muteHoverStyle(VoiceAnnouncer.isMuted())));
        muteBtn.setOnMouseExited(e  -> muteBtn.setStyle(muteStyle(VoiceAnnouncer.isMuted())));

        // ── Notification bell ──────────────────────────────────────────────
        int unread = notifDAO.countUnread(session.getCurrentUser().getId());
        Button notifBtn = new Button("🔔" + (unread > 0 ? "  " + unread : ""));
        notifBtn.setStyle(
            "-fx-background-color:" + (unread > 0 ? "rgba(0,212,170,0.12)" : "rgba(255,255,255,0.04)") + ";" +
            "-fx-border-color:" + (unread > 0 ? "rgba(0,212,170,0.35)" : "rgba(255,255,255,0.08)") + ";" +
            "-fx-border-radius:9px;-fx-background-radius:9px;" +
            "-fx-font-size:13px;-fx-cursor:hand;-fx-padding:8 16;" +
            (unread > 0 ? "-fx-text-fill:" + TEAL + ";-fx-font-weight:bold;" : "-fx-text-fill:" + TEXT_MID + ";"));
        notifBtn.setOnAction(e -> showPage("notifications"));

        Label userBadge = new Label(session.getCurrentUser().getUsername() + "  ·  " + session.getCurrentUser().getRole());
        userBadge.setStyle(
            "-fx-background-color:rgba(0,212,170,0.08);-fx-border-color:rgba(0,212,170,0.2);" +
            "-fx-border-radius:20px;-fx-background-radius:20px;" +
            "-fx-padding:6 18;-fx-font-size:12px;-fx-text-fill:" + TEAL + ";-fx-font-weight:bold;");

        bar.getChildren().addAll(titleLabel, spacer, muteBtn, notifBtn, userBadge);
        return bar;
    }

    private String muteStyle(boolean muted) {
        return muted
            ? "-fx-background-color:rgba(255,107,107,0.10);-fx-text-fill:rgba(255,107,107,0.8);" +
              "-fx-border-color:rgba(255,107,107,0.30);-fx-border-radius:9px;" +
              "-fx-background-radius:9px;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:8 16;"
            : "-fx-background-color:rgba(0,212,170,0.08);-fx-text-fill:" + TEAL + ";" +
              "-fx-border-color:rgba(0,212,170,0.25);-fx-border-radius:9px;" +
              "-fx-background-radius:9px;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:8 16;";
    }

    private String muteHoverStyle(boolean muted) {
        return muted
            ? "-fx-background-color:rgba(255,107,107,0.20);-fx-text-fill:#FF6B6B;" +
              "-fx-border-color:rgba(255,107,107,0.50);-fx-border-radius:9px;" +
              "-fx-background-radius:9px;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:8 16;"
            : "-fx-background-color:rgba(0,212,170,0.16);-fx-text-fill:" + TEAL + ";" +
              "-fx-border-color:rgba(0,212,170,0.45);-fx-border-radius:9px;" +
              "-fx-background-radius:9px;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:8 16;";
    }

    private void showPage(String page) {
        VBox wrapper = new VBox();
        wrapper.setStyle("-fx-background-color:" + PAGE_BG + ";");
        wrapper.getChildren().add(buildTopBar(getPageTitle(page)));
        Node content = buildPage(page);
        VBox.setVgrow(content, Priority.ALWAYS);
        wrapper.getChildren().add(content);
        root.setCenter(wrapper);
    }

    private Node buildPage(String page) {
        return switch (page) {
            case "dashboard"    -> new DashboardController().getView();
            case "patients"     -> new PatientController().getView();
            case "doctors"      -> new DoctorController().getView();
            case "appointments" -> new AppointmentController().getView();
            case "records"      -> new HealthRecordController().getView();
            case "schedules"    -> new DoctorScheduleController().getView();
            case "users"        -> new UserManagementController().getView();
            case "reports"      -> new ReportController().getView();
            case "notifications"-> new NotificationController().getView();
            case "applications_review" -> new RegistrationReviewController().getView();
            default             -> new DashboardController().getView();
        };
    }

    private String getPageTitle(String page) {
        return switch (page) {
            case "dashboard"    -> "📊  Dashboard";
            case "patients"     -> "👤  Patient Management";
            case "doctors"      -> "🩺  Doctor Management";
            case "appointments" -> "📅  Appointment Management";
            case "records"      -> "📋  Health Records";
            case "schedules"    -> "📆  Doctor Schedules";
            case "users"        -> "👥  User Management";
            case "reports"      -> "📊  Reports & Analytics";
            case "notifications"-> "🔔  Notifications";
            case "applications_review" -> "📝  Registration Applications";
            default             -> "Dashboard";
        };
    }

    public BorderPane getView() { return root; }
}
