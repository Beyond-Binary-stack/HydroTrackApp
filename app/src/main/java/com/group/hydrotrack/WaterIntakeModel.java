package com.group.hydrotrack;

// This class represents one row from the database — a single drink the user logged.
// It stores the record ID, the amount in mL, and the date/time it was logged.
public class WaterIntakeModel {

    private int id;            // unique row ID assigned by the database
    private int amountMl;       // how many millilitres were logged
    private String timestamp;   // when it was logged, e.g. "2025-06-15 14:30:00"

    // Constructor: used by DatabaseHelper to build model objects from database rows
    public WaterIntakeModel(int id, int amountMl, String timestamp) {
        this.id = id;
        this.amountMl = amountMl;
        this.timestamp = timestamp;
    }

    // Returns the database row ID
    public int getId() {
        return id;
    }

    // Returns the amount of water logged in mL
    public int getAmountMl() {
        return amountMl;
    }

    // Returns the date and time string when this drink was logged
    public String getTimestamp() {
        return timestamp;
    }
}
