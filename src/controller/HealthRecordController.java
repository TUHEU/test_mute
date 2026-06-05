package controller;

import dao.HealthRecordDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.Doctor;
import model.HealthRecord;
import model.Patient;
import model.User;
import util.AlertUtil;
import util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HealthRecordController {

    private final HealthRecordDAO recordDAO = new HealthRecordDAO();
    private final PatientDAO      patDAO    = new PatientDAO();
    private final DoctorDAO       docDAO    = new DoctorDAO();
    private final SessionManager  session   = SessionManager.getInstance();

    private TableView<HealthRecord> table;
    private ComboBox<Patient> patientFilter;
    private BorderPane view;

    private static final String PAGE_BG = "#0D1424";
    private static final String CARD_BG = "#0A1628";
    private static final String TEAL    = "#00D4AA";
    private static final String BLUE    = "#1A6EFA";
    private static final String TEXT_W  = "#EEF2FF";
    private static final String TEXT_DIM = "#6B7A99";

    public HealthRecordController() { buildUI(); }

    private void buildUI() {
        view = new BorderPane();
        view.setPadding(new Insets(24));
        view.setStyle("-fx-background-color:" + PAGE_BG + ";");

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 16, 0));

        User user = session.getCurrentUser();

        // Admin and Doctor can filter by patient
        if (!user.isPatient()) {
            patientFilter = new ComboBox<>();
            patientFilter.getItems().add(null);
            patientFilter.getItems().addAll(patDAO.findAll());
            patientFilter.setPromptText("All Patients");
            patientFilter.setStyle(
                "-fx-font-size:12px;-fx-background-color:rgba(255,255,255,0.05);" +
                "-fx-border-color:rgba(0,212,170,0.2);-fx-border-radius:8px;-fx-background-radius:8px;" +
                "-fx-text-fill:" + TEXT_W + ";");
            patientFilter.setConverter(new javafx.util.StringConverter<>() {
                @Override public String toString(Patient p)      { return p == null ? "All Patients" : p.getFullName(); }
                @Override public Patient fromString(String s)    { return null; }
            });
            patientFilter.setOnAction(e -> refreshTable());
            toolbar.getChildren().addAll(new Label("Filter by patient:"), patientFilter);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        if (!user.isPatient()) {
            Button addBtn = new Button("➕  Add Health Record");
            addBtn.setStyle(accentBtn());
            addBtn.setOnMouseEntered(e -> addBtn.setStyle(accentBtnHov()));
            addBtn.setOnMouseExited(e  -> addBtn.setStyle(accentBtn()));
            addBtn.setOnAction(e -> showRecordForm());
            toolbar.getChildren().addAll(spacer, addBtn);
        } else {
            toolbar.getChildren().add(spacer);
        }

        table = buildTable();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        VBox content = new VBox(0);
        content.setStyle(
            "-fx-background-color:" + CARD_BG + ";-fx-background-radius:16px;" +
            "-fx-border-color:rgba(255,255,255,0.06);-fx-border-radius:16px;-fx-border-width:1;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.4),18,0,0,4);");

        HBox contentHdr = new HBox(12);
        contentHdr.setAlignment(Pos.CENTER_LEFT);
        contentHdr.setStyle("-fx-padding:16 18 12 18;-fx-border-color:rgba(255,255,255,0.05);-fx-border-width:0 0 1 0;");
        Label header = new Label("📋  Health Records");
        header.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_W + ";");

        // Access note for role
        Label accessNote = new Label(
            user.isAdmin() ? "● Admin — Full Access"
            : user.isDoctor() ? "● Doctor — Full Access"
            : "● Patient — Personal Records Only");
        accessNote.setStyle(
            "-fx-font-size:10px;-fx-font-weight:bold;" +
            (user.isPatient() ? "-fx-text-fill:#F59E0B;" : "-fx-text-fill:" + TEAL + ";") +
            "-fx-background-color:" + (user.isPatient() ? "rgba(245,158,11,0.1)" : "rgba(0,212,170,0.1)") + ";" +
            "-fx-background-radius:6px;-fx-padding:3 8;");
        Region hdrSp = new Region(); HBox.setHgrow(hdrSp, Priority.ALWAYS);
        contentHdr.getChildren().addAll(header, hdrSp, accessNote);

        content.getChildren().addAll(contentHdr, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        view.setTop(toolbar);
        view.setCenter(content);
        refreshTable();
    }

    @SuppressWarnings("unchecked")
    private TableView<HealthRecord> buildTable() {
        TableView<HealthRecord> t = new TableView<>();
        t.setStyle("-fx-background-color:transparent;-fx-background:transparent;" +
            "-fx-table-cell-border-color:rgba(255,255,255,0.04);");
        t.setPlaceholder(new Label("No health records found"));

        TableColumn<HealthRecord,String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getRecordDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))));
        dateCol.setMaxWidth(120);
        dateCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty); setText(empty ? null : s);
                setStyle(empty ? "" : "-fx-text-fill:" + TEAL + ";-fx-font-weight:bold;");
            }
        });

        TableColumn<HealthRecord,String> patCol = new TableColumn<>("Patient");
        patCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPatientName()));

        TableColumn<HealthRecord,String> docCol = new TableColumn<>("Doctor");
        docCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDoctorName()));

        TableColumn<HealthRecord,String> diagCol = new TableColumn<>("Diagnosis");
        diagCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDiagnosis()));

        TableColumn<HealthRecord,String> bpCol = new TableColumn<>("BP");
        bpCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getBloodPressure()));
        bpCol.setMaxWidth(80);

        TableColumn<HealthRecord,String> hrCol = new TableColumn<>("HR");
        hrCol.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getHeartRate() != null ? cd.getValue().getHeartRate() + " bpm" : ""));
        hrCol.setMaxWidth(80);

        TableColumn<HealthRecord,String> tempCol = new TableColumn<>("Temp");
        tempCol.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getTemperature() != null ? cd.getValue().getTemperature() + "°C" : ""));
        tempCol.setMaxWidth(80);

        TableColumn<HealthRecord,Void> viewCol = new TableColumn<>("Details");
        viewCol.setMaxWidth(100);
        viewCol.setCellFactory(col -> new TableCell<>() {
            private final Button viewBtn = new Button("👁 View");
            { viewBtn.setStyle(tealBtn());
              viewBtn.setOnMouseEntered(e -> viewBtn.setStyle(tealBtnHov()));
              viewBtn.setOnMouseExited(e  -> viewBtn.setStyle(tealBtn()));
              viewBtn.setOnAction(e -> showRecordDetail(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : viewBtn); }
        });

        t.getColumns().addAll(dateCol, patCol, docCol, diagCol, bpCol, hrCol, tempCol, viewCol);
        return t;
    }

    private void refreshTable() {
        table.getItems().clear();
        User user = session.getCurrentUser();
        List<HealthRecord> records;
        if (user.isPatient()) {
            Patient p = (Patient) session.getCurrentProfile();
            records = p != null ? recordDAO.findByPatient(p.getId()) : recordDAO.findAll();
        } else if (patientFilter != null && patientFilter.getValue() != null) {
            records = recordDAO.findByPatient(patientFilter.getValue().getId());
        } else {
            records = recordDAO.findAll();
        }
        table.getItems().addAll(records);
    }

    private void showRecordForm() {
        Dialog<HealthRecord> dialog = new Dialog<>();
        dialog.setTitle("Add Health Record");
        dialog.getDialogPane().setPrefWidth(540);

        ButtonType saveType = new ButtonType("Save Record", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        dialog.getDialogPane().lookupButton(saveType).setStyle(
            "-fx-background-color:linear-gradient(to right," + TEAL + "," + BLUE + ");" +
            "-fx-text-fill:#050D1A;-fx-font-weight:bold;" +
            "-fx-background-radius:8px;-fx-padding:8 18;-fx-cursor:hand;");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        ComboBox<Patient> patBox = new ComboBox<>();
        patBox.getItems().addAll(patDAO.findAll()); patBox.setPromptText("Select Patient"); patBox.setPrefWidth(260);

        ComboBox<Doctor> docBox = new ComboBox<>();
        docBox.getItems().addAll(docDAO.findAll()); docBox.setPromptText("Select Doctor"); docBox.setPrefWidth(260);
        if (session.getCurrentUser().isDoctor()) {
            Doctor d = (Doctor) session.getCurrentProfile();
            if (d != null) { docBox.getItems().clear(); docBox.getItems().add(d); docBox.setValue(d); docBox.setDisable(true); }
        }

        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextArea diagArea  = ta("Diagnosis..."); TextArea sympArea  = ta("Symptoms...");
        TextArea treatArea = ta("Treatment..."); TextArea presArea  = ta("Prescription...");
        TextArea notesArea = ta("Additional notes...");
        TextField bpField = f("e.g. 120/80"); TextField hrField = f("e.g. 72");
        TextField tempField = f("e.g. 36.5"); TextField wtField = f("kg"); TextField htField = f("cm");

        int row = 0;
        grid.add(lbl("Patient*"), 0, row);        grid.add(patBox,    1, row++);
        grid.add(lbl("Doctor*"), 0, row);         grid.add(docBox,    1, row++);
        grid.add(lbl("Record Date*"), 0, row);    grid.add(datePicker,1, row++);
        grid.add(lbl("Diagnosis"), 0, row);       grid.add(diagArea,  1, row++);
        grid.add(lbl("Symptoms"), 0, row);        grid.add(sympArea,  1, row++);
        grid.add(lbl("Treatment"), 0, row);       grid.add(treatArea, 1, row++);
        grid.add(lbl("Prescription"), 0, row);    grid.add(presArea,  1, row++);
        grid.add(new Separator(), 0, row++, 2, 1);
        grid.add(lbl("Blood Pressure"), 0, row);  grid.add(bpField,   1, row++);
        grid.add(lbl("Heart Rate (bpm)"), 0, row);grid.add(hrField,   1, row++);
        grid.add(lbl("Temperature (°C)"), 0, row);grid.add(tempField, 1, row++);
        grid.add(lbl("Weight (kg)"), 0, row);     grid.add(wtField,   1, row++);
        grid.add(lbl("Height (cm)"), 0, row);     grid.add(htField,   1, row++);
        grid.add(lbl("Notes"), 0, row);           grid.add(notesArea, 1, row++);

        ScrollPane sp = new ScrollPane(grid);
        sp.setFitToWidth(true); sp.setStyle("-fx-background-color:transparent;");
        dialog.getDialogPane().setContent(sp);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;
            if (patBox.getValue() == null || docBox.getValue() == null || datePicker.getValue() == null) {
                AlertUtil.showError("Validation", "Patient, doctor and date are required."); return null;
            }
            HealthRecord r = new HealthRecord();
            r.setPatientId(patBox.getValue().getId()); r.setDoctorId(docBox.getValue().getId());
            r.setRecordDate(datePicker.getValue()); r.setDiagnosis(diagArea.getText().trim());
            r.setSymptoms(sympArea.getText().trim()); r.setTreatment(treatArea.getText().trim());
            r.setPrescription(presArea.getText().trim()); r.setBloodPressure(bpField.getText().trim());
            r.setNotes(notesArea.getText().trim());
            try { r.setHeartRate(Integer.parseInt(hrField.getText().trim())); } catch(Exception ignored){}
            try { r.setTemperature(Double.parseDouble(tempField.getText().trim())); } catch(Exception ignored){}
            try { r.setWeight(Double.parseDouble(wtField.getText().trim())); } catch(Exception ignored){}
            try { r.setHeight(Double.parseDouble(htField.getText().trim())); } catch(Exception ignored){}
            int id = recordDAO.insert(r);
            if (id > 0) AlertUtil.showInfo("Success", "Health record saved successfully.");
            return r;
        });

        dialog.showAndWait();
        refreshTable();
    }

    private void showRecordDetail(HealthRecord r) {
        Dialog<Void> d = new Dialog<>();
        d.setTitle("Health Record — " + r.getPatientName());
        d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        d.getDialogPane().setPrefWidth(540);
        d.getDialogPane().setStyle("-fx-background-color:#0A1628;");

        VBox content = new VBox(0);
        content.setStyle("-fx-background-color:#0A1628;");

        // Header
        HBox hdr = new HBox(12); hdr.setAlignment(Pos.CENTER_LEFT);
        hdr.setStyle(
            "-fx-background-color:rgba(0,212,170,0.08);-fx-padding:18 24;" +
            "-fx-border-color:rgba(0,212,170,0.15);-fx-border-width:0 0 1 0;");
        Label patLbl = new Label(r.getPatientName());
        patLbl.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_W + ";");
        Region hdrSp = new Region(); HBox.setHgrow(hdrSp, Priority.ALWAYS);
        Label dateLbl = new Label(r.getRecordDate().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        dateLbl.setStyle(
            "-fx-font-size:11px;-fx-font-weight:bold;-fx-text-fill:" + TEAL + ";" +
            "-fx-background-color:rgba(0,212,170,0.1);-fx-background-radius:6px;-fx-padding:4 10;");
        hdr.getChildren().addAll(patLbl, hdrSp, dateLbl);

        GridPane grid = new GridPane();
        grid.setHgap(20); grid.setVgap(10); grid.setPadding(new Insets(20));

        int row = 0;
        addDetail(grid, row++, "Doctor",         r.getDoctorName());
        addDetail(grid, row++, "Diagnosis",      r.getDiagnosis());
        addDetail(grid, row++, "Symptoms",       r.getSymptoms());
        addDetail(grid, row++, "Treatment",      r.getTreatment());
        addDetail(grid, row++, "Prescription",   r.getPrescription());
        addDetail(grid, row++, "Blood Pressure", r.getBloodPressure());
        addDetail(grid, row++, "Heart Rate",     r.getHeartRate() != null ? r.getHeartRate() + " bpm" : "N/A");
        addDetail(grid, row++, "Temperature",    r.getTemperature() != null ? r.getTemperature() + " °C" : "N/A");
        addDetail(grid, row++, "Weight",         r.getWeight() != null ? r.getWeight() + " kg" : "N/A");
        addDetail(grid, row++, "Height",         r.getHeight() != null ? r.getHeight() + " cm" : "N/A");
        addDetail(grid, row++, "Notes",          r.getNotes());

        content.getChildren().addAll(hdr, grid);
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true); sp.setStyle("-fx-background-color:transparent;");
        d.getDialogPane().setContent(sp);
        d.showAndWait();
    }

    private void addDetail(GridPane g, int row, String key, String val) {
        Label k = new Label(key + ":");
        k.setStyle("-fx-font-size:11px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_DIM + ";-fx-min-width:130px;");
        Label v = new Label(val != null && !val.isBlank() ? val : "—");
        v.setStyle("-fx-font-size:13px;-fx-text-fill:" + TEXT_W + ";");
        v.setWrapText(true);
        g.add(k, 0, row); g.add(v, 1, row);
    }

    private TextField f(String p)  { TextField tf = new TextField(); tf.setPromptText(p); tf.setPrefWidth(220); return tf; }
    private TextArea ta(String p)  { TextArea ta = new TextArea(); ta.setPromptText(p); ta.setPrefRowCount(2); return ta; }
    private Label lbl(String t)    { Label l = new Label(t); l.setStyle("-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:#94A3B8;"); l.setMinWidth(140); return l; }
    private String tealBtn()       { return "-fx-background-color:rgba(0,212,170,0.1);-fx-text-fill:" + TEAL + ";-fx-border-color:rgba(0,212,170,0.25);-fx-border-radius:7px;-fx-background-radius:7px;-fx-font-size:11px;-fx-cursor:hand;-fx-padding:4 10;"; }
    private String tealBtnHov()    { return "-fx-background-color:rgba(0,212,170,0.2);-fx-text-fill:" + TEAL + ";-fx-border-color:rgba(0,212,170,0.5);-fx-border-radius:7px;-fx-background-radius:7px;-fx-font-size:11px;-fx-cursor:hand;-fx-padding:4 10;"; }
    private String accentBtn()     { return "-fx-background-color:linear-gradient(to right," + TEAL + "," + BLUE + ");-fx-text-fill:#050D1A;-fx-font-size:13px;-fx-font-weight:bold;-fx-background-radius:9px;-fx-padding:9 18;-fx-cursor:hand;-fx-effect:dropshadow(gaussian," + TEAL + ",14,0.3,0,0);"; }
    private String accentBtnHov()  { return "-fx-background-color:linear-gradient(to right,#00F0C0,#1A80FF);-fx-text-fill:#050D1A;-fx-font-size:13px;-fx-font-weight:bold;-fx-background-radius:9px;-fx-padding:9 18;-fx-cursor:hand;-fx-effect:dropshadow(gaussian," + TEAL + ",20,0.5,0,0);"; }

    public BorderPane getView() { return view; }
}
