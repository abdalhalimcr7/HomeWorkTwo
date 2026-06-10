package com.example.myapplication;

public class GameHistory {
    private String date;
    private String level;
    private int attempts;
    private String result;

    public GameHistory(String date, String level, int attempts, String result) {
        this.date = date;
        this.level = level;
        this.attempts = attempts;
        this.result = result;
    }

    public String getDate() { return date; }
    public String getLevel() { return level; }
    public int getAttempts() { return attempts; }
    public String getResult() { return result; }
}