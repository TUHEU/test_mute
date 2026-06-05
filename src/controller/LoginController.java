package controller;

import dao.DoctorDAO;
import dao.PatientDAO;
import dao.UserDAO;
import model.User;
import util.SessionManager;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.animation.ParallelTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;

public class LoginController {

    private final UserDAO    userDAO    = new UserDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO  doctorDAO  = new DoctorDAO();

    private StackPane view;
    private TextField usernameField;
    private PasswordField passwordField;
    private Label errorLabel;

    private static final String TEAL      = "#00D4AA";
    private static final String BLUE_ACC  = "#1A6EFA";
    private static final String TEXT_DIM  = "#6B7A99";
    private static final String TEXT_W    = "#EEF2FF";

    public LoginController() { buildUI(); }

    private void buildUI() {
        StackPane bg = new StackPane();
        bg.setStyle("-fx-background-color: linear-gradient(to bottom right, #050D1A, #0A1628, #0D1F3C);");

        // Glowing orbs
        StackPane orbLayer = new StackPane();
        orbLayer.setMouseTransparent(true);

        StackPane orb1 = new StackPane();
        orb1.setStyle("-fx-background-color: rgba(0,212,170,0.12); -fx-background-radius: 260px;" +
            "-fx-min-width:520px;-fx-min-height:520px;-fx-max-width:520px;-fx-max-height:520px;");
        StackPane.setAlignment(orb1, Pos.TOP_LEFT);
        orb1.setTranslateX(-160); orb1.setTranslateY(-200);

        StackPane orb2 = new StackPane();
        orb2.setStyle("-fx-background-color: rgba(26,110,250,0.1); -fx-background-radius: 200px;" +
            "-fx-min-width:400px;-fx-min-height:400px;-fx-max-width:400px;-fx-max-height:400px;");
        StackPane.setAlignment(orb2, Pos.BOTTOM_RIGHT);
        orb2.setTranslateX(100); orb2.setTranslateY(100);
        orbLayer.getChildren().addAll(orb1, orb2);

        HBox mainLayout = new HBox();
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setMaxWidth(1100);

        // ── LEFT PANEL ──────────────────────────────────────────────────────
        VBox leftPanel = new VBox(30);
        leftPanel.setAlignment(Pos.CENTER_LEFT);
        leftPanel.setPadding(new Insets(60, 80, 60, 80));
        leftPanel.setMinWidth(480);
        HBox.setHgrow(leftPanel, Priority.ALWAYS);

        HBox brand = new HBox(16);
        brand.setAlignment(Pos.CENTER_LEFT);
        StackPane logoMark = new StackPane();
        logoMark.setStyle(
            "-fx-background-color: linear-gradient(to bottom right," + TEAL + "," + BLUE_ACC + ");" +
            "-fx-background-radius:16px;-fx-min-width:60px;-fx-min-height:60px;" +
            "-fx-max-width:60px;-fx-max-height:60px;" +
            "-fx-effect:dropshadow(gaussian," + TEAL + ",28,0.4,0,0);");
        Text logoIcon = new Text("⚕");
        logoIcon.setStyle("-fx-font-size:28px;-fx-fill:white;");
        logoMark.getChildren().add(logoIcon);

        VBox brandTxt = new VBox(3);
        Text appName = new Text("MedCare Pro");
        appName.setStyle("-fx-fill:" + TEXT_W + ";-fx-font-size:34px;-fx-font-weight:bold;");
        Text appSub = new Text("Advanced Health Information System");
        appSub.setStyle("-fx-fill:" + TEAL + ";-fx-font-size:12px;-fx-font-weight:bold;");
        brandTxt.getChildren().addAll(appName, appSub);
        brand.getChildren().addAll(logoMark, brandTxt);

        Text tagline = new Text("Your patients. Your practice.\nCompletely in control.");
        tagline.setStyle("-fx-fill:" + TEXT_W + ";-fx-font-size:26px;-fx-font-weight:bold;");

        VBox features = new VBox(13);
        String[][] feats = {
            {TEAL,      "⚕", "Full Electronic Health Records"},
            {BLUE_ACC,  "📅", "Intelligent Appointment Scheduling"},
            {"#F59E0B", "📊", "Real-Time Analytics & Reporting"},
            {TEAL,      "🔔", "Automated Patient Reminders"},
            {BLUE_ACC,  "🔒", "Multi-Role Access Control"},
        };
        for (String[] f : feats) {
            HBox row = new HBox(12); row.setAlignment(Pos.CENTER_LEFT);
            StackPane dot = new StackPane();
            dot.setStyle("-fx-background-color:" + f[0] + "22;-fx-background-radius:8px;" +
                "-fx-min-width:32px;-fx-min-height:32px;-fx-max-width:32px;-fx-max-height:32px;" +
                "-fx-border-color:" + f[0] + "55;-fx-border-radius:8px;");
            Text ic = new Text(f[1]); ic.setStyle("-fx-font-size:14px;");
            dot.getChildren().add(ic);
            Label lbl = new Label(f[2]);
            lbl.setStyle("-fx-text-fill:rgba(238,242,255,0.82);-fx-font-size:14px;");
            row.getChildren().addAll(dot, lbl);
            features.getChildren().add(row);
        }
        Text version = new Text("v2.1  ·  HIPAA-Ready  ·  Secure TLS");
        version.setStyle("-fx-fill:" + TEXT_DIM + ";-fx-font-size:11px;");
        leftPanel.getChildren().addAll(brand, tagline, features, version);

        // ── RIGHT CARD ──────────────────────────────────────────────────────
        VBox card = new VBox(20);
        card.setStyle(
            "-fx-background-color: rgba(10,22,40,0.95);" +
            "-fx-background-radius:24px;-fx-padding:48 48 40 48;" +
            "-fx-max-width:430px;-fx-min-width:390px;" +
            "-fx-border-color:rgba(0,212,170,0.2);-fx-border-radius:24px;-fx-border-width:1;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,212,170,0.25),60,0,0,20);");
        card.setAlignment(Pos.TOP_LEFT);

        Text welcomeTitle = new Text("Sign In");
        welcomeTitle.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-fill:" + TEXT_W + ";");
        Text welcomeSub = new Text("Access your MedCare Pro dashboard");
        welcomeSub.setStyle("-fx-font-size:13px;-fx-fill:" + TEXT_DIM + ";");

        StackPane divider = new StackPane();
        divider.setStyle(
            "-fx-background-color:linear-gradient(to right," + TEAL + "," + BLUE_ACC + ",transparent);" +
            "-fx-min-height:1px;-fx-max-height:1px;");

        Label userLbl = fieldLabel("USERNAME");
        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setStyle(inputStyle());
        usernameField.focusedProperty().addListener((obs, old, focused) ->
            usernameField.setStyle(focused ? inputFocusStyle() : inputStyle()));

        Label passLbl = fieldLabel("PASSWORD");
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(inputStyle());
        passwordField.setOnAction(e -> doLogin());
        passwordField.focusedProperty().addListener((obs, old, focused) ->
            passwordField.setStyle(focused ? inputFocusStyle() : inputStyle()));

        // Visible text field that mirrors the password field
        TextField passwordVisible = new TextField();
        passwordVisible.setPromptText("Enter your password");
        passwordVisible.setStyle(inputStyle());
        passwordVisible.setVisible(false);
        passwordVisible.setManaged(false);
        passwordVisible.setOnAction(e -> doLogin());
        passwordVisible.textProperty().bindBidirectional(passwordField.textProperty());
        passwordVisible.focusedProperty().addListener((obs, old, focused) ->
            passwordVisible.setStyle(focused ? inputFocusStyle() : inputStyle()));

        Button eyeBtn = new Button("👁");
        eyeBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:" + TEXT_DIM + ";" +
            "-fx-cursor:hand;-fx-padding:0 6;-fx-border-color:transparent;-fx-font-size:15px;");
        eyeBtn.setOnAction(e -> {
            boolean showing = passwordVisible.isVisible();
            passwordVisible.setVisible(!showing); passwordVisible.setManaged(!showing);
            passwordField.setVisible(showing);    passwordField.setManaged(showing);
        });

