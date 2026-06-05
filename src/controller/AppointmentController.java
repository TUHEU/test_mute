package controller;

import dao.AppointmentDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.Appointment;
import model.Doctor;
import model.Patient;
import model.User;
import util.AlertUtil;
import util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AppointmentController {

    private final AppointmentDAO apptDAO   = new AppointmentDAO();
    private final PatientDAO     patDAO    = new PatientDAO();
    private final DoctorDAO      docDAO    = new DoctorDAO();
    private final SessionManager session   = SessionManager.getInstance();

    private TableView<Appointment> table;
    private ComboBox<String> filterStatus;
    private BorderPane view;

    public AppointmentController() { buildUI(); }

    private void buildUI() {
        view = new BorderPane();
        view.setPadding(new Insets(24));
        view.setStyle("-fx-background-color: #F0F4FF;");

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 16, 0));

        filterStatus = new ComboBox<>();
        filterStatus.getItems().addAll("ALL", "SCHEDULED", "COMPLETED", "CANCELLED", "NO_SHOW");
        filterStatus.setValue("ALL");
        filterStatus.setOnAction(e -> refreshTable());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button bookBtn = new Button("+ Book Appointment");
        bookBtn.getStyleClass().add("btn-accent");
        bookBtn.setOnAction(e -> showBookingForm());

        toolbar.getChildren().addAll(new Label("Filter by status:"), filterStatus, spacer, bookBtn);

        table = buildTable();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        VBox content = new VBox(0);
        content.setStyle("-fx-background-color: white; -fx-background-radius: 14px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 3);");
        Label header = new Label("Appointments");
        header.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1A1A2E; -fx-padding: 16 18 12 18; -fx-border-color: #F0F2FA; -fx-border-width: 0 0 1 0;");
        content.getChildren().addAll(header, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        view.setTop(toolbar);
        view.setCenter(content);
        refreshTable();
    }

    @SuppressWarnings("unchecked")
    private TableView<Appointment> buildTable() {
        TableView<Appointment> t = new TableView<>();
        

        TableColumn<Appointment, String> patCol = new TableColumn<>("Patient");
        patCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPatientName()));

        TableColumn<Appointment, String> docCol = new TableColumn<>("Doctor");
        docCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDoctorName()));

        TableColumn<Appointment, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getAppointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))));

        TableColumn<Appointment, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getAppointmentTime().format(DateTimeFormatter.ofPattern("HH:mm"))));
        timeCol.setMaxWidth(80);

        TableColumn<Appointment, String> durCol = new TableColumn<>("Duration");
        durCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDurationMinutes() + " min"));
        durCol.setMaxWidth(80);

        TableColumn<Appointment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatus()));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle(switch (s) {
                    case "SCHEDULED"  -> "-fx-text-fill:#2B6CB0;-fx-font-weight:bold;";
                    case "COMPLETED"  -> "-fx-text-fill:#276749;-fx-font-weight:bold;";
                    case "CANCELLED"  -> "-fx-text-fill:#C53030;-fx-font-weight:bold;";
                    default           -> "-fx-text-fill:#744210;-fx-font-weight:bold;";
                });
            }
        });

        TableColumn<Appointment, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getReason()));

        TableColumn<Appointment, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(200);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button cancelBtn   = new Button("✕ Cancel");
            private final Button completeBtn = new Button("✓ Complete");
            private final Button noShowBtn   = new Button("⊘ No Show");
            private final HBox box = new HBox(4, cancelBtn, completeBtn, noShowBtn);
            {
                cancelBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                completeBtn.getStyleClass().addAll("btn-accent", "btn-sm");
                noShowBtn.getStyleClass().addAll("btn-outline", "btn-sm");
                box.setAlignment(Pos.CENTER);

                cancelBtn.setOnAction(e -> {
                    Appointment a = getTableView().getItems().get(getIndex());
                    if ("SCHEDULED".equals(a.getStatus()) && AlertUtil.showConfirm("Cancel", "Cancel this appointment?")) {
                        apptDAO.updateStatus(a.getId(), "CANCELLED");
                        refreshTable();
                    }
                });
                completeBtn.setOnAction(e -> {
                    Appointment a = getTableView().getItems().get(getIndex());
                    if ("SCHEDULED".equals(a.getStatus())) {
                        apptDAO.updateStatus(a.getId(), "COMPLETED");
                        refreshTable();
                    }
                });
                noShowBtn.setOnAction(e -> {
                    Appointment a = getTableView().getItems().get(getIndex());
                    if ("SCHEDULED".equals(a.getStatus())) {
                        apptDAO.updateStatus(a.getId(), "NO_SHOW");
                        refreshTable();
                    }
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                Appointment a = getTableView().getItems().get(getIndex());
                cancelBtn.setDisable(!"SCHEDULED".equals(a.getStatus()));
                completeBtn.setDisable(!"SCHEDULED".equals(a.getStatus()));
                noShowBtn.setDisable(!"SCHEDULED".equals(a.getStatus()));
                setGraphic(box);
            }
        });

        t.getColumns().addAll(patCol, docCol, dateCol, timeCol, durCol, statusCol, reasonCol, actionsCol);
        return t;
    }

    private void refreshTable() {
        table.getItems().clear();
        User user = session.getCurrentUser();
        List<Appointment> all;

        if (user.isPatient()) {
            Patient p = (Patient) session.getCurrentProfile();
            all = p != null ? apptDAO.findByPatient(p.getId()) : apptDAO.findAll();
        } else if (user.isDoctor()) {
            Doctor d = (Doctor) session.getCurrentProfile();
            all = d != null ? apptDAO.findByDoctor(d.getId()) : apptDAO.findAll();
        } else {
            all = apptDAO.findAll();
        }

        String filter = filterStatus.getValue();
        if (!"ALL".equals(filter)) all.removeIf(a -> !filter.equals(a.getStatus()));
        table.getItems().addAll(all);
    }

    // ─── Booking Form ────────────────────────────────────────────────────────────
    private void showBookingForm() {
        Dialog<Appointment> dialog = new Dialog<>();
        dialog.setTitle("Book Appointment");
        dialog.getDialogPane().setPrefWidth(460);

        ButtonType bookType = new ButtonType("Book", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(bookType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(14); grid.setPadding(new Insets(20));

        // Patient selector
        ComboBox<Patient> patientBox = new ComboBox<>();
        patientBox.getItems().addAll(patDAO.findAll());
        patientBox.setPromptText("Select Patient");
        patientBox.setPrefWidth(260);
        if (session.getCurrentUser().isPatient()) {
            Patient p = (Patient) session.getCurrentProfile();
            if (p != null) { patientBox.getItems().clear(); patientBox.getItems().add(p); patientBox.setValue(p); patientBox.setDisable(true); }
        }

        // Doctor selector
        ComboBox<Doctor> doctorBox = new ComboBox<>();
        doctorBox.getItems().addAll(docDAO.findAll());
        doctorBox.setPromptText("Select Doctor");
        doctorBox.setPrefWidth(260);
        if (session.getCurrentUser().isDoctor()) {
            Doctor d = (Doctor) session.getCurrentProfile();
            if (d != null) { doctorBox.getItems().clear(); doctorBox.getItems().add(d); doctorBox.setValue(d); doctorBox.setDisable(true); }
        }

        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        datePicker.setDayCellFactory(dp -> new DateCell() {
            @Override public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        ComboBox<String> timeBox = new ComboBox<>();
        for (int h = 8; h <= 17; h++) {
            timeBox.getItems().add(String.format("%02d:00", h));
            timeBox.getItems().add(String.format("%02d:30", h));
        }
        timeBox.setValue("09:00");
        timeBox.setPrefWidth(120);

        ComboBox<Integer> durBox = new ComboBox<>();
        durBox.getItems().addAll(15, 30, 45, 60);
        durBox.setValue(30);
        durBox.setPrefWidth(100);

        TextArea reasonArea = new TextArea();
        reasonArea.setPromptText("Reason for visit...");
        reasonArea.setPrefRowCount(3);
        reasonArea.setPrefWidth(260);

        int row = 0;
        grid.add(lbl("Patient*"), 0, row); grid.add(patientBox, 1, row++);
        grid.add(lbl("Doctor*"), 0, row);  grid.add(doctorBox, 1, row++);
        grid.add(lbl("Date*"), 0, row);    grid.add(datePicker, 1, row++);
        grid.add(lbl("Time*"), 0, row);    grid.add(timeBox, 1, row++);
        grid.add(lbl("Duration (min)"), 0, row); grid.add(durBox, 1, row++);
        grid.add(lbl("Reason"), 0, row);   grid.add(reasonArea, 1, row++);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != bookType) return null;
            if (patientBox.getValue() == null || doctorBox.getValue() == null ||
                datePicker.getValue() == null || timeBox.getValue() == null) {
                AlertUtil.showError("Validation", "Please fill all required fields."); return null;
            }

            LocalDate date = datePicker.getValue();
            LocalTime time = LocalTime.parse(timeBox.getValue());
            int doctorId   = doctorBox.getValue().getId();
            int duration   = durBox.getValue();

            // Conflict check
            List<Appointment> existing = apptDAO.findByDoctorAndDate(doctorId, date);
            for (Appointment ex : existing) {
                LocalTime exStart = ex.getAppointmentTime();
                LocalTime exEnd   = exStart.plusMinutes(ex.getDurationMinutes());
                LocalTime newEnd  = time.plusMinutes(duration);
                if (time.isBefore(exEnd) && newEnd.isAfter(exStart)) {
                    AlertUtil.showError("Scheduling Conflict",
                        "The doctor already has an appointment at " + exStart +
                        ". Please choose a different time.");
                    return null;
                }
            }

            Appointment a = new Appointment();
            a.setPatientId(patientBox.getValue().getId());
            a.setDoctorId(doctorId);
            a.setAppointmentDate(date);
            a.setAppointmentTime(time);
            a.setDurationMinutes(duration);
            a.setStatus("SCHEDULED");
            a.setReason(reasonArea.getText().trim());
            int id = apptDAO.insert(a);
            if (id > 0) {
                String patName = patientBox.getValue().getFullName();
                String docName = doctorBox.getValue().getFullName();
                util.VoiceAnnouncer.speakAppointment(
                    "Appointment booked for " + patName + " with " + docName +
                    " on " + date + " at " + time + ".");
                AlertUtil.showInfo("Success", "Appointment booked successfully!");
            }
            return a;
        });

        dialog.showAndWait();
        refreshTable();
    }

    private Label lbl(String t) { Label l = new Label(t); l.getStyleClass().add("field-label"); l.setMinWidth(130); return l; }
    public BorderPane getView() { return view; }
}
