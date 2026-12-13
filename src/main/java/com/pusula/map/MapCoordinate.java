
package com.pusula.map;

public class MapCoordinate {

    private final double latitude;
    private final double longitude;

    public MapCoordinate(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return String.format(
            java.util.Locale.US,
            "%.6f, %.6f", latitude, longitude
        );
    }
}
