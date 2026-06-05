package controller;

import dao.DoctorDAO;
import dao.RegistrationRequestDAO;
import dao.UserDAO;
import model.RegistrationRequest;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Self-registration form shown from the login screen.
 * Patients and Doctors fill in a multi-step form; the request goes to
 * registration_requests and waits for Admin (or Doctor for patients) to approve.
 */
public class RegistrationController {

    private final RegistrationRequestDAO reqDAO  = new RegistrationRequestDAO();
    private final UserDAO                userDAO = new UserDAO();
    private final DoctorDAO              docDAO  = new DoctorDAO();

    private StackPane view;

    // shared fields
    private ComboBox<String> roleBox;
    private TextField firstNameField, lastNameField, usernameField, emailField, phoneField;
    private PasswordField passwordField, confirmField;

    // patient-specific
    private ComboBox<String> genderBox, bloodTypeBox;
    private TextField addressField;

    // doctor-specific
    private TextField licenseField, expField, bioField;
    private ComboBox<String> specBox;

    // dynamic container that switches between patient/doctor fields
    private VBox roleFields;

    private Label errorLabel, successLabel;

    private static final String TEAL     = "#00D4AA";
    private static final String BLUE_ACC = "#1A6EFA";
    private static final String TEXT_DIM = "#6B7A99";
    private static final String TEXT_W   = "#EEF2FF";
    private static final String PAGE_BG  = "linear-gradient(to bottom right, #050D1A, #0A1628, #0D1F3C)";

    // Specialization name → rough id mapping (mirrors DB seed data)
    private static final Map<String, Integer> SPEC_MAP = new LinkedHashMap<>();
    static {
        SPEC_MAP.put("General Practice", 1);
        SPEC_MAP.put("Cardiology", 2);
        SPEC_MAP.put("Pediatrics", 3);
        SPEC_MAP.put("Orthopedics", 4);
        SPEC_MAP.put("Dermatology", 5);
        SPEC_MAP.put("Neurology", 6);
        SPEC_MAP.put("Oncology", 7);
        SPEC_MAP.put("Gynecology", 8);
        SPEC_MAP.put("Psychiatry", 9);
        SPEC_MAP.put("Ophthalmology", 10);
    }

    public RegistrationController() { buildUI(); }

    private void buildUI() {
        StackPane bg = new StackPane();
        bg.setStyle("-fx-background-color: " + PAGE_BG + ";");

        // decorative orbs
        StackPane orb1 = new StackPane();
        orb1.setMouseTransparent(true);
        orb1.setStyle("-fx-background-color:rgba(0,212,170,0.10);-fx-background-radius:260px;" +
            "-fx-min-width:500px;-fx-min-height:500px;-fx-max-width:500px;-fx-max-height:500px;");
        StackPane.setAlignment(orb1, Pos.TOP_RIGHT);
        orb1.setTranslateX(180); orb1.setTranslateY(-200);

        ScrollPane scroll = new ScrollPane();
        scroll.setStyle("-fx-background:transparent;-fx-background-color:transparent;");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox center = new VBox(0);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(40, 20, 40, 20));

        // Card
        VBox card = new VBox(16);
        card.setStyle(
            "-fx-background-color:rgba(10,22,40,0.96);" +
            "-fx-background-radius:24px;-fx-padding:40 44 36 44;" +
            "-fx-max-width:540px;-fx-min-width:480px;" +
            "-fx-border-color:rgba(0,212,170,0.2);-fx-border-radius:24px;-fx-border-width:1;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,212,170,0.2),50,0,0,16);");
        card.setMaxWidth(540);

        // Header
        HBox header = new HBox(14); header.setAlignment(Pos.CENTER_LEFT);
        StackPane logo = new StackPane();
        logo.setStyle("-fx-background-color:linear-gradient(to bottom right," + TEAL + "," + BLUE_ACC + ");" +
            "-fx-background-radius:14px;-fx-min-width:50px;-fx-min-height:50px;" +
            "-fx-max-width:50px;-fx-max-height:50px;");
        Text logoIc = new Text("⚕"); logoIc.setStyle("-fx-font-size:24px;-fx-fill:white;");
        logo.getChildren().add(logoIc);
        VBox hdTxt = new VBox(2);
        Text hdTitle = new Text("Create Account");
        hdTitle.setStyle("-fx-fill:" + TEXT_W + ";-fx-font-size:26px;-fx-font-weight:bold;");
        Text hdSub = new Text("Apply to join MedCare Pro");
        hdSub.setStyle("-fx-fill:" + TEXT_DIM + ";-fx-font-size:12px;");
        hdTxt.getChildren().addAll(hdTitle, hdSub);
        header.getChildren().addAll(logo, hdTxt);

