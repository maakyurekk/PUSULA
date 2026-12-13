
package com.pusula.map;

public class MapTile {

    public static final int SIZE = 256;

    private final int x;
    private final int y;
    private final int zoom;

    public MapTile(int x, int y, int zoom) {
        this.x = x;
        this.y = y;
        this.zoom = zoom;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZoom() {
        return zoom;
    }

    public String getUrl() {
        return "https://tile.openstreetmap.org/"
            + zoom + "/" + x + "/" + y + ".png";
    }

    public String getKey() {
        return zoom + "/" + x + "/" + y;
    }
}
