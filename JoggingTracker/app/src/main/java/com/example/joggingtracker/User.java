package com.example.joggingtracker;

import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

public class User implements Savable {
    private String username;
    private String password;
    private String email;
    private int id;
    private List<Run> runHistory;
    private Set<Landmark> collectedlandmarks;
    public User(int id, String username, String password, String email) {
        setId(id);
        setUsername(username);
        setPassword(password);
        setEmail(email);
        this.runHistory = new ArrayList<>();
        this.collectedlandmarks = new HashSet<>();
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        if (username.length()<20){
            this.username = username;}
        else
            {
                throw new IllegalArgumentException("Username length should be less than 20 characters");
            }
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        if(password.length()>=8)
        {
            this.password = password;
        }
        else
            {
               throw new IllegalArgumentException("Password length should be greater than 8 characters");
            }
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public List<Run> getRunHistory() {
        return runHistory;
    }
    public void addRun(Run run) {
        runHistory.add(run);
    }
    public Set<Landmark>  getCollectedLandmarks() {
        return collectedlandmarks;
    }
    public void addCollectedLandmark(Landmark landmark) {
        collectedlandmarks.add(landmark);
    }
    public String toCSV() {
        //TODO: dont forget about landmarks and runhistory once the localdatabase is implemented
        return id + "," +username + "," + password + "," + email;
    }
}
