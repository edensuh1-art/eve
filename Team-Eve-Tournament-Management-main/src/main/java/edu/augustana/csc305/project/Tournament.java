package edu.augustana.csc305.project;
import java.time.LocalDateTime;
import java.util.*;

public class Tournament {
    private String name;
    private LocalDateTime start;
    private final List<Court> courts;
    private final List<Team> teams;
    private final List<Match> matches;
	//private String category;
	private List<Pool> pools;
	//private final Organizer creator = null; //initialize from logged in user

    public Tournament(String name, LocalDateTime start) {
        this.name = name;
        this.start = start;
        this.courts = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.matches = new ArrayList<>();
        this.pools = new ArrayList<>();
    }
    public Tournament() {
        this("", null);
    }

	/*public Tournament(String name, String category, String date, int numCourts, [Team] teams, [Court] courts, Organizer currentUser){
		this.name = name;
		this.category = category;
		this.date = date;
		this.numCourts = numCourts;
		this.teams = teams;
		runningMatches = new ArrayList<>(); //leave like this, there are no running matches when first created
		this.courts = courts;
		pools = generatePools(teams, numCourts);
	}*/

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = start; }
    public List<Court> getCourts() { return courts; }
    public List<Team> getTeams() { return teams; }
    //public void addTeams()
    public List<Match> getMatches() { return matches; }
    public List<Pool> getPools() { return pools;}
    public void setPools(List<Pool> poolsList) { this.pools = poolsList; }
    public void addPools(List<Pool> poolsList) { this.pools.addAll(poolsList); }
    public void addPool(Pool pool) { this.pools.add(pool); }

	/*public void editTournament(){}
	public List<Pool> generatePools(List<Team> teams, int numCourts){return null;}
	public void generateBracket(){}
	public void displayBracket(){}*/

    @Override
    public String toString() { return name + " (" + (start != null ? start : "no start time") + ")"; }
}

