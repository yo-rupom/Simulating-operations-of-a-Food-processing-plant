package com.example.dummytest1.ashfak.hr;

import com.example.dummytest1.ashfak.common.PlantUser;

/**
 * Concrete user class for User 6: HR Officer.
 */
public class HROfficer extends PlantUser {
    private static final long serialVersionUID = 1L;

    public HROfficer(String userId, String name, boolean active) {
        super(userId, name, "HR Officer", active);
    }

    @Override
    public String getDashboardFxml() {
        return "/com/example/dummytest1/ashfak/hr/HrDashboard.fxml";
    }
}