        StackPane div = new StackPane();
        div.setStyle("-fx-background-color:linear-gradient(to right," + TEAL + "," + BLUE_ACC + ",transparent);" +
            "-fx-min-height:1px;-fx-max-height:1px;");

        // Role selector
        Label roleLbl = sectionLabel("I AM APPLYING AS");
        roleBox = new ComboBox<>();
        roleBox.getItems().addAll("PATIENT", "DOCTOR");
        roleBox.setValue("PATIENT");
        roleBox.setStyle(comboStyle());
        roleBox.setMaxWidth(Double.MAX_VALUE);
        roleBox.setOnAction(e -> switchRoleFields());

        // Common fields
        Label nameLbl = sectionLabel("FULL NAME");
        HBox nameRow = new HBox(10);
        firstNameField = styledField("First name");
        lastNameField  = styledField("Last name");
        HBox.setHgrow(firstNameField, Priority.ALWAYS);
        HBox.setHgrow(lastNameField,  Priority.ALWAYS);
        nameRow.getChildren().addAll(firstNameField, lastNameField);

        Label credLbl  = sectionLabel("LOGIN CREDENTIALS");
        usernameField  = styledField("Choose a username");
        emailField     = styledField("Email address");
        phoneField     = styledField("Phone number");

        Label passLbl  = sectionLabel("PASSWORD");
        passwordField  = styledPass("Create a password");
        confirmField   = styledPass("Confirm password");

        // show/hide password toggles
        HBox passRow = passwordRow(passwordField);
        HBox confRow = passwordRow(confirmField);

        // Role-specific fields container
        roleFields = new VBox(10);
        buildPatientFields(); // default to patient

        errorLabel = new Label("");
        errorLabel.setWrapText(true);
        errorLabel.setStyle("-fx-text-fill:#FF6B6B;-fx-font-size:12px;" +
            "-fx-background-color:rgba(255,107,107,0.1);-fx-background-radius:8px;" +
            "-fx-padding:8 14;-fx-border-color:rgba(255,107,107,0.3);-fx-border-radius:8px;");
        errorLabel.setVisible(false); errorLabel.setManaged(false);

        successLabel = new Label("");
        successLabel.setWrapText(true);
        successLabel.setStyle("-fx-text-fill:#00D4AA;-fx-font-size:12px;" +
            "-fx-background-color:rgba(0,212,170,0.1);-fx-background-radius:8px;" +
            "-fx-padding:10 14;-fx-border-color:rgba(0,212,170,0.3);-fx-border-radius:8px;");
        successLabel.setVisible(false); successLabel.setManaged(false);

        Button submitBtn = new Button("Submit Application  →");
        submitBtn.setStyle(btnStyle(false));
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        submitBtn.setOnAction(e -> handleSubmit());
        submitBtn.setOnMouseEntered(e -> submitBtn.setStyle(btnStyle(true)));
        submitBtn.setOnMouseExited(e  -> submitBtn.setStyle(btnStyle(false)));