        StackPane passStack = new StackPane();
        HBox.setHgrow(passStack, Priority.ALWAYS);
        passStack.getChildren().addAll(passwordField, passwordVisible);

        HBox passRow = new HBox(6);
        passRow.setAlignment(Pos.CENTER_LEFT);
        passRow.getChildren().addAll(passStack, eyeBtn);

        errorLabel = new Label("");
        errorLabel.setStyle(
            "-fx-text-fill:#FF6B6B;-fx-font-size:12px;" +
            "-fx-background-color:rgba(255,107,107,0.1);-fx-background-radius:8px;" +
            "-fx-padding:8 14;-fx-border-color:rgba(255,107,107,0.3);-fx-border-radius:8px;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        errorLabel.setWrapText(true);

        Button loginBtn = new Button("Sign In  →");
        loginBtn.setStyle(loginBtnStyle(false));
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setOnAction(e -> doLogin());
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(loginBtnStyle(true)));
        loginBtn.setOnMouseExited(e  -> loginBtn.setStyle(loginBtnStyle(false)));

        VBox demoBox = new VBox(6);
        demoBox.setStyle(
            "-fx-background-color:rgba(0,212,170,0.05);-fx-background-radius:10px;" +
            "-fx-padding:12 16;-fx-border-color:rgba(0,212,170,0.15);-fx-border-radius:10px;");
        Label demoTitle = new Label("⚡  ");
        demoTitle.setStyle("-fx-font-size:11px;-fx-font-weight:bold;-fx-text-fill:" + TEAL + ";");
        Label demoHint = new Label(
            "");
        demoHint.setStyle("-fx-font-size:11px;-fx-text-fill:" + TEXT_DIM + ";");
        demoBox.getChildren().addAll(demoTitle, demoHint);

