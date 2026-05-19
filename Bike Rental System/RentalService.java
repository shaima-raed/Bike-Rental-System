package project.bikerental;

import java.time.LocalDateTime;

public class RentalService {
    
    private DataStore store;

    public RentalService() {
        this.store = DataStore.getInstance(); 
    }

    public String rentBike(String userId, String bikeId, int hours) {
        User user = store.findUserById(userId);
        Bike bike = store.findBikeById(bikeId);

        if (user == null || bike == null)
        	return "Error: User or Bike not found!";

        if (user.hasActiveRental()) 
        	return "Error: User already has an active rental!";

        if (!bike.isAvailable()) 
        	return "Error: Bike is not available!";

        if (bike.getType() == BikeType.ELECTRIC && bike.getBatteryLevel() < 100) {
            return "Error: Electric bikes must be 100% charged to be rented!";
        }
        if (bike.getType() == BikeType.MOUNTAIN && user.getAge() < 18) {
            return "Error: Mountain bikes are for ages 18 and above!";
        }

          
        String rId = store.nextRentalId();
        double cost = bike.getHourlyRate() * hours;
        
        Rental newRental = new Rental(rId, userId, bikeId, LocalDateTime.now(), hours, cost);
        
        store.addRental(newRental);
        user.setActiveRentalId(rId);
        bike.setAvailable(false);

        return "Rental Success! ID: " + rId;
    }

    public String returnBike(String rentalId) {
        Rental rental = null;
        for (Rental r : store.getRentals()) {
            if (r.getRentalId().equals(rentalId) && !r.isCompleted()) {
                rental = r;
                break;
            }
        }

        if (rental == null)
        	return "Error: Active rental not found!";

       
        rental.complete(0.0); 

        Bike bike = store.findBikeById(rental.getBikeId());
        User user = store.findUserById(rental.getUserId());
        
        bike.setAvailable(true);
        user.setActiveRentalId(null);

        return buildReceipt(rental, user, bike);
    }

    public String rechargeBike(String bikeId) {
        Bike bike = store.findBikeById(bikeId);
        if (bike == null) return "Error: Bike not found!";
        if (bike.getType() != BikeType.ELECTRIC) return "Error: Only electric bikes need recharge!";
        
        bike.setBatteryLevel(100);
        return "Bike " + bikeId + " fully recharged!";
    }

    public String buildReceipt(Rental r, User u, Bike b) {
        return "------- RENTAL RECEIPT -------" + "\n" +
               "Rental ID: " + r.getRentalId() + "\n" +
               "User Name: " + u.getName() + " (ID: " + u.getUserId() + ")\n" +
               "Bike Type: " + b.getType() + " (ID: " + b.getBikeId() + ")\n" +
               "Duration: " + r.getAgreedHours() + " hours\n" +
               "Total Cost: $" + r.getTotalCost() + "\n" +
               "Fine Applied: $" + r.getFine() + "\n" +
               "------------------------------";
    }
}