package parkingsystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data-Access Object for reading Chandigarh parking locations.
 */
public class LocationDAO {

    /**
     * Returns all Chandigarh locations sorted alphabetically with live spot counts.
     */
    public List<Location> getAllLocations() {
        List<Location> list = new ArrayList<>();
        String sql = "SELECT location_id, location_name, total_spots, available_spots " +
                     "FROM locations ORDER BY location_name";

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return list;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs   = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(new Location(
                        rs.getInt("location_id"),
                        rs.getString("location_name"),
                        rs.getInt("total_spots"),
                        rs.getInt("available_spots")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