        // Register / create account link
        HBox registerRow = new HBox();
        registerRow.setAlignment(Pos.CENTER);
        Label regLbl = new Label("Don't have an account?  ");
        regLbl.setStyle("-fx-font-size:12px;-fx-text-fill:" + TEXT_DIM + ";");
        Button regBtn = new Button("Create Account");
        regBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:" + TEAL + ";" +
            "-fx-font-size:12px;-fx-cursor:hand;-fx-border-color:transparent;-fx-padding:0;");
        regBtn.setOnAction(e -> AppNavigator.showRegister());
        registerRow.getChildren().addAll(regLbl, regBtn);

        card.getChildren().addAll(welcomeTitle, welcomeSub, divider,
            userLbl, usernameField, passLbl, passRow,
            errorLabel, loginBtn, demoBox, registerRow);

        HBox cardWrapper = new HBox();
        cardWrapper.setAlignment(Pos.CENTER);
        cardWrapper.setPadding(new Insets(0, 60, 0, 0));
        cardWrapper.getChildren().add(card);

        mainLayout.getChildren().addAll(leftPanel, cardWrapper);

        // Animate
        card.setOpacity(0); card.setTranslateY(30);
        ParallelTransition pt = new ParallelTransition();
        FadeTransition ft = new FadeTransition(Duration.millis(700), card);
        ft.setFromValue(0); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(600), card);
        tt.setFromY(30); tt.setToY(0);
        pt.getChildren().addAll(ft, tt); pt.play();

        bg.getChildren().addAll(orbLayer, mainLayout);
        bg.setMaxWidth(Double.MAX_VALUE);
        bg.setMaxHeight(Double.MAX_VALUE);
        view = bg;
    }

    private Label fieldLabel(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_DIM + ";-fx-letter-spacing:1.5px;");
        return l;
    }
    private String inputStyle() {
        return "-fx-font-size:13px;-fx-padding:13 16;-fx-background-radius:10px;" +
            "-fx-border-color:rgba(107,122,153,0.3);-fx-border-radius:10px;" +
            "-fx-background-color:rgba(255,255,255,0.05);" +
            "-fx-text-fill:" + TEXT_W + ";-fx-prompt-text-fill:" + TEXT_DIM + ";";
    }
    private String inputFocusStyle() {
        return "-fx-font-size:13px;-fx-padding:13 16;-fx-background-radius:10px;" +
            "-fx-border-color:" + TEAL + ";-fx-border-radius:10px;-fx-border-width:1.5;" +
            "-fx-background-color:rgba(0,212,170,0.06);" +
            "-fx-text-fill:" + TEXT_W + ";-fx-prompt-text-fill:" + TEXT_DIM + ";";
    }
    private String loginBtnStyle(boolean hov) {
        return hov
            ? "-fx-background-color:linear-gradient(to right,#00F0C0,#1A80FF);" +
              "-fx-text-fill:#050D1A;-fx-font-size:14px;-fx-font-weight:bold;" +
              "-fx-background-radius:12px;-fx-padding:14 20;-fx-cursor:hand;" +
              "-fx-effect:dropshadow(gaussian,rgba(0,212,170,0.7),24,0,0,6);"
            : "-fx-background-color:linear-gradient(to right," + TEAL + "," + BLUE_ACC + ");" +
              "-fx-text-fill:#050D1A;-fx-font-size:14px;-fx-font-weight:bold;" +
              "-fx-background-radius:12px;-fx-padding:14 20;-fx-cursor:hand;" +
              "-fx-effect:dropshadow(gaussian,rgba(0,212,170,0.45),16,0,0,5);";
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        if (username.isEmpty() || password.isEmpty()) { showError("Please enter your username and password."); return; }
        User user = userDAO.authenticate(username, password);
        if (user == null) { showError("Invalid credentials. Please try again."); passwordField.clear(); return; }
        SessionManager session = SessionManager.getInstance();
        session.setCurrentUser(user);
        if (user.isPatient())      session.setCurrentProfile(new PatientDAO().findByUserId(user.getId()));
        else if (user.isDoctor())  session.setCurrentProfile(new DoctorDAO().findByUserId(user.getId()));
        AppNavigator.showMain();
    }

    private void showError(String msg) {
        errorLabel.setText("⚠  " + msg);
        errorLabel.setVisible(true); errorLabel.setManaged(true);
        FadeTransition ft = new FadeTransition(Duration.millis(250), errorLabel);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    public StackPane getView() { return view; }
}
