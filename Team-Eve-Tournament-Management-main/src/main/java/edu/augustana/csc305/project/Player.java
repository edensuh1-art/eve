package edu.augustana.csc305.project;
//don't do anything with player info during this sprint to make things simpler
public class Player{
	private String name;
	private int age; //limit inputs to numbers
	private int height; //limit inputs to numbers
	private int weight; //limit inputs to numbers
	private String position;
	private String skills;

	//leave implementations alone, the organizer will be able to edit them after creating
	public Player(String name){
		this.name = name;
		age = 0;
		height = 0; //made of two inputs, feet and inches
		weight = 0;
		position = "None entered";
		skills = "None entered";
	}
}
