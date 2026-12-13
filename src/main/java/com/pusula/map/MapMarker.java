
package com.pusula.map;

import javafx.scene.paint.Color;

public class MapMarker {

    private final MapCoordinate coordinate;
    private final String title;
    private final Color color;

    public MapMarker(MapCoordinate coordinate,
                     String title, Color color) {

        this.coordinate = coordinate;
        this.title = title;
        this.color = color;
    }

    public MapCoordinate getCoordinate() {
        return coordinate;
    }

    public String getTitle() {
        return title;
    }

    public Color getColor() {
        return color;
    }
}
