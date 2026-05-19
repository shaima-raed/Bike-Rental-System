package project.bikerental;
import java.time.LocalDateTime;
import java.time.Duration;

public class Rental {
	
private String rentalId;
private double totalCost;
private double fine;
private String userId;
private boolean completed;
private String bikeId;
private int agreedHours;
private static final double FINE_RATE_PER_HOUR =2.0;
private LocalDateTime endTime;
private LocalDateTime startTime;

public Rental(String rentalId, String userId, String bikeId, LocalDateTime startTime, int agreedHours, double totalCost) {
    this.rentalId = rentalId;
    this.userId = userId;
    this.bikeId = bikeId;
    this.startTime = startTime;
    this.agreedHours = agreedHours;
    this.totalCost = totalCost;
    this.endTime = null;  
    this.completed = false; 
    this.fine = 0.0;  
}

public String getUserId() {
    return userId;
}

public String getBikeId() {
    return bikeId;
}

public boolean isCompleted() {
    return completed;
}

public int getAgreedHours() {
    return agreedHours;
}

public LocalDateTime getStartTime() {
    return startTime;
}

public void complete(double extraCost) {
    this.completed = true;
    this.endTime = LocalDateTime.now();

    Duration duration = Duration.between(startTime, endTime);
    long hoursUsed = duration.toHours();

    if (hoursUsed == 0)
    	hoursUsed = 1; 

    if (hoursUsed > agreedHours) {
        long lateHours = hoursUsed - agreedHours;
        this.fine = lateHours * FINE_RATE_PER_HOUR;
    } else {
        this.fine = extraCost;
    }
    
    this.totalCost += this.fine; 
}

public double getTotalCost() {
    return totalCost;
}

public double getGrandTotal() {
    return totalCost + fine;
}

public String getRentalId() {
    return rentalId;
}

public LocalDateTime getEndTime() {
    return endTime;
}

public double getFine() {
    return fine;
}

}
