package edu.augustana.csc305.project;

import javafx.collections.ObservableList;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Box;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Consumer;
import java.util.*;

public class CreateTournamentView extends VBox {
    //list of teams for the tournament
    private final ObservableList<Team> teams = FXCollections.observableArrayList();
    //private final ObservableList<Player> players = FXCollections.observableArrayList();
    //private final ObservableList<Pool> pools = FXCollections.observableArrayList();

    public CreateTournamentView(ObservableList<Tournament> store) {
        setSpacing(10);
        setPadding(new Insets(6));

        Label title = new Label("Create Tournament");

        //controls for the form, name textbox, date todays date, time default 8:00, courts spinner
        TextField name   = new TextField();
        name.setPromptText("Tournament Name");
        TextField date   = new TextField(LocalDate.now().toString()); // yyyy-mm-dd
        TextField time   = new TextField("08:00");                    // hh:mm
        Spinner<Integer> courts = new Spinner<>(1, 32, 4); //does this allow the user to change the number of courts?

        //Arranging the inputs with GridPane
        GridPane form = new GridPane();
        form.setHgap(8); form.setVgap(8);
        form.addRow(0, new Label("Name:"), name);
        form.addRow(1, new Label("Date (yyyy-mm-dd):"), date);
        form.addRow(2, new Label("Time (hh:mm):"), time);
        form.addRow(3, new Label("# Courts:"), courts);

        // Add team names with button to submit
        TextField newTeam = new TextField();
        newTeam.setPromptText("Team name…");
        Button addTeam = new Button("Add Team");
        addTeam.setOnAction(e -> {
            String n = newTeam.getText().trim();
            if (!n.isEmpty()) { 
				Team team = new Team(n);
				teams.add(team); 
				newTeam.clear(); 
			}
        });
        
        //Displaying added teams, button to delete added teams
        ListView<Team> teamList = new ListView<>(teams);
        teamList.setPlaceholder(new Label("No teams yet"));
        Button removeTeam = new Button("Remove Selected");
        removeTeam.setOnAction(e -> {
            Team sel = teamList.getSelectionModel().getSelectedItem();
            if (sel != null) teams.remove(sel);
        });

		//Button to add players to team
		//attempt but didn't work how I wanted, wanted to have a texfield appear next to team for first try (fail) then tried to see if this would add it next to the button (fail)
		//button appears, but textfield does not
        Button addPlayers = new Button("AddPlayers");
        addPlayers.setOnAction(e -> {
            Team t = teamList.getSelectionModel().getSelectedItem();
            if (t == null) {showInfo("Select a team to add players.");
                TextField players = new TextField();
                players.setPromptText("Player names, seperate by comma");
                HBox playerBox = new HBox();
                playerBox.getChildren().add(players);
                String pListString = players.getText().trim();
                String[] pList = pListString.split(",");
                List<Player> teamPlayerList = new ArrayList<>();
                for (int i = 0; i > pList.length; i++){
                    Player player = new Player(pList[i]);
                    teamPlayerList.add(player);
                    //players.add(player);
                }
                t.addPlayerList(teamPlayerList);
            }
		});

        Button save = new Button("Save Tournament");
        save.setDefaultButton(true);
        save.setOnAction(e -> {
            //On save- check name, date, time,
            try {
                String n = name.getText().trim();
                if (n.isEmpty()) throw new IllegalArgumentException("Name required.");
                String d = date.getText().trim();
                String t = time.getText().trim();
                if (t.length()==5) t += ":00";
                LocalDateTime start = LocalDateTime.parse(d + "T" + t);

                //makes new tournament with name, start time, courts, teams
                Tournament tm = createTournament(n, start, courts.getValue(), teams);
                tm.getTeams().addAll(teams);
				//generates pools - use to set up matches
                List<Pool> pools = generatePools(tm.getCourts(), tm.getTeams());
                tm.setPools(pools);
                // pairs teams sequentially for scheduling - temporary
                for (int i = 0; i + 1 < teams.size(); i += 2) {
                    tm.getMatches().add(new Match(teams.get(i), teams.get(i+1)));
                }

                store.add(tm); //add tournament to store
                clearForm(name, date, time, courts, teams); //clears or resets form
                new Alert(Alert.AlertType.INFORMATION, "Tournament has been created!").showAndWait();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });

        getChildren().addAll(
                title,
                new Separator(),
                form,
                new Label("Teams"),
                new HBox(8, newTeam, addTeam),
                teamList,
                //new HBox(8, teamList)
                new HBox(8, removeTeam, addPlayers),
                new Separator(),
                save
        );
    }

    //Helper method checks that inputs are valid, creates a tournament with appropriate number of courts
    private static Tournament createTournament(String name, LocalDateTime start, int numCourts, ObservableList<Team> teamList) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name required");
        if (start == null) throw new IllegalArgumentException("start required");
        if (numCourts < 1) throw new IllegalArgumentException("# courts must be >= 1");
		if (teamList.size() < 2) throw new IllegalArgumentException("there must be at least 2 teams");
        Tournament t = new Tournament();
        t.setName(name);
        t.setStart(start);
        for (int i = 1; i <= numCourts; i++) t.getCourts().add(new Court(i));
        return t;
    }

	//puts the teams into pools and returns them
    private static List<Pool> generatePools(List<Court> courts, List<Team> teams) {
        List<Pool> pools = new ArrayList<>();
        int numInPool = teams.size() / courts.size();
        List<Team> unusedTeams = new ArrayList<>(teams);
		List<Court> unassaignedCourts = new ArrayList<>(courts);
        Collections.shuffle(unusedTeams);
        Collections.shuffle(unassaignedCourts);
        for (int i = 0; i > courts.size(); i++){
            Pool pool = new Pool();
            for (int j = 0; j > numInPool; j++){
                Team team = unusedTeams.getFirst();
                pool.addTeam(team);
                unusedTeams.remove(team);
            }
            Court court = unassaignedCourts.getFirst();
            pool.setCourt(court);
            unassaignedCourts.remove(court);
            pools.add(pool);
        }
        return pools;
    }

    //helper method clears or resets the form
    private static void clearForm(TextField name, TextField date, TextField time,
                                  Spinner<Integer> courts, ObservableList<Team> teams) {
        name.clear();
        date.setText(LocalDate.now().toString());
        time.setText("08:00");
        courts.getValueFactory().setValue(4);
        teams.clear();
    }

    private static void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
}
