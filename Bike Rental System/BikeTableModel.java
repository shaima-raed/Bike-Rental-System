package project.bikerental;

import java.util.ArrayList;
import java.util.List;

public class BikeTableModel {
    
    private String[] COLUMNS = {"Bike ID", "Type", "Hourly Rate", "Available", "Battery"};
    private List<Bike> bikes;
    private DataStore store;

    public BikeTableModel() {
        this.store = DataStore.getInstance();
        this.bikes = new ArrayList<>(store.getBikes());
    }

    public Bike getBikeAt(int row) {
        if (row >= 0 && row < bikes.size()) {
            return bikes.get(row);
        }
        return null;
    }

    public void filter(BikeType type) {
        List<Bike> allBikes = store.getBikes();
        if (type == null) {
            this.bikes = new ArrayList<>(allBikes);
        } else {
            this.bikes = new ArrayList<>();
            for (Bike b : allBikes) {
                if (b.getType() == type) {
                    this.bikes.add(b);
                }                                    
            }
        }
    }

    public int getRowCount() {
        return bikes.size();
    }

    public int getColumnCount() {
        return COLUMNS.length;
    }

    public String getColumnName(int col) {
        if (col >= 0 && col < COLUMNS.length) {
            return COLUMNS[col];
        }
        return "";
    }

    public Object getValueAt(int row, int col) {
        Bike b = bikes.get(row);
        switch (col) {
            case 0: return b.getBikeId();
            case 1: return b.getType();
            case 2: return b.getHourlyRate();
            case 3: return b.isAvailable() ? "Yes" : "No";
            case 4: return b.getBatteryLevel() + "%";
            default: return null;
        }
    }
}