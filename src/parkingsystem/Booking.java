package parkingsystem;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Model class representing a Parking Booking.
 */
public class Booking {
    private int       bookingId;
    private int       userId;
    private int       locationId;
    private String    vehicleNumber;
    private String    vehicleType;
    private Date      bookingDate;
    private Time      startTime;
    private Time      endTime;
    private int       spotNumber;
    private String    status;
    private Timestamp bookedAt;

    // ---- for display (JOIN fields) ----
    private String    userName;
    private String    locationName;

    public Booking() { }

    // Getters
    public int       getBookingId()     { return bookingId; }
    public int       getUserId()        { return userId; }
    public int       getLocationId()    { return locationId; }
    public String    getVehicleNumber() { return vehicleNumber; }
    public String    getVehicleType()   { return vehicleType; }
    public Date      getBookingDate()   { return bookingDate; }
    public Time      getStartTime()     { return startTime; }
    public Time      getEndTime()       { return endTime; }
    public int       getSpotNumber()    { return spotNumber; }
    public String    getStatus()        { return status; }
    public Timestamp getBookedAt()      { return bookedAt; }
    public String    getUserName()      { return userName; }
    public String    getLocationName()  { return locationName; }

    // Setters
    public void setBookingId(int id)          { this.bookingId     = id; }
    public void setUserId(int uid)            { this.userId        = uid; }
    public void setLocationId(int lid)        { this.locationId    = lid; }
    public void setVehicleNumber(String vn)   { this.vehicleNumber = vn; }
    public void setVehicleType(String vt)     { this.vehicleType   = vt; }
    public void setBookingDate(Date d)        { this.bookingDate   = d; }
    public void setStartTime(Time st)         { this.startTime     = st; }
    public void setEndTime(Time et)           { this.endTime       = et; }
    public void setSpotNumber(int sn)         { this.spotNumber    = sn; }
    public void setStatus(String s)           { this.status        = s; }
    public void setBookedAt(Timestamp t)      { this.bookedAt      = t; }
    public void setUserName(String un)        { this.userName      = un; }
    public void setLocationName(String ln)    { this.locationName  = ln; }
}
