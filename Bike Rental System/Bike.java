package project.bikerental;

public class Bike {
    
    private String bikeId;
    private BikeType type;
    private int batteryLevel;
    private boolean available;
    private double hourlyRate;
    
    public Bike(String bikeId, BikeType type, double hourlyRate, boolean available, int batteryLevel) {
        this.bikeId = bikeId;
        this.type = type;
        this.hourlyRate = hourlyRate;
        this.available = available;
        this.batteryLevel = batteryLevel;
    }
    
    public String getBikeId() {
        return bikeId;
    }

    public BikeType getType() {
        return type;
    }

    public int getBatteryLevel() {
        return batteryLevel;
    }
    
    public void setBatteryLevel(int batteryLevel) {
        this.batteryLevel = batteryLevel;
    }
    
    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean flag) {
        this.available = flag;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    @Override
    public String toString() {
        return type + " Bike (" + bikeId + ")";
    }
}