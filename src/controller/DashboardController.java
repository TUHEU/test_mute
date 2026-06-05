package controller;

import dao.AppointmentDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.Appointment;
import model.User;
import util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardController {

    private final AppointmentDAO apptDAO = new AppointmentDAO();
    private final PatientDAO     patDAO  = new PatientDAO();
    private final DoctorDAO      docDAO  = new DoctorDAO();
    private ScrollPane view;

    // ── Palette (matches MainController dark theme) ────────────────────────
    private static final String PAGE_BG  = "#0D1424";
    private static final String CARD_BG  = "#0A1628";
    private static final String CARD_BOR = "rgba(255,255,255,0.06)";
    private static final String TEAL     = "#00D4AA";
    private static final String BLUE     = "#1A6EFA";
    private static final String TEXT_W   = "#EEF2FF";
    private static final String TEXT_DIM = "#6B7A99";

    public DashboardController() { buildUI(); }

    private void buildUI() {
        VBox content = new VBox(22);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color:" + PAGE_BG + ";");

        User user = SessionManager.getInstance().getCurrentUser();

        // ── Banner ─────────────────────────────────────────────────────────
        HBox banner = new HBox();
        banner.setStyle(
            "-fx-background-color:linear-gradient(to right,#060E1C," + CARD_BG + ",rgba(0,212,170,0.08));" +
            "-fx-background-radius:18px;-fx-padding:28 36;" +
            "-fx-border-color:rgba(0,212,170,0.15);-fx-border-radius:18px;-fx-border-width:1;");
        banner.setAlignment(Pos.CENTER_LEFT);

        VBox bannerLeft = new VBox(8);
        HBox.setHgrow(bannerLeft, Priority.ALWAYS);
        Text welcomeText = new Text("Welcome back, " + user.getUsername() + " 👋");
        welcomeText.setStyle("-fx-fill:" + TEXT_W + ";-fx-font-size:24px;-fx-font-weight:bold;");
        Text dateText = new Text(
            "Role: " + user.getRole() + "  •  " +
            LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        dateText.setStyle("-fx-fill:" + TEXT_DIM + ";-fx-font-size:13px;");
        bannerLeft.getChildren().addAll(welcomeText, dateText);

        StackPane bannerIcon = new StackPane();
        bannerIcon.setStyle(
            "-fx-background-color:linear-gradient(to bottom right," + TEAL + "," + BLUE + ");" +
            "-fx-background-radius:20px;-fx-min-width:68px;-fx-min-height:68px;" +
            "-fx-max-width:68px;-fx-max-height:68px;" +
            "-fx-effect:dropshadow(gaussian," + TEAL + ",24,0.35,0,0);");
        Text medIcon = new Text("⚕");
        medIcon.setStyle("-fx-font-size:30px;-fx-fill:white;");
        bannerIcon.getChildren().add(medIcon);
        banner.getChildren().addAll(bannerLeft, bannerIcon);

        // ── Stats row ──────────────────────────────────────────────────────
        HBox statsRow = new HBox(14);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        if (user.isAdmin()) {
            statsRow.getChildren().addAll(
                statCard("👤", String.valueOf(patDAO.count()),                   "Total Patients",   "#00D4AA","#00D4AA1A"),
                statCard("🩺", String.valueOf(docDAO.count()),                   "Total Doctors",    "#1A6EFA","#1A6EFA1A"),
                statCard("📅", String.valueOf(apptDAO.count()),                  "All Appointments", "#A855F7","#A855F71A"),
                statCard("✅", String.valueOf(apptDAO.countByStatus("COMPLETED")),"Completed",       "#22C55E","#22C55E1A"),
                statCard("❌", String.valueOf(apptDAO.countByStatus("CANCELLED")),"Cancelled",       "#EF4444","#EF44441A")
            );
        } else {
            statsRow.getChildren().addAll(
                statCard("📅", String.valueOf(apptDAO.countByStatus("SCHEDULED")),"Scheduled",  "#A855F7","#A855F71A"),
                statCard("✅", String.valueOf(apptDAO.countByStatus("COMPLETED")), "Completed", "#22C55E","#22C55E1A"),
                statCard("❌", String.valueOf(apptDAO.countByStatus("CANCELLED")), "Cancelled", "#EF4444","#EF44441A")
            );
        }

        // ── Upcoming appointments ──────────────────────────────────────────
        VBox tableCard = darkCard();
        HBox tableHeader = new HBox();
        tableHeader.setAlignment(Pos.CENTER_LEFT);
        tableHeader.setPadding(new Insets(0, 0, 14, 0));

        Label tableTitle = new Label("📅  Upcoming Appointments");
        tableTitle.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_W + ";");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        Label todayLabel = new Label("Today: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy")));
        todayLabel.setStyle(
            "-fx-font-size:11px;-fx-text-fill:" + TEAL + ";-fx-font-weight:bold;" +
            "-fx-background-color:rgba(0,212,170,0.1);-fx-background-radius:8px;" +
            "-fx-padding:5 12;-fx-border-color:rgba(0,212,170,0.25);-fx-border-radius:8px;");
        tableHeader.getChildren().addAll(tableTitle, sp, todayLabel);

        TableView<Appointment> table = buildAppointmentTable();
        List<Appointment> upcoming = apptDAO.findUpcoming();
        table.getItems().addAll(upcoming.subList(0, Math.min(upcoming.size(), 10)));
        table.setPrefHeight(290);
        tableCard.getChildren().addAll(tableHeader, table);

        // ── Quick Actions ──────────────────────────────────────────────────
        VBox actionsCard = darkCard();
        Label actTitle = new Label("⚡  Quick Actions");
        actTitle.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_W + ";-fx-padding:0 0 12 0;");

        HBox actions = new HBox(12);
        actions.setAlignment(Pos.CENTER_LEFT);
        if (user.isAdmin() || user.isPatient())
            actions.getChildren().add(quickBtn("📅  Book Appointment", TEAL,  BLUE));
        if (user.isAdmin() || user.isDoctor()) {
            actions.getChildren().add(quickBtn("👤  Add Patient",      BLUE,  "#5B21B6"));
            actions.getChildren().add(quickBtn("📋  Add Health Record","#A855F7","#1A6EFA"));
        }
        actionsCard.getChildren().addAll(actTitle, actions);

        content.getChildren().addAll(banner, statsRow, tableCard, actionsCard);

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setStyle("-fx-background-color:transparent;-fx-background:transparent;");
        VBox.setVgrow(view, Priority.ALWAYS);
    }

    private VBox darkCard() {
        VBox card = new VBox(0);
        card.setStyle(
            "-fx-background-color:" + CARD_BG + ";-fx-background-radius:16px;" +
            "-fx-padding:22 24;-fx-border-color:" + CARD_BOR + ";-fx-border-radius:16px;-fx-border-width:1;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.4),18,0,0,4);");
        return card;
    }

    private Button quickBtn(String text, String c1, String c2) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color:linear-gradient(to right,rgba(0,0,0,0)," +
            c1 + "11);-fx-text-fill:" + c1 + ";" +
            "-fx-border-color:" + c1 + "44;-fx-border-radius:10px;" +
            "-fx-background-radius:10px;-fx-font-size:13px;-fx-font-weight:bold;" +
            "-fx-padding:11 22;-fx-cursor:hand;");
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color:linear-gradient(to right," + c1 + "22," + c2 + "22);" +
            "-fx-text-fill:" + c1 + ";" +
            "-fx-border-color:" + c1 + "88;-fx-border-radius:10px;" +
            "-fx-background-radius:10px;-fx-font-size:13px;-fx-font-weight:bold;" +
            "-fx-padding:11 22;-fx-cursor:hand;"));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color:linear-gradient(to right,rgba(0,0,0,0)," +
            c1 + "11);-fx-text-fill:" + c1 + ";" +
            "-fx-border-color:" + c1 + "44;-fx-border-radius:10px;" +
            "-fx-background-radius:10px;-fx-font-size:13px;-fx-font-weight:bold;" +
            "-fx-padding:11 22;-fx-cursor:hand;"));
        return btn;
    }

    private VBox statCard(String emoji, String number, String label, String color, String bgColor) {
        VBox card = new VBox(6);
        card.setStyle(
            "-fx-background-color:" + bgColor + ";-fx-background-radius:16px;" +
            "-fx-padding:20 22;" +
            "-fx-border-color:" + color + "30;-fx-border-radius:16px;-fx-border-width:1;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.3),12,0,0,3);");
        card.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(card, Priority.ALWAYS);

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        Text ic = new Text(emoji); ic.setStyle("-fx-font-size:22px;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        // Coloured glow pill
        StackPane pill = new StackPane();
        pill.setStyle(
            "-fx-background-color:" + color + "22;-fx-background-radius:6px;" +
            "-fx-min-width:10px;-fx-min-height:10px;-fx-max-width:10px;-fx-max-height:10px;" +
            "-fx-effect:dropshadow(gaussian," + color + ",8,0.5,0,0);");
        topRow.getChildren().addAll(ic, sp, pill);

        Text num = new Text(number);
        num.setStyle("-fx-font-size:32px;-fx-font-weight:bold;-fx-fill:" + color + ";");
        Text lbl = new Text(label);
        lbl.setStyle("-fx-font-size:11px;-fx-fill:" + TEXT_DIM + ";");
        card.getChildren().addAll(topRow, num, lbl);
        return card;
    }

    @SuppressWarnings("unchecked")
    private TableView<Appointment> buildAppointmentTable() {
        TableView<Appointment> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No upcoming appointments"));
        table.setStyle(
            "-fx-background-color:transparent;-fx-background:transparent;" +
            "-fx-table-cell-border-color:rgba(255,255,255,0.04);");

        TableColumn<Appointment,String> patCol = new TableColumn<>("Patient");
        patCol.setCellValueFactory(new PropertyValueFactory<>("patientName"));

        TableColumn<Appointment,String> docCol = new TableColumn<>("Doctor");
        docCol.setCellValueFactory(new PropertyValueFactory<>("doctorName"));

        TableColumn<Appointment,String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getAppointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))));
        dateCol.setMaxWidth(130);

        TableColumn<Appointment,String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getAppointmentTime().format(DateTimeFormatter.ofPattern("HH:mm"))));
        timeCol.setMaxWidth(80);

        TableColumn<Appointment,String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setMaxWidth(130);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty); if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle(switch (s) {
                    case "SCHEDULED" -> "-fx-text-fill:" + TEAL + ";-fx-font-weight:bold;";
                    case "COMPLETED" -> "-fx-text-fill:#22C55E;-fx-font-weight:bold;";
                    case "CANCELLED" -> "-fx-text-fill:#EF4444;-fx-font-weight:bold;";
                    default          -> "-fx-text-fill:#F59E0B;-fx-font-weight:bold;";
                });
            }
        });

        TableColumn<Appointment,String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));

        table.getColumns().addAll(patCol, docCol, dateCol, timeCol, statusCol, reasonCol);
        return table;
    }

    public ScrollPane getView() { return view; }
}