        // Back to login link
        HBox backRow = new HBox();
        backRow.setAlignment(Pos.CENTER);
        Label backLbl = new Label("Already have an account?  ");
        backLbl.setStyle("-fx-font-size:12px;-fx-text-fill:" + TEXT_DIM + ";");
        Button backBtn = new Button("Sign In");
        backBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:" + TEAL + ";" +
            "-fx-font-size:12px;-fx-cursor:hand;-fx-border-color:transparent;-fx-padding:0;");
        backBtn.setOnAction(e -> AppNavigator.showLogin());
        backRow.getChildren().addAll(backLbl, backBtn);

        card.getChildren().addAll(
            header, div,
            roleLbl, roleBox,
            nameLbl, nameRow,
            credLbl, usernameField, emailField, phoneField,
            passLbl, passRow, confRow,
            roleFields,
            errorLabel, successLabel,
            submitBtn, backRow
        );

        // Animate card in
        card.setOpacity(0); card.setTranslateY(24);
        ParallelTransition pt = new ParallelTransition();
        FadeTransition ft = new FadeTransition(Duration.millis(600), card); ft.setFromValue(0); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), card); tt.setFromY(24); tt.setToY(0);
        pt.getChildren().addAll(ft, tt); pt.play();

        center.getChildren().add(card);
        scroll.setContent(center);
        bg.getChildren().addAll(orb1, scroll);
        bg.setMaxWidth(Double.MAX_VALUE);
        bg.setMaxHeight(Double.MAX_VALUE);
        view = bg;
    }

    // ── Role-specific field builders ──────────────────────────────────────

    private void buildPatientFields() {
        roleFields.getChildren().clear();
        Label lbl = sectionLabel("PATIENT DETAILS");

        genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female", "Other");
        genderBox.setPromptText("Select gender");
        genderBox.setStyle(comboStyle());
        genderBox.setMaxWidth(Double.MAX_VALUE);

        bloodTypeBox = new ComboBox<>();
        bloodTypeBox.getItems().addAll("A+","A-","B+","B-","AB+","AB-","O+","O-","Unknown");
        bloodTypeBox.setPromptText("Blood type");
        bloodTypeBox.setStyle(comboStyle());
        bloodTypeBox.setMaxWidth(Double.MAX_VALUE);

        HBox row = new HBox(10);
        HBox.setHgrow(genderBox, Priority.ALWAYS);
        HBox.setHgrow(bloodTypeBox, Priority.ALWAYS);
        row.getChildren().addAll(genderBox, bloodTypeBox);

        addressField = styledField("Home address");

        Label note = new Label("ℹ  Your application will be reviewed by an Admin or Doctor.");
        note.setStyle("-fx-font-size:11px;-fx-text-fill:" + TEXT_DIM + ";-fx-wrap-text:true;");

        roleFields.getChildren().addAll(lbl, row, addressField, note);
    }

    private void buildDoctorFields() {
        roleFields.getChildren().clear();
        Label lbl = sectionLabel("DOCTOR DETAILS");

        specBox = new ComboBox<>();
        specBox.getItems().addAll(SPEC_MAP.keySet());
        specBox.setPromptText("Select specialization");
        specBox.setStyle(comboStyle());
        specBox.setMaxWidth(Double.MAX_VALUE);

        licenseField = styledField("Medical license number");
        expField     = styledField("Years of experience");
        bioField     = styledField("Short professional bio");

        Label note = new Label("ℹ  Doctor applications can only be approved by an Admin.");
        note.setStyle("-fx-font-size:11px;-fx-text-fill:" + TEXT_DIM + ";-fx-wrap-text:true;");

        roleFields.getChildren().addAll(lbl, specBox, licenseField, expField, bioField, note);
    }

    private void switchRoleFields() {
        if ("PATIENT".equals(roleBox.getValue())) buildPatientFields();
        else buildDoctorFields();
    }

    // ── Submit handler ────────────────────────────────────────────────────

    private void handleSubmit() {
        hideMessages();

        String role       = roleBox.getValue();
        String firstName  = firstNameField.getText().trim();
        String lastName   = lastNameField.getText().trim();
        String username   = usernameField.getText().trim();
        String email      = emailField.getText().trim();
        String phone      = phoneField.getText().trim();
        String password   = passwordField.getText();
        String confirm    = confirmField.getText();

        // Basic validation
        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() ||
            email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all required fields.");
            return;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }
        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }
        if (!email.contains("@")) {
            showError("Please enter a valid email address.");
            return;
        }

        // Check username not already taken
        if (userDAO.findByUsername(username) != null) {
            showError("Username '" + username + "' is already taken. Please choose another.");
            return;
        }
        if (reqDAO.usernameExists(username)) {
            showError("A pending application with this username already exists.");
            return;
        }

        // Build extra_info string
        String extraInfo;
        if ("PATIENT".equals(role)) {
            String gender    = genderBox.getValue()    != null ? genderBox.getValue()    : "";
            String bloodType = bloodTypeBox.getValue() != null ? bloodTypeBox.getValue() : "Unknown";
            String address   = addressField.getText().trim();
            extraInfo = "gender=" + gender + ";bloodType=" + bloodType + ";address=" + address;
        } else {
            if (specBox.getValue() == null) { showError("Please select your specialization."); return; }
            String specId = String.valueOf(SPEC_MAP.getOrDefault(specBox.getValue(), 1));
            String license = licenseField.getText().trim();
            String exp     = expField.getText().trim();
            String bio     = bioField.getText().trim();
            if (license.isEmpty()) { showError("Please enter your license number."); return; }
            extraInfo = "specId=" + specId + ";license=" + license + ";experience=" + exp + ";bio=" + bio;
        }

        // Save
        RegistrationRequest req = new RegistrationRequest();
        req.setRole(role);
        req.setFirstName(firstName);
        req.setLastName(lastName);
        req.setUsername(username);
        req.setEmail(email);
        req.setPhone(phone);
        req.setPassword(password);
        req.setExtraInfo(extraInfo);

        int id = reqDAO.insert(req);
        if (id > 0) {
            showSuccess("✅  Application submitted! An administrator will review your request. " +
                        "You will be able to log in once approved.");
            clearForm();
        } else {
            showError("Could not submit application. Please try again or contact support.");
        }
    }

    // ── UI helpers ────────────────────────────────────────────────────────

    private HBox passwordRow(PasswordField pf) {
        TextField tf = new TextField();
        tf.setStyle(inputStyle());
        tf.setVisible(false); tf.setManaged(false);
        tf.textProperty().bindBidirectional(pf.textProperty());

        Button eye = new Button("👁");
        eye.setStyle("-fx-background-color:transparent;-fx-text-fill:" + TEXT_DIM + ";" +
            "-fx-cursor:hand;-fx-padding:0 6;-fx-border-color:transparent;-fx-font-size:14px;");
        eye.setOnAction(e -> {
            boolean showing = tf.isVisible();
            tf.setVisible(!showing); tf.setManaged(!showing);
            pf.setVisible(showing);  pf.setManaged(showing);
        });

        StackPane fieldStack = new StackPane();
        HBox.setHgrow(fieldStack, Priority.ALWAYS);
        fieldStack.getChildren().addAll(pf, tf);

        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getChildren().addAll(fieldStack, eye);
        return row;
    }

    private Label sectionLabel(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_DIM + ";-fx-letter-spacing:1.5px;");
        return l;
    }
    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(inputStyle());
        tf.focusedProperty().addListener((o,ov,foc) -> tf.setStyle(foc ? inputFocusStyle() : inputStyle()));
        return tf;
    }
    private PasswordField styledPass(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setStyle(inputStyle());
        pf.focusedProperty().addListener((o,ov,foc) -> pf.setStyle(foc ? inputFocusStyle() : inputStyle()));
        return pf;
    }
    private String inputStyle() {
        return "-fx-font-size:13px;-fx-padding:12 14;-fx-background-radius:10px;" +
            "-fx-border-color:rgba(107,122,153,0.3);-fx-border-radius:10px;" +
            "-fx-background-color:rgba(255,255,255,0.05);" +
            "-fx-text-fill:" + TEXT_W + ";-fx-prompt-text-fill:" + TEXT_DIM + ";";
    }
    private String inputFocusStyle() {
        return "-fx-font-size:13px;-fx-padding:12 14;-fx-background-radius:10px;" +
            "-fx-border-color:" + TEAL + ";-fx-border-radius:10px;-fx-border-width:1.5;" +
            "-fx-background-color:rgba(0,212,170,0.06);" +
            "-fx-text-fill:" + TEXT_W + ";-fx-prompt-text-fill:" + TEXT_DIM + ";";
    }
    private String comboStyle() {
        return "-fx-font-size:13px;-fx-padding:4 10;-fx-background-radius:10px;" +
            "-fx-border-color:rgba(107,122,153,0.3);-fx-border-radius:10px;" +
            "-fx-background-color:rgba(255,255,255,0.05);" +
            "-fx-text-fill:" + TEXT_W + ";";
    }
    private String btnStyle(boolean hov) {
        return hov
            ? "-fx-background-color:linear-gradient(to right,#00F0C0,#1A80FF);" +
              "-fx-text-fill:#050D1A;-fx-font-size:14px;-fx-font-weight:bold;" +
              "-fx-background-radius:12px;-fx-padding:13 20;-fx-cursor:hand;"
            : "-fx-background-color:linear-gradient(to right," + TEAL + "," + BLUE_ACC + ");" +
              "-fx-text-fill:#050D1A;-fx-font-size:14px;-fx-font-weight:bold;" +
              "-fx-background-radius:12px;-fx-padding:13 20;-fx-cursor:hand;";
    }

    private void showError(String msg) {
        errorLabel.setText("⚠  " + msg);
        errorLabel.setVisible(true); errorLabel.setManaged(true);
        successLabel.setVisible(false); successLabel.setManaged(false);
        FadeTransition ft = new FadeTransition(Duration.millis(220), errorLabel);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }
    private void showSuccess(String msg) {
        successLabel.setText(msg);
        successLabel.setVisible(true); successLabel.setManaged(true);
        errorLabel.setVisible(false); errorLabel.setManaged(false);
        FadeTransition ft = new FadeTransition(Duration.millis(220), successLabel);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }
    private void hideMessages() {
        errorLabel.setVisible(false); errorLabel.setManaged(false);
        successLabel.setVisible(false); successLabel.setManaged(false);
    }
    private void clearForm() {
        firstNameField.clear(); lastNameField.clear();
        usernameField.clear(); emailField.clear(); phoneField.clear();
        passwordField.clear(); confirmField.clear();
        switchRoleFields();
    }

    public StackPane getView() { return view; }
}
