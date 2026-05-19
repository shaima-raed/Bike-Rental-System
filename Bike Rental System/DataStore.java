package project.bikerental;

import java.util.ArrayList;
import java.util.List;

public class DataStore {
    
    private List<User> users;
    private int rentalCounter;
    private List<Bike> bikes;
    private List<Rental> rentals;
    
    private static DataStore instance;

    private DataStore() {
        this.users = new ArrayList<>();
        this.bikes = new ArrayList<>();
        this.rentals = new ArrayList<>();
        this.rentalCounter = 1;
        loadSampleData();
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Bike> getBikes() {
        return bikes;
    }

    public List<Rental> getRentals() {
        return rentals;
    }

    public User findUserById(String id) {
        for (User u : users) {
            if (u.getUserId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    public Bike findBikeById(String id) {
        for (Bike b : bikes) {
            if (b.getBikeId().equals(id)) {
                return b;
            }
        }
        return null;
    }

    public void addRental(Rental r) {
        rentals.add(r);
        rentalCounter++;
    }

    public String nextRentalId() {
        return "RENT-" + rentalCounter;
    }
   
    public void loadSampleData() {
    	if (users.isEmpty() && bikes.isEmpty()) {
    	users.add(new User("U-01", "Ali", 22, true));
        users.add(new User("U-02", "Sara", 19, false));
        users.add(new User("U-03", "Sami", 13, false));
        users.add(new User("U-04", "Raed",30, true));
        users.add(new User("U-05", "Maha",22, true));
        bikes.add(new Bike("BIKE-001", BikeType.REGULAR, 2.0, true,0));
        bikes.add(new Bike("BIKE-002", BikeType.ELECTRIC, 4.0, true, 100));
        bikes.add(new Bike("BIKE-003", BikeType.MOUNTAIN, 3.0, true,0));
        bikes.add(new Bike("BIKE-004", BikeType.ELECTRIC, 4.0, true, 20));
        bikes.add(new Bike("BIKE-005", BikeType.MOUNTAIN, 3.0, true,0));
        bikes.add(new Bike("BIKE-006", BikeType.REGULAR, 2.0, true,0));
        }
    }
}