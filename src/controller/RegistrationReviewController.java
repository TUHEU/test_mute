package controller;

import dao.RegistrationRequestDAO;
import model.RegistrationRequest;
import util.AlertUtil;
import util.SessionManager;
import util.VoiceAnnouncer;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.List;

public class RegistrationReviewController {

    private final RegistrationRequestDAO reqDAO  = new RegistrationRequestDAO();
    private final SessionManager         session = SessionManager.getInstance();

    private TableView<RegistrationRequest> table;
    private BorderPane view;

    // ── Palette (identical to rest of the app) ────────────────────────────
    private static final String PAGE_BG   = "#0D1424";
    private static final String CARD_BG   = "#0A1628";
    private static final String ROW_ALT   = "#0C1830";
    private static final String ROW_SEL   = "#0E2340";
    private static final String HEADER_BG = "#060E1C";
    private static final String TEAL      = "#00D4AA";
    private static final String BLUE      = "#1A6EFA";
    private static final String TEXT_W    = "#EEF2FF";
    private static final String TEXT_MID  = "#8896B0";
    private static final String TEXT_DIM  = "#4A5878";
    private static final String BORDER    = "rgba(0,212,170,0.12)";

    public RegistrationReviewController() { buildUI(); }

    private void buildUI() {
        view = new BorderPane();
        view.setPadding(new Insets(24));
        view.setStyle("-fx-background-color:" + PAGE_BG + ";");

        // ── Toolbar ───────────────────────────────────────────────────────
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 16, 0));

        Text heading = new Text("Pending Applications");
        heading.setStyle("-fx-fill:" + TEXT_W + ";-fx-font-size:20px;-fx-font-weight:bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("⟳  Refresh");
        refreshBtn.setStyle(outlineBtn(false));
        refreshBtn.setOnMouseEntered(e -> refreshBtn.setStyle(outlineBtn(true)));
        refreshBtn.setOnMouseExited(e  -> refreshBtn.setStyle(outlineBtn(false)));
        refreshBtn.setOnAction(e -> refreshTable());

        toolbar.getChildren().addAll(heading, spacer, refreshBtn);

        // ── Table ─────────────────────────────────────────────────────────
        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        view.setTop(toolbar);
        view.setCenter(table);
    }

    private TableView<RegistrationRequest> buildTable() {
        TableView<RegistrationRequest> tv = new TableView<>();

        // Force the entire table control to be dark
        tv.setStyle(
            "-fx-background-color:" + CARD_BG + ";" +
            "-fx-border-color:rgba(0,212,170,0.15);" +
            "-fx-border-width:1;" +
            "-fx-table-header-border-color:transparent;" +
            "-fx-faint-focus-color:transparent;" +
            "-fx-focus-color:transparent;"
        );
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // ── Row factory: dark bg, alternating rows, no white flash ────────
        tv.setRowFactory(t -> {
            TableRow<RegistrationRequest> row = new TableRow<>() {
                @Override
                protected void updateItem(RegistrationRequest item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setStyle("-fx-background-color:" + CARD_BG + ";");
                    } else if (isSelected()) {
                        setStyle("-fx-background-color:" + ROW_SEL + ";");
                    } else if (getIndex() % 2 == 0) {
                        setStyle("-fx-background-color:" + CARD_BG + ";");
                    } else {
                        setStyle("-fx-background-color:" + ROW_ALT + ";");
                    }
                }
            };
            row.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                if (row.getItem() == null) return;
                row.setStyle(isNowSelected
                    ? "-fx-background-color:" + ROW_SEL + ";"
                    : (row.getIndex() % 2 == 0
                        ? "-fx-background-color:" + CARD_BG + ";"
                        : "-fx-background-color:" + ROW_ALT + ";"));
            });
            return row;
        });

        // ── Columns ───────────────────────────────────────────────────────

        // Full Name
        TableColumn<RegistrationRequest, String> nameCol = darkCol("Full Name", 140);
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        nameCol.setCellFactory(col -> darkCell(TEXT_W, true));

        // Role — coloured badge
        TableColumn<RegistrationRequest, String> roleCol = darkCol("Role", 90);
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        roleCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                setStyle(cellBase());
                if (empty || v == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(v);
                String color = "DOCTOR".equals(v) ? BLUE : TEAL;
                badge.setStyle(
                    "-fx-background-color:" + color + "22;" +
                    "-fx-border-color:" + color + "66;" +
                    "-fx-border-radius:6px;-fx-background-radius:6px;" +
                    "-fx-text-fill:" + color + ";-fx-font-weight:bold;" +
                    "-fx-font-size:11px;-fx-padding:3 10;"
                );
                setGraphic(badge);
                setText(null);
            }
        });

        // Username
        TableColumn<RegistrationRequest, String> userCol = darkCol("Username", 110);
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        userCol.setCellFactory(col -> darkCell(TEXT_MID, false));

        // Email
        TableColumn<RegistrationRequest, String> emailCol = darkCol("Email", 160);
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        emailCol.setCellFactory(col -> darkCell(TEXT_MID, false));

        // Details
        TableColumn<RegistrationRequest, String> extraCol = darkCol("Details", 200);
        extraCol.setCellValueFactory(c -> new SimpleStringProperty(
            formatExtra(c.getValue().getRole(), c.getValue().getExtraInfo())));
        extraCol.setCellFactory(col -> darkCell(TEXT_MID, false));

        // Applied date
        TableColumn<RegistrationRequest, String> dateCol = darkCol("Applied", 110);
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getCreatedAt() != null
                ? c.getValue().getCreatedAt().toLocalDate().toString() : "-"));
        dateCol.setCellFactory(col -> darkCell(TEXT_DIM, false));

        // Actions
        TableColumn<RegistrationRequest, Void> actCol = darkCol("Actions", 170);
        actCol.setMaxWidth(190);
        actCol.setCellFactory(col -> new TableCell<>() {
            final Button approveBtn = new Button("✔  Approve");
            final Button rejectBtn  = new Button("✘  Reject");
            {
                approveBtn.setStyle(greenBtn(false));
                rejectBtn.setStyle(redBtn(false));
                approveBtn.setOnMouseEntered(e -> approveBtn.setStyle(greenBtn(true)));
                approveBtn.setOnMouseExited(e  -> approveBtn.setStyle(greenBtn(false)));
                rejectBtn.setOnMouseEntered(e  -> rejectBtn.setStyle(redBtn(true)));
                rejectBtn.setOnMouseExited(e   -> rejectBtn.setStyle(redBtn(false)));

                approveBtn.setOnAction(e -> {
                    RegistrationRequest req = getTableView().getItems().get(getIndex());
                    boolean ok = reqDAO.approve(req, session.getCurrentUser().getId());
                    if (ok) {
                        String msg = "New " + req.getRole().toLowerCase() + " "
                            + req.getFullName() + " has been approved and added to the system.";
                        VoiceAnnouncer.speakAppointment(msg);
                        AlertUtil.showInfo("Approved",
                            req.getFullName() + " has been approved.\nTheir account is now active.");
                        refreshTable();
                    } else {
                        AlertUtil.showError("Error", "Could not approve the request. Check logs.");
                    }
                });
                rejectBtn.setOnAction(e -> {
                    RegistrationRequest req = getTableView().getItems().get(getIndex());
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "Reject application from " + req.getFullName() + "?",
                        ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText("Confirm Rejection");
                    confirm.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.YES) {
                            reqDAO.reject(req.getId(), session.getCurrentUser().getId());
                            refreshTable();
                        }
                    });
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setStyle(cellBase());
                if (empty) { setGraphic(null); return; }
                HBox box = new HBox(8, approveBtn, rejectBtn);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });

        tv.getColumns().addAll(nameCol, roleCol, userCol, emailCol, extraCol, dateCol, actCol);

        // Style the placeholder label
        Label placeholder = new Label("No pending applications.");
        placeholder.setStyle("-fx-text-fill:" + TEXT_DIM + ";-fx-font-size:14px;");
        tv.setPlaceholder(placeholder);

        refreshTable(tv);
        return tv;
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private void refreshTable() { if (table != null) refreshTable(table); }
    private void refreshTable(TableView<RegistrationRequest> tv) {
        boolean doctorOnly = session.getCurrentUser().isDoctor();
        tv.getItems().setAll(reqDAO.findPending(doctorOnly));
    }

    private String formatExtra(String role, String extra) {
        if (extra == null || extra.isEmpty()) return "-";
        if ("PATIENT".equals(role)) {
            return "Gender: " + RegistrationRequestDAO.extractField(extra, "gender") +
                   "  |  Blood: " + RegistrationRequestDAO.extractField(extra, "bloodType");
        } else {
            return "License: " + RegistrationRequestDAO.extractField(extra, "license") +
                   "  |  Exp: "  + RegistrationRequestDAO.extractField(extra, "experience") + "yr";
        }
    }

    /** Base cell style — dark bg, no selection highlight bleed */
    private String cellBase() {
        return "-fx-background-color:transparent;-fx-padding:0 8;";
    }

    /** Generic dark text cell */
    private <T> TableCell<RegistrationRequest, T> darkCell(String textColor, boolean bold) {
        return new TableCell<>() {
            @Override protected void updateItem(T v, boolean empty) {
                super.updateItem(v, empty);
                setStyle(cellBase() +
                    "-fx-text-fill:" + textColor + ";" +
                    (bold ? "-fx-font-weight:bold;" : ""));
                setText(empty || v == null ? null : v.toString());
            }
        };
    }

    /** Dark column header */
    private <T> TableColumn<RegistrationRequest, T> darkCol(String title, int minW) {
        TableColumn<RegistrationRequest, T> c = new TableColumn<>(title);
        c.setMinWidth(minW);
        c.setStyle(
            "-fx-background-color:" + HEADER_BG + ";" +
            "-fx-text-fill:" + TEXT_W + ";" +
            "-fx-font-size:12px;-fx-font-weight:bold;"
        );
        return c;
    }

    private String outlineBtn(boolean hov) {
        return hov
            ? "-fx-background-color:rgba(0,212,170,0.16);-fx-text-fill:" + TEAL + ";" +
              "-fx-border-color:rgba(0,212,170,0.45);-fx-border-radius:9px;" +
              "-fx-background-radius:9px;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:8 16;"
            : "-fx-background-color:rgba(0,212,170,0.08);-fx-text-fill:" + TEAL + ";" +
              "-fx-border-color:rgba(0,212,170,0.25);-fx-border-radius:9px;" +
              "-fx-background-radius:9px;-fx-font-size:12px;-fx-cursor:hand;-fx-padding:8 16;";
    }
    private String greenBtn(boolean hov) {
        return hov
            ? "-fx-background-color:rgba(34,197,94,0.25);-fx-text-fill:#22C55E;" +
              "-fx-border-color:rgba(34,197,94,0.5);-fx-border-radius:7px;" +
              "-fx-background-radius:7px;-fx-cursor:hand;-fx-font-size:11px;-fx-padding:5 12;"
            : "-fx-background-color:rgba(34,197,94,0.10);-fx-text-fill:#22C55E;" +
              "-fx-border-color:rgba(34,197,94,0.3);-fx-border-radius:7px;" +
              "-fx-background-radius:7px;-fx-cursor:hand;-fx-font-size:11px;-fx-padding:5 12;";
    }
    private String redBtn(boolean hov) {
        return hov
            ? "-fx-background-color:rgba(255,107,107,0.25);-fx-text-fill:#FF6B6B;" +
              "-fx-border-color:rgba(255,107,107,0.5);-fx-border-radius:7px;" +
              "-fx-background-radius:7px;-fx-cursor:hand;-fx-font-size:11px;-fx-padding:5 12;"
            : "-fx-background-color:rgba(255,107,107,0.10);-fx-text-fill:#FF6B6B;" +
              "-fx-border-color:rgba(255,107,107,0.3);-fx-border-radius:7px;" +
              "-fx-background-radius:7px;-fx-cursor:hand;-fx-font-size:11px;-fx-padding:5 12;";
    }

    public BorderPane getView() { return view; }
}
