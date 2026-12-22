
package com.pusula.map;

import javafx.scene.paint.Color;

public class SearchArea {

    private final String name;
    private java.util.List<MapCoordinate> vertices = java.util.List.of();
    public void setVertices(java.util.List<MapCoordinate> p){vertices=java.util.List.copyOf(p);}
    public java.util.List<MapCoordinate> getVertices(){return vertices;}

    private final MapCoordinate northWest;
    private final MapCoordinate southEast;

    private String status = "BEKLIYOR";

    public SearchArea(
            String name,
            MapCoordinate northWest,
            MapCoordinate southEast) {

        this.name = name;
        this.northWest = northWest;
        this.southEast = southEast;
    }

    public SearchArea(
            String name,
            MapCoordinate northWest,
            MapCoordinate southEast,
            boolean searched) {

        this(name, northWest, southEast);

        setSearched(searched);
    }

    public String getName() {

        return name;
    }

    public MapCoordinate getNorthWest() {

        return northWest;
    }

    public MapCoordinate getSouthEast() {

        return southEast;
    }

    public boolean isSearched() {

        return "TAMAMLANDI".equals(status);
    }

    public void setSearched(boolean searched) {

        this.status = searched
            ? "TAMAMLANDI"
            : "BEKLIYOR";
    }

    public String getStatus() {

        return status;
    }

    public void setStatus(String status) {

        this.status = status == null
            ? "BEKLIYOR"
            : status;
    }

    public Color getColor() {

        return switch (status) {

            case "TAMAMLANDI" ->
                Color.web("#55b881");

            case "ARANIYOR" ->
                Color.web("#d99546");

            default ->
                Color.web("#e4c454");
        };
    }

    public MapCoordinate getCenter() {

        return new MapCoordinate(

            (
                northWest.getLatitude()
                + southEast.getLatitude()
            ) / 2.0,

            (
                northWest.getLongitude()
                + southEast.getLongitude()
            ) / 2.0
        );
    }
}
