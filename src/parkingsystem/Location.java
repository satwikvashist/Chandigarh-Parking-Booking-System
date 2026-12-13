package parkingsystem;

/**
 * Model class representing a parking Location in Chandigarh.
 */
public class Location {
    private int    locationId;
    private String locationName;
    private int    totalSpots;
    private int    availableSpots;

    public Location() { }

    public Location(int locationId, String locationName, int totalSpots, int availableSpots) {
        this.locationId     = locationId;
        this.locationName   = locationName;
        this.totalSpots     = totalSpots;
        this.availableSpots = availableSpots;
    }

    public int    getLocationId()     { return locationId; }
    public String getLocationName()   { return locationName; }
    public int    getTotalSpots()     { return totalSpots; }
    public int    getAvailableSpots() { return availableSpots; }

    public void setLocationId(int id)         { this.locationId     = id; }
    public void setLocationName(String name)  { this.locationName   = name; }
    public void setTotalSpots(int t)          { this.totalSpots     = t; }
    public void setAvailableSpots(int a)      { this.availableSpots = a; }

    @Override
    public String toString() {
        return locationName + "  [" + availableSpots + "/" + totalSpots + " free]";
    }
}
