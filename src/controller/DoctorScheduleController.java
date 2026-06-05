package controller;

import dao.DoctorDAO;
import dao.DoctorScheduleDAO;
import model.Doctor;
import model.DoctorSchedule;
import util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class DoctorScheduleController {

    private final DoctorScheduleDAO scheduleDAO = new DoctorScheduleDAO();
    private final DoctorDAO         doctorDAO   = new DoctorDAO();

    private TableView<DoctorSchedule> table;
    private ComboBox<Doctor>          doctorBox;
    private BorderPane                view;

    public DoctorScheduleController() {
        buildUI();
    }

    private void buildUI() {
        view = new BorderPane();
        view.setPadding(new Insets(24));
        view.setStyle("-fx-background-color: #F0F4FF;");

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 16, 0));

        Label docLabel = new Label("Select Doctor:");
        docLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #4A5568;");

        doctorBox = new ComboBox<>();
        doctorBox.getItems().addAll(doctorDAO.findAll());
        doctorBox.setPromptText("Select a doctor...");
        doctorBox.setPrefWidth(260);
        doctorBox.setOnAction(e -> refreshTable());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("+ Add Slot");
        addBtn.setStyle("-fx-background-color: #00A896; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-background-radius: 8px; -fx-padding: 9 18; -fx-cursor: hand;");
        addBtn.setOnAction(e -> {
            if (doctorBox.getValue() == null) {
                AlertUtil.showWarning("No Doctor Selected", "Please select a doctor first.");
                return;
            }
            showForm(null);
        });

        toolbar.getChildren().addAll(docLabel, doctorBox, spacer, addBtn);

        table = buildTable();

        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12px; " +
                      "-fx-padding: 18; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label header = new Label("Doctor Weekly Schedules");
        header.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1A3C5E;");

        card.getChildren().addAll(header, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        view.setTop(toolbar);
        view.setCenter(card);
    }

    @SuppressWarnings("unchecked")
    private TableView<DoctorSchedule> buildTable() {
        TableView<DoctorSchedule> t = new TableView<>();
        t.setPlaceholder(new Label("Select a doctor above to view their schedule."));

        TableColumn<DoctorSchedule, String> docCol = new TableColumn<>("Doctor");
        docCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDoctorName()));

        TableColumn<DoctorSchedule, String> dayCol = new TableColumn<>("Day");
        dayCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDayOfWeek()));

        TableColumn<DoctorSchedule, String> startCol = new TableColumn<>("Start Time");
        startCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStartTime()));
        startCol.setMaxWidth(100);

        TableColumn<DoctorSchedule, String> endCol = new TableColumn<>("End Time");
        endCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEndTime()));
        endCol.setMaxWidth(100);

        TableColumn<DoctorSchedule, String> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().isAvailable() ? "Yes" : "No"));
        availCol.setMaxWidth(100);

        TableColumn<DoctorSchedule, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(160);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn   = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox   box       = new HBox(8, editBtn, deleteBtn);
            {
                editBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #CBD5E0; " +
                        "-fx-border-radius: 6px; -fx-background-radius: 6px; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 4 10;");
                deleteBtn.setStyle("-fx-background-color: #E63946; -fx-text-fill: white; " +
                        "-fx-border-radius: 6px; -fx-background-radius: 6px; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 4 10;");
                box.setAlignment(Pos.CENTER);

                editBtn.setOnAction(e -> showForm(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> {
                    DoctorSchedule s = getTableView().getItems().get(getIndex());
                    if (AlertUtil.showConfirm("Delete", "Delete this schedule slot?")) {
                        scheduleDAO.delete(s.getId());
                        refreshTable();
                    }
                });
            }
            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        t.getColumns().addAll(docCol, dayCol, startCol, endCol, availCol, actionsCol);
        return t;
    }

    private void refreshTable() {
        table.getItems().clear();
        Doctor selected = doctorBox.getValue();
        List<DoctorSchedule> rows = (selected != null)
                ? scheduleDAO.findByDoctor(selected.getId())
                : scheduleDAO.findAll();
        table.getItems().addAll(rows);
    }

    private void showForm(DoctorSchedule existing) {
        Dialog<DoctorSchedule> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Schedule Slot" : "Edit Schedule Slot");
        dialog.getDialogPane().setPrefWidth(400);

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        ComboBox<String> dayBox = new ComboBox<>();
        dayBox.getItems().addAll("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY");
        dayBox.setPromptText("Select day"); dayBox.setPrefWidth(220);

        ComboBox<String> startBox = new ComboBox<>();
        ComboBox<String> endBox   = new ComboBox<>();
        for (int h = 7; h <= 20; h++) {
            startBox.getItems().add(String.format("%02d:00", h));
            startBox.getItems().add(String.format("%02d:30", h));
            endBox.getItems().add(String.format("%02d:00", h));
            endBox.getItems().add(String.format("%02d:30", h));
        }
        startBox.setPromptText("Start"); startBox.setPrefWidth(110);
        endBox.setPromptText("End");     endBox.setPrefWidth(110);

        CheckBox availBox = new CheckBox("Available");
        availBox.setSelected(true);

        if (existing != null) {
            dayBox.setValue(existing.getDayOfWeek());
            startBox.setValue(existing.getStartTime());
            endBox.setValue(existing.getEndTime());
            availBox.setSelected(existing.isAvailable());
        }

        grid.add(makeLabel("Day*"),   0, 0); grid.add(dayBox,   1, 0);
        grid.add(makeLabel("Start*"), 0, 1); grid.add(startBox, 1, 1);
        grid.add(makeLabel("End*"),   0, 2); grid.add(endBox,   1, 2);
        grid.add(makeLabel("Status"), 0, 3); grid.add(availBox, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;
            if (dayBox.getValue() == null || startBox.getValue() == null || endBox.getValue() == null) {
                AlertUtil.showError("Validation", "Day, start and end time are required.");
                return null;
            }
            if (startBox.getValue().compareTo(endBox.getValue()) >= 0) {
                AlertUtil.showError("Validation", "End time must be after start time.");
                return null;
            }
            DoctorSchedule s = (existing != null) ? existing : new DoctorSchedule();
            s.setDoctorId(doctorBox.getValue().getId());
            s.setDayOfWeek(dayBox.getValue());
            s.setStartTime(startBox.getValue());
            s.setEndTime(endBox.getValue());
            s.setAvailable(availBox.isSelected());

            if (existing == null) {
                scheduleDAO.insert(s);
                AlertUtil.showInfo("Success", "Schedule slot added.");
            } else {
                scheduleDAO.update(s);
                AlertUtil.showInfo("Success", "Schedule slot updated.");
            }
            return s;
        });

        dialog.showAndWait();
        refreshTable();
    }

    private Label makeLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #4A5568;");
        l.setMinWidth(70);
        return l;
    }

    public BorderPane getView() { return view; }
}
