package edu.augustana.csc305.project;

import edu.augustana.csc305.project.serialization.JsonTournamentSaver;
import edu.augustana.csc305.project.serialization.TournamentSaver;
import javafx.beans.binding.Bindings;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TournamentView extends VBox {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final TournamentSaver saver = new JsonTournamentSaver();
    private File lastDirectory;

    public TournamentView(ObservableList<Tournament> store) {
        setSpacing(8);
        setPadding(new Insets(6));

        //title for view, if no tournaments yet - display "No tournaments yet"
        Label title = new Label("All Tournaments");
        TableView<Tournament> table = new TableView<>(store);
        table.setPlaceholder(new Label("No tournaments yet"));

        TableColumn<Tournament, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(c -> Bindings.createStringBinding(() -> {
            String name = c.getValue().getName();
            return (name == null || name.isBlank()) ? "-" : name;
        }));
        colName.setPrefWidth(260);

        TableColumn<Tournament, String> colStart = new TableColumn<>("Start");
        colStart.setCellValueFactory(c -> Bindings.createStringBinding(() -> {
            if (c.getValue().getStart() == null) return "-";
            return DT_FMT.format(c.getValue().getStart());
        }));
        colStart.setPrefWidth(180);

        TableColumn<Tournament, String> colCourts = new TableColumn<>("#Courts");
        colCourts.setCellValueFactory(c -> Bindings.createStringBinding(() ->
                String.valueOf(c.getValue().getCourts().size())));
        colCourts.setPrefWidth(90);

        table.getColumns().setAll(colName, colStart, colCourts);

        //button controls for the view - view, assign courts, delete
        Button btnView   = new Button("View");
        Button btnAssign = new Button("Assign Courts");
        Button btnDelete = new Button("Delete");
        Button btnLoad   = new Button("Load");
        Button btnSave   = new Button("Save");

        btnView.setOnAction(e -> {
            Tournament t = table.getSelectionModel().getSelectedItem();
            if (t == null) { showInfo("Select a tournament to view."); return; }
            showDetailsDialog(t);
        });

        btnAssign.setOnAction(e -> {
            Tournament t = table.getSelectionModel().getSelectedItem();
            if (t == null) { showInfo("Select a tournament to assign."); return; }
            AssignCourts.assign(t);
            AssignCourtsView.show(t);
        });

        btnDelete.setOnAction(e -> {
            Tournament t = table.getSelectionModel().getSelectedItem();
            if (t == null) { showInfo("Select a tournament to delete."); return; }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete \"" + t.getName() + "\"? This cannot be undone.",
                    ButtonType.CANCEL, ButtonType.OK);
            confirm.setTitle("Confirm Delete");
            confirm.showAndWait().ifPresent(button -> {
                if (button == ButtonType.OK) {
                    table.getSelectionModel().clearSelection();
                    store.remove(t);
                }
            });
        });

        btnLoad.setOnAction(e -> {
            File file = showOpenDialog("Load Tournaments");
            if (file == null) return;

            try {
                List<Tournament> tournaments = saver.loadTournaments(file.toPath());
                store.setAll(tournaments);
                showInfo(String.format("Loaded %d tournament(s).", tournaments.size()));
            } catch (IOException ex) {
                showError("Unable to load tournaments: " + ex.getMessage());
            }
        });

        btnSave.setOnAction(e -> {
            File file = showSaveDialog("Save Tournaments");
            if (file == null) return;

            try {
                saver.saveTournaments(new ArrayList<>(store), file.toPath());
                showInfo("Tournaments saved to " + file.getName());
            } catch (IOException ex) {
                showError("Unable to save tournaments: " + ex.getMessage());
            }
        });

        getChildren().addAll(title, table, new HBox(8, btnView, btnAssign, btnDelete, btnLoad, btnSave));
    }

    //creates popup for test using formatTournament()
    private void showDetailsDialog(Tournament t) {
        TextArea area = new TextArea(formatTournament(t));
        area.setEditable(false);
        area.setWrapText(false);
        area.setPrefRowCount(20);
        area.setPrefColumnCount(60);

        Alert dlg = new Alert(Alert.AlertType.NONE);
        dlg.setTitle("Tournament Details");
        dlg.getDialogPane().setContent(area);
        dlg.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dlg.showAndWait();
    }

    private String formatTournament(Tournament t) {
        StringBuilder sb = new StringBuilder();
        sb.append("Tournament: ").append(
                (t.getName() == null || t.getName().isBlank()) ? "-" : t.getName()
        ).append("\n");

        sb.append("Starts: ").append(
                t.getStart() == null ? "-" : DT_FMT.format(t.getStart())
        @@ -112,26 +150,63 @@ public class TournamentView extends VBox {
            sb.append("Courts: ").append(courts);
        }

        sb.append("\n\nTeams (").append(t.getTeams().size()).append("):\n");
        t.getTeams().forEach(team -> sb.append(" - ").append(team.getName()).append("\n"));

        if (!t.getMatches().isEmpty()) {
            sb.append("\nMatches:\n");
            t.getMatches().forEach(m -> sb.append(String.format(
                    "  %s vs %s | Court %s | %s% | Winner %s",
                    m.getHome().getName(),
                    m.getAway().getName(),
                    m.getAssignedCourtNumber() == null ? "-" : m.getAssignedCourtNumber(),
                    m.getScheduledStart() == null ? "-" : DT_FMT.format(m.getScheduledStart()),
                    m.getWinner()
            )));
        }

        return sb.toString();
    }

    //helper for popups when view, assign, or delete are invalid
    private static void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }

    private static void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }

    private FileChooser newFileChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Tournament Files", "*.json"));
        if (lastDirectory != null && lastDirectory.isDirectory()) {
            chooser.setInitialDirectory(lastDirectory);
        }
        return chooser;
    }

    private File showOpenDialog(String title) {
        FileChooser chooser = newFileChooser(title);
        Window owner = getScene() == null ? null : getScene().getWindow();
        File file = chooser.showOpenDialog(owner);
        if (file != null) {
            lastDirectory = file.getParentFile();
        }
        return file;
    }

    private File showSaveDialog(String title) {
        FileChooser chooser = newFileChooser(title);
        Window owner = getScene() == null ? null : getScene().getWindow();
        File file = chooser.showSaveDialog(owner);
        if (file != null) {
            lastDirectory = file.getParentFile();
            if (!file.getName().contains(".")) {
                file = new File(file.getParentFile(), file.getName() + ".json");
            }
        }
        return file;
    }
}