package com.group47.foodplant.model;

import java.io.Serializable;

/**
 * PerformanceRow model for Goal 4 Production Performance TableView.
 */
public class PerformanceRow implements Serializable {
    private static final long serialVersionUID = 1L;

    private String period;
    private int target;
    private int actual;
    private int difference;
    private double achievementPercent;

    public PerformanceRow() {
    }

    public PerformanceRow(String period, int target, int actual, int difference, double achievementPercent) {
        this.period = period;
        this.target = target;
        this.actual = actual;
        this.difference = difference;
        this.achievementPercent = achievementPercent;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public int getTarget() {
        return target;
    }

    public void setTarget(int target) {
        this.target = target;
    }

    public int getActual() {
        return actual;
    }

    public void setActual(int actual) {
        this.actual = actual;
    }

    public int getDifference() {
        return difference;
    }

    public void setDifference(int difference) {
        this.difference = difference;
    }

    public double getAchievementPercent() {
        return achievementPercent;
    }

    public void setAchievementPercent(double achievementPercent) {
        this.achievementPercent = achievementPercent;
    }

    @Override
    public String toString() {
        return period + ": " + actual + "/" + target + " (" + achievementPercent + "%)";
    }
}
