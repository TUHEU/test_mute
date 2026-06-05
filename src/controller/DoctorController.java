package controller;

import dao.DoctorDAO;
import dao.UserDAO;
import model.Doctor;
import model.User;
import util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

public class DoctorController {

    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final UserDAO   userDAO   = new UserDAO();
    private TableView<Doctor> table;
    private TextField searchField;
    private BorderPane view;

    public DoctorController() { buildUI(); }

    private void buildUI() {
        view = new BorderPane();
        view.setPadding(new Insets(24));
        view.setStyle("-fx-background-color: #F0F4FF;");

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 16, 0));

        searchField = new TextField();
        searchField.setPromptText("🔍  Search doctors...");
        searchField.setStyle(
                "-fx-font-size: 13px; -fx-padding: 9 14; -fx-background-radius: 9px;" +
                        "-fx-border-color: #E0E3F0; -fx-border-radius: 9px; -fx-background-color: white;" +
                        "-fx-pref-width: 240px;"
        );
        searchField.textProperty().addListener((o, ov, nv) -> refreshTable(nv));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("➕  Register Doctor");
        addBtn.setStyle(
                "-fx-background-color: #3B82F6; -fx-text-fill: white;" +
                        "-fx-font-size: 13px; -fx-font-weight: bold;" +
                        "-fx-background-radius: 9px; -fx-padding: 9 18; -fx-cursor: hand;"
        );
        addBtn.setOnAction(e -> showDoctorForm(null));

        toolbar.getChildren().addAll(searchField, spacer, addBtn);

        table = buildTable();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        VBox content = new VBox(0);
        content.setStyle(
                "-fx-background-color: white; -fx-background-radius: 14px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 3);"
        );
        Label header = new Label("All Registered Doctors");
        header.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1A1A2E;" +
                        "-fx-padding: 16 18 12 18; -fx-border-color: #F0F2FA; -fx-border-width: 0 0 1 0;"
        );
        content.getChildren().addAll(header, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        view.setTop(toolbar);
        view.setCenter(content);
        refreshTable("");
    }

    @SuppressWarnings("unchecked")
    private TableView<Doctor> buildTable() {
        TableView<Doctor> t = new TableView<>();

        TableColumn<Doctor, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getFullName()));

        TableColumn<Doctor, String> specCol = new TableColumn<>("Specialization");
        specCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getSpecializationName()));

        TableColumn<Doctor, String> licCol = new TableColumn<>("License #");
        licCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getLicenseNumber()));

        TableColumn<Doctor, String> expCol = new TableColumn<>("Experience");
        expCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getYearsExperience() + " yrs"));
        expCol.setMaxWidth(90);

        TableColumn<Doctor, String> feeCol = new TableColumn<>("Fee ($)");
        feeCol.setCellValueFactory(cd -> new SimpleStringProperty(String.format("%.2f", cd.getValue().getConsultationFee())));
        feeCol.setMaxWidth(80);

        TableColumn<Doctor, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEmail()));

        TableColumn<Doctor, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn   = new Button("✏ Edit");
            private final Button deleteBtn = new Button("🗑 Delete");
            private final HBox box = new HBox(6, editBtn, deleteBtn);
            {
                editBtn.setStyle(outlineBtn());
                deleteBtn.setStyle(dangerBtn());
                box.setAlignment(Pos.CENTER);
                editBtn.setOnAction(e -> showDoctorForm(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> {
                    Doctor d = getTableView().getItems().get(getIndex());
                    if (AlertUtil.showConfirm("Delete", "Delete " + d.getFullName() + "?")) {
                        doctorDAO.delete(d.getId());
                        userDAO.delete(d.getUserId());
                        refreshTable(searchField.getText());
                    }
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
        actionsCol.setMinWidth(160);

        t.getColumns().addAll(nameCol, specCol, licCol, expCol, feeCol, emailCol, actionsCol);
        return t;
    }

    private void refreshTable(String query) {
        table.getItems().clear();
        List<Doctor> doctors = query == null || query.isBlank()
                ? doctorDAO.findAll()
                : doctorDAO.search(query);
        table.getItems().addAll(doctors);
    }

    // ── Doctor Form Dialog (same logic as original) ──────────────────────────
    private void showDoctorForm(Doctor existing) {
        Dialog<Doctor> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Register New Doctor" : "Edit Doctor");
        dialog.getDialogPane().setPrefWidth(500);

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        dialog.getDialogPane().lookupButton(saveType).setStyle(
                "-fx-background-color: #3B82F6; -fx-text-fill: white; -fx-font-weight: bold;" +
                        "-fx-background-radius: 8px; -fx-padding: 8 18; -fx-cursor: hand;"
        );

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        TextField fnField    = field("First Name");
        TextField lnField    = field("Last Name");
        TextField emailField = field("Email");
        TextField phoneField = field("Phone");
        TextField licField   = field("License Number");
        TextField expField   = field("Years Experience");
        TextField feeField   = field("Consultation Fee");
        TextArea  bioArea    = new TextArea();
        bioArea.setPromptText("Short bio...");
        bioArea.setPrefRowCount(3);
        bioArea.setPrefWidth(240);

        List<String[]> specs = doctorDAO.getSpecializations();
        ComboBox<String> specBox = new ComboBox<>();
        for (String[] s : specs) specBox.getItems().add(s[1]);
        specBox.setPromptText("Specialization");
        specBox.setPrefWidth(240);

        TextField     userField = field("Username");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.setPrefWidth(240);

        if (existing != null) {
            fnField.setText(existing.getFirstName());
            lnField.setText(existing.getLastName());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
            licField.setText(existing.getLicenseNumber());
            expField.setText(String.valueOf(existing.getYearsExperience()));
            feeField.setText(String.valueOf(existing.getConsultationFee()));
            bioArea.setText(existing.getBio() != null ? existing.getBio() : "");
            specBox.setValue(existing.getSpecializationName());
            userField.setDisable(true);
            passField.setDisable(true);
        }

        int row = 0;
        grid.add(lbl("First Name*"),       0, row); grid.add(fnField,    1, row++);
        grid.add(lbl("Last Name*"),        0, row); grid.add(lnField,    1, row++);
        grid.add(lbl("Email*"),            0, row); grid.add(emailField, 1, row++);
        grid.add(lbl("Phone"),             0, row); grid.add(phoneField, 1, row++);
        grid.add(lbl("Specialization"),    0, row); grid.add(specBox,    1, row++);
        grid.add(lbl("License #*"),        0, row); grid.add(licField,   1, row++);
        grid.add(lbl("Experience (yrs)"),  0, row); grid.add(expField,   1, row++);
        grid.add(lbl("Fee ($)"),           0, row); grid.add(feeField,   1, row++);
        grid.add(lbl("Bio"),               0, row); grid.add(bioArea,    1, row++);

        if (existing == null) {
            grid.add(new Separator(), 0, row++, 2, 1);
            grid.add(lbl("Username*"), 0, row); grid.add(userField, 1, row++);
            grid.add(lbl("Password*"), 0, row); grid.add(passField, 1, row++);
        }

        ScrollPane sp = new ScrollPane(grid);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent;");
        dialog.getDialogPane().setContent(sp);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;
            if (fnField.getText().isBlank() || lnField.getText().isBlank() || licField.getText().isBlank()) {
                AlertUtil.showError("Validation", "Name and license are required."); return null;
            }
            Doctor d = existing != null ? existing : new Doctor();
            d.setFirstName(fnField.getText().trim());
            d.setLastName(lnField.getText().trim());
            d.setEmail(emailField.getText().trim());
            d.setPhone(phoneField.getText().trim());
            d.setLicenseNumber(licField.getText().trim());
            d.setBio(bioArea.getText().trim());
            try { d.setYearsExperience(Integer.parseInt(expField.getText().trim())); } catch (Exception ignored) {}
            try { d.setConsultationFee(Double.parseDouble(feeField.getText().trim())); } catch (Exception ignored) {}
            if (specBox.getValue() != null) {
                for (String[] s : specs) {
                    if (s[1].equals(specBox.getValue())) {
                        d.setSpecializationId(Integer.parseInt(s[0]));
                        d.setSpecializationName(s[1]);
                        break;
                    }
                }
            }
            if (existing == null) {
                if (userField.getText().isBlank() || passField.getText().isBlank()) {
                    AlertUtil.showError("Validation", "Username and password required."); return null;
                }
                if (userDAO.findByUsername(userField.getText().trim()) != null) {
                    AlertUtil.showError("Validation", "Username already taken."); return null;
                }
                User u = new User();
                u.setUsername(userField.getText().trim());
                u.setPassword(passField.getText().trim());
                u.setRole("DOCTOR");
                u.setEmail(d.getEmail());
                u.setPhone(d.getPhone());
                int uid = userDAO.insert(u);
                d.setUserId(uid);
                doctorDAO.insert(d);
                util.VoiceAnnouncer.speakAppointment("New doctor " + d.getFullName() + " has been registered successfully.");
                AlertUtil.showInfo("Success", "Doctor registered successfully.");
            } else {
                doctorDAO.update(d);
                User u = userDAO.findById(d.getUserId());
                if (u != null) { u.setEmail(d.getEmail()); u.setPhone(d.getPhone()); userDAO.update(u); }
                AlertUtil.showInfo("Success", "Doctor updated successfully.");
            }
            return d;
        });

        dialog.showAndWait();
        refreshTable(searchField.getText());
    }

    private TextField field(String p) {
        TextField tf = new TextField(); tf.setPromptText(p); tf.setPrefWidth(240); return tf;
    }
    private Label lbl(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #4A5568;");
        l.setMinWidth(140); return l;
    }
    private String outlineBtn() {
        return "-fx-background-color: transparent; -fx-border-color: #CBD5E0; -fx-border-radius: 7px;" +
                "-fx-background-radius: 7px; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 4 10;";
    }
    private String dangerBtn() {
        return "-fx-background-color: #FFF1F2; -fx-text-fill: #E11D48; -fx-border-color: #FECDD3;" +
                "-fx-border-radius: 7px; -fx-background-radius: 7px; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 4 10;";
    }

    public BorderPane getView() { return view; }
}