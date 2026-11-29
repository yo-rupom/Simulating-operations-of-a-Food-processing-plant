package com.example.dummytest1.ashfak.supplychain;

import com.example.dummytest1.ashfak.common.PlantUser;

/**
 * Concrete user class for User 5: Supply Chain & Inventory Officer.
 */
public class SupplyChainInventoryOfficer extends PlantUser {
    private static final long serialVersionUID = 1L;

    public SupplyChainInventoryOfficer(String userId, String name, boolean active) {
        super(userId, name, "Supply Chain & Inventory Officer", active);
    }

    @Override
    public String getDashboardFxml() {
        return "/com/example/dummytest1/ashfak/supplychain/SupplyChainDashboard.fxml";
    }
}
