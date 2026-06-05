package controller;

import dao.PatientDAO;
import model.Patient;
import service.ReportService;
import util.AlertUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Screen for generating and saving text reports.
 *
 * Three buttons — one per report type. Each opens a folder picker,
 * calls the matching ReportService method, then shows success/error.
 */
public class ReportController {

    private final ReportService reportService = new ReportService();
    private final PatientDAO    patientDAO    = new PatientDAO();
    private ScrollPane view;

    public ReportController() { buildUI(); }

    private void buildUI() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #F0F4FF;");

        Label pageTitle = new Label("📊  Reports");
        pageTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1A3C5E;");

        Label sub = new Label("Generate and save system reports as .txt files.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #718096;");

        content.getChildren().addAll(pageTitle, sub, new Separator());

        // ── Report Cards Row ──
        HBox cardsRow = new HBox(16);
        cardsRow.setAlignment(Pos.TOP_LEFT);

        cardsRow.getChildren().addAll(
            reportCard(
                "👤",
                "Patient Health Report",
                "Full personal details and complete health record history for one patient.",
                "#00A896",
                () -> generatePatientReport()
            ),
            reportCard(
                "📅",
                "Appointments Report",
                "Complete list of all appointments with date, time, doctor, patient, and status.",
                "#3182CE",
                () -> generateReport("appointments", "Appointments")
            ),
            reportCard(
                "👨‍⚕️",
                "Doctor Roster Report",
                "Full list of all registered doctors with specialization, license, and contact info.",
                "#D69E2E",
                () -> generateReport("doctors", "Doctors")
            )
        );

        content.getChildren().add(cardsRow);

        // ── Info panel ──
        VBox infoBox = new VBox(8);
        infoBox.setStyle("-fx-background-color: #EBF8FF; -fx-border-color: #BEE3F8; " +
                         "-fx-border-radius: 10px; -fx-background-radius: 10px; -fx-padding: 16;");
        Label infoTitle = new Label("ℹ  How reports work");
        infoTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #2B6CB0;");
        Label infoText = new Label(
            "• Click a report button to choose a save folder.\n" +
            "• The report is saved as a .txt file in that folder.\n" +
            "• Files are named automatically with the date and time.\n" +
            "• Open with any text editor (Notepad, VS Code, etc.)."
        );
        infoText.setStyle("-fx-font-size: 13px; -fx-text-fill: #2C5282;");
        infoText.setWrapText(true);
        infoBox.getChildren().addAll(infoTitle, infoText);
        content.getChildren().add(infoBox);

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(view, Priority.ALWAYS);
    }

    // ── Reusable report card widget ───────────────────────────────────────────
    private VBox reportCard(String icon, String title, String description,
                            String color, Runnable onGenerate) {
        VBox card = new VBox(12);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12px; " +
                      "-fx-border-radius: 12px; -fx-padding: 20; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);");
        card.setPrefWidth(230);
        HBox.setHgrow(card, Priority.ALWAYS);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 32px;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1A3C5E;");
        titleLabel.setWrapText(true);

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #718096;");
        descLabel.setWrapText(true);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button genBtn = new Button("Generate Report →");
        genBtn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 8px; " +
                        "-fx-padding: 8 16; -fx-cursor: hand;");
        genBtn.setMaxWidth(Double.MAX_VALUE);
        genBtn.setOnAction(e -> onGenerate.run());

        card.getChildren().addAll(iconLabel, titleLabel, descLabel, spacer, genBtn);
        return card;
    }

    // ── Patient report (needs patient selection first) ────────────────────────
    private void generatePatientReport() {
        // Let user pick a patient
        List<Patient> patients = patientDAO.findAll();
        if (patients.isEmpty()) {
            AlertUtil.showWarning("No Patients", "No patients are registered in the system.");
            return;
        }

        ChoiceDialog<Patient> picker = new ChoiceDialog<>(patients.get(0), patients);
        picker.setTitle("Select Patient");
        picker.setHeaderText("Which patient's report do you want?");
        picker.setContentText("Patient:");

        picker.showAndWait().ifPresent(patient -> {
            File folder = pickFolder();
            if (folder == null) return;

            String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String filename  = folder.getAbsolutePath() + File.separator +
                               "patient_" + patient.getId() + "_" + timestamp + ".txt";

            boolean ok = reportService.generatePatientReport(patient.getId(), filename);
            if (ok) AlertUtil.showInfo("Report Saved", "Report saved to:\n" + filename);
            else    AlertUtil.showError("Error", "Could not write report file.");
        });
    }

    // ── Appointments or Doctor report ─────────────────────────────────────────
    private void generateReport(String type, String label) {
        File folder = pickFolder();
        if (folder == null) return;

        String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String filename  = folder.getAbsolutePath() + File.separator +
                           type + "_report_" + timestamp + ".txt";

        boolean ok = switch (type) {
            case "appointments" -> reportService.generateAppointmentsReport(filename);
            case "doctors"      -> reportService.generateDoctorReport(filename);
            default             -> false;
        };

        if (ok) AlertUtil.showInfo(label + " Report Saved", "Report saved to:\n" + filename);
        else    AlertUtil.showError("Error", "Could not write report file.");
    }

    // ── Folder picker dialog ──────────────────────────────────────────────────
    private File pickFolder() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Choose where to save the report");
        chooser.setInitialDirectory(new File(System.getProperty("user.home")));

        // Get the current JavaFX stage from the view
        Stage stage = (Stage) view.getScene().getWindow();
        return chooser.showDialog(stage);
    }

    public ScrollPane getView() { return view; }
}
