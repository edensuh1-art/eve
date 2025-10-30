package edu.augustana.csc305.project;
import java.util.*;
public class Pool{
	private List<Team> pool; //4 teams
	private Court court;

	public Pool(){
		pool = new ArrayList<>();
		court = null;
	}

	public void addTeam(Team team){
		pool.add(team);
	}

	public void setCourt(Court court){
		this.court = court;
	}
}
