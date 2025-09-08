package ridehailing;

import java.util.*;


class User {
    protected int id;
    protected String name;
    protected String phone;

    public User(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public void display() {
        System.out.println("User: " + name + " | Phone: " + phone);
    }
}

class Rider extends User {
    private String preferredPayment;
    private double rating;
    private int totalTrips;

    public Rider(int id, String name, String phone, String preferredPayment) {
        super(id, name, phone);
        this.preferredPayment = preferredPayment;
        this.rating = 5.0;
        this.totalTrips = 0;
    }

    public String getPreferredPayment() { return preferredPayment; }
    public double getRating() { return rating; }

    public void updateRating(double newRating) {
        rating = (rating * totalTrips + newRating) / (++totalTrips);
    }

    @Override
    public void display() {
        System.out.println("Rider: " + name + " | Rating: " + rating +
                           " | Payment: " + preferredPayment);
    }
}


class Driver extends User {
    private String vehicleNo;
    private boolean available;
    private double rating;
    private double earnings;
    private int trips;

    public Driver(int id, String name, String phone, String vehicleNo, String vehicleType) {
        super(id, name, phone);
        this.vehicleNo = vehicleNo;
        this.available = true;
        this.rating = 5.0;
        this.earnings = 0.0;
        this.trips = 0;
    }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public double getEarnings() { return earnings; }
    public double getRating() { return rating; }

    public void addEarnings(double fare) {
        earnings += fare;
        trips++;
    }

    public void updateRating(double newRating) {
        rating = (rating * trips + newRating) / (trips + 1);
    }

    @Override
    public void display() {
        System.out.println("Driver: " + name + " | Vehicle: " + vehicleNo +
                " | Available: " + available + " | Rating: " + rating +
                " | Earnings: ₹" + earnings);
    }
}


class RideService {
    private List<Rider> riders;
    private List<Driver> drivers;
    private List<String> tripHistory;

    public RideService() {
        riders = new ArrayList<>();
        drivers = new ArrayList<>();
        tripHistory = new ArrayList<>();
    }

    public void registerRider(Rider rider) { riders.add(rider); }
    public void registerDriver(Driver driver) { drivers.add(driver); }

    // Method Overloading
    public double fare(double distance) {
        return distance * 10; // ₹10/km
    }

    public double fare(double distance, double time, double surcharge) {
        return distance * 10 + time * 2 + surcharge;
    }

    public void requestRide(Rider rider, double distance, double time) {
        Driver driver = assignDriver();
        if (driver == null) {
            System.out.println("❌ No available drivers for " + rider.getName());
            return;
        }

        double tripFare = fare(distance, time, 20);
        driver.setAvailable(false);
        driver.addEarnings(tripFare);

        String trip = "Rider: " + rider.getName() +
                      " | Driver: " + driver.getName() +
                      " | Fare: ₹" + tripFare;
        tripHistory.add(trip);

        System.out.println("✅ Ride started -> " + trip);

        completeRide(rider, driver, tripFare);
    }

    private Driver assignDriver() {
        for (Driver d : drivers) {
            if (d.isAvailable()) return d;
        }
        return null;
    }

    private void completeRide(Rider rider, Driver driver, double fare) {
        driver.setAvailable(true);
        rider.updateRating(5.0);
        driver.updateRating(5.0);
        System.out.println("✅ Ride completed. " + driver.getName() + " earned ₹" + fare);
    }

    public void showTripHistory() {
        System.out.println("\n--- Trip History ---");
        for (String t : tripHistory) System.out.println(t);
    }

    public void showDriverLeaderboard() {
        System.out.println("\n--- Driver Leaderboard ---");
        drivers.sort((d1, d2) -> Double.compare(d2.getEarnings(), d1.getEarnings()));
        for (Driver d : drivers) d.display();
    }
}


public class riderapp {
    public static void main(String[] args) {
        RideService service = new RideService();

        
        Rider r1 = new Rider(1, "Arjun", "9876543210", "UPI");
        Rider r2 = new Rider(2, "Meera", "9123456780", "Cash");

        service.registerRider(r1);
        service.registerRider(r2);

        
        Driver d1 = new Driver(1, "Rajesh", "8888888888", "KA01AB1234", "Sedan");
        Driver d2 = new Driver(2, "Vikram", "9999999999", "KA02XY5678", "SUV");

        service.registerDriver(d1);
        service.registerDriver(d2);

        
        service.requestRide(r1, 12, 25);
        service.requestRide(r2, 7, 15);
        service.requestRide(r1, 5, 10);

       
        service.showTripHistory();
        service.showDriverLeaderboard();
    }
}

	