package ca.hccis.loadsheet.entity;

/**
 * The airports that can be searched on the Live Flights page, with the position sent to the api.
 *
 * @author Kody Verhulp
 * @since 20261207
 */
public enum SearchAirport {
    CYYG("Charlottetown", 46.2900, -63.1211),
    CYHZ("Halifax", 44.8808, -63.5086),
    CYQM("Moncton", 46.1122, -64.6786),
    CYUL("Montréal", 45.4706, -73.7408),
    CYYZ("Toronto", 43.6772, -79.6306),
    CYVR("Vancouver", 49.1939, -123.1844),
    KJFK("New York", 40.6398, -73.7789),
    EGLL("London", 51.4706, -0.4619);

    private final String city;
    private final double latitude;
    private final double longitude;

    SearchAirport(String city, double latitude, double longitude) {
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getCity() {
        return city;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
