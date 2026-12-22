
package com.pusula.map;

import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.nio.file.Files;
import java.nio.file.Path;

import java.time.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class MapView extends Region {

    private static final int TILE_SIZE = 256;

    private static final int MIN_ZOOM = 3;
    private static final int MAX_ZOOM = 19;

    private static final int MAX_CACHE_SIZE = 300;
    private static final int MAX_LOADING_TILES = 6;

    private static final double MAX_LATITUDE =
        85.05112878;

    private static final long CACHE_DURATION =
        Duration.ofDays(7).toMillis();

    private final Canvas canvas;
    private boolean markerDetailsEnabled;
    private final Map<MapMarker,String> markerDetails = new HashMap<>();
    public void enableMarkerDetails() { markerDetailsEnabled=true; }
    public void addMarker(MapMarker m,String details) { markerDetails.put(m,details); addMarker(m); }
    private final List<javafx.geometry.Rectangle2D> labelBounds = new ArrayList<>();
    private boolean reserveLabel(double x, double y, double w, double h) {
        var r = new javafx.geometry.Rectangle2D(x,y,w,h);
        if (x < 0 || y < 0 || x+w > canvas.getWidth() || y+h > canvas.getHeight()-25) return false;
        for (var other : labelBounds) if (other.intersects(r)) return false;
        labelBounds.add(r); return true;
    }
    public void fitOperation() {
        List<MapCoordinate> points = new ArrayList<>();
        for (MapMarker m : markers) points.add(m.getCoordinate());
        for (SearchArea a : searchAreas) { points.add(a.getNorthWest()); points.add(a.getSouthEast()); }
        if (points.isEmpty()) return;
        double minX=Double.POSITIVE_INFINITY,minY=minX,maxX=Double.NEGATIVE_INFINITY,maxY=maxX;
        for (MapCoordinate p : points) {
            Point2D w=toWorld(p.getLatitude(),p.getLongitude(),0);
            minX=Math.min(minX,w.getX()); maxX=Math.max(maxX,w.getX());
            minY=Math.min(minY,w.getY()); maxY=Math.max(maxY,w.getY());
        }
        int z=17;
        while(z>MIN_ZOOM && ((maxX-minX)*Math.pow(2,z)>Math.max(1,canvas.getWidth()-140) || (maxY-minY)*Math.pow(2,z)>Math.max(1,canvas.getHeight()-140))) z--;
        MapCoordinate c=fromWorld((minX+maxX)/2,(minY+maxY)/2,0);
        setCenter(c.getLatitude(),c.getLongitude()); setZoom(z);
    }

    private final HttpClient httpClient;

    private final Path cacheDirectory = Path.of(
        System.getProperty("user.home"),
        ".pusula",
        "map-cache"
    );

    private final Map<String, Image> tileCache =
        new LinkedHashMap<>(300, 0.75f, true) {

            @Override
            protected boolean removeEldestEntry(
                    Map.Entry<String, Image> eldest) {

                return size() > MAX_CACHE_SIZE;
            }
        };

    private final Set<String> loadingTiles =
        new HashSet<>();

    private final Map<String, Long> retryAfter =
        new HashMap<>();

    private final List<MapMarker> markers =
        new ArrayList<>();

    private final List<SearchArea> searchAreas =
        new ArrayList<>();

    private double centerLatitude = 40.735;
    private double centerLongitude = 31.606;

    private int zoom = 12;

    private double lastMouseX;
    private double lastMouseY;

    private double pressMouseX;
    private double pressMouseY;

    private boolean dragging = false;

    private Consumer<MapCoordinate>
        coordinateSelectedListener;

    public MapView() {

        canvas = new Canvas();

        httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(
                HttpClient.Redirect.NORMAL
            )
            .build();

        getChildren().add(canvas);

        setMinSize(0, 0);

        setPrefSize(800, 600);

        setMaxSize(
            Double.MAX_VALUE,
            Double.MAX_VALUE
        );

        setStyle(
            "-fx-background-color: #181d23;"
        );

        widthProperty().addListener(
            (obs, eski, yeni) -> resizeCanvas()
        );

        heightProperty().addListener(
            (obs, eski, yeni) -> resizeCanvas()
        );

        mouseOlaylariniAyarla();
    }

    // =========================================
    // CANVAS BOYUTLANDIRMA
    // =========================================

    private void resizeCanvas() {

        canvas.setWidth(
            Math.max(0, getWidth())
        );

        canvas.setHeight(
            Math.max(0, getHeight())
        );

        drawMap();
    }

    @Override
    protected void layoutChildren() {

        canvas.relocate(0, 0);

        if (canvas.getWidth() != getWidth()
                || canvas.getHeight() != getHeight()) {

            resizeCanvas();
        }
    }

    // =========================================
    // FARE KONTROLLERI
    // =========================================

    private void mouseOlaylariniAyarla() {

        canvas.setOnMousePressed(event -> {

            if (event.getButton()
                    != MouseButton.PRIMARY) {

                return;
            }

            lastMouseX = event.getX();
            lastMouseY = event.getY();

            pressMouseX = event.getX();
            pressMouseY = event.getY();

            dragging = false;

            canvas.setCursor(
                javafx.scene.Cursor.CLOSED_HAND
            );
        });

        canvas.setOnMouseDragged(event -> {

            if (!event.isPrimaryButtonDown()) {

                return;
            }

            double hareket = Math.hypot(

                event.getX() - pressMouseX,

                event.getY() - pressMouseY
            );

            if (!dragging && hareket < 4) {

                return;
            }

            dragging = true;

            double deltaX =
                event.getX() - lastMouseX;

            double deltaY =
                event.getY() - lastMouseY;

            Point2D center = toWorld(
                centerLatitude,
                centerLongitude,
                zoom
            );

            MapCoordinate coordinate =
                fromWorld(

                    center.getX() - deltaX,

                    center.getY() - deltaY,

                    zoom
                );

            centerLatitude =
                coordinate.getLatitude();

            centerLongitude =
                coordinate.getLongitude();

            lastMouseX = event.getX();
            lastMouseY = event.getY();

            drawMap();
        });

        canvas.setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.SECONDARY && markerDetailsEnabled) {
                List<MapMarker> hits = new ArrayList<>();
                for (MapMarker m : markers) if (coordinateToScreen(m.getCoordinate()).distance(event.getX(),event.getY()) <= 18) hits.add(m);
                if (!hits.isEmpty()) {
                    javafx.scene.control.ContextMenu menu = new javafx.scene.control.ContextMenu();
                    for (MapMarker m : hits) {
                        var item = new javafx.scene.control.MenuItem(m.getTitle());
                        item.setOnAction(e -> { var a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION); a.setHeaderText(m.getTitle()); a.setContentText(markerDetails.getOrDefault(m, String.format(java.util.Locale.US,"Enlem: %.6f\nBoylam: %.6f",m.getCoordinate().getLatitude(),m.getCoordinate().getLongitude()))); a.showAndWait(); });
                        menu.getItems().add(item);
                    }
                    menu.show(canvas,event.getScreenX(),event.getScreenY());
                }
                return;
            }

            if (event.getButton()
                    != MouseButton.PRIMARY) {

                return;
            }

            canvas.setCursor(
                javafx.scene.Cursor.OPEN_HAND
            );

            if (!dragging
                    && coordinateSelectedListener
                        != null) {

                MapCoordinate coordinate =
                    screenToCoordinate(

                        event.getX(),

                        event.getY()
                    );

                coordinateSelectedListener.accept(
                    coordinate
                );
            }

            dragging = false;
        });

        canvas.setOnMouseEntered(event -> {

            canvas.setCursor(
                javafx.scene.Cursor.OPEN_HAND
            );
        });

        canvas.setOnScroll(event -> {

            if (event.getDeltaY() == 0) {

                return;
            }

            int newZoom = zoom
                + (event.getDeltaY() > 0 ? 1 : -1);

            newZoom = Math.max(

                MIN_ZOOM,

                Math.min(MAX_ZOOM, newZoom)
            );

            if (newZoom == zoom) {

                return;
            }

            MapCoordinate mouseCoordinate =
                screenToCoordinate(

                    event.getX(),

                    event.getY()
                );

            zoom = newZoom;

            Point2D mouseWorld = toWorld(

                mouseCoordinate.getLatitude(),

                mouseCoordinate.getLongitude(),

                zoom
            );

            double centerX = mouseWorld.getX()
                - event.getX()
                + canvas.getWidth() / 2.0;

            double centerY = mouseWorld.getY()
                - event.getY()
                + canvas.getHeight() / 2.0;

            MapCoordinate newCenter = fromWorld(

                centerX,

                centerY,

                zoom
            );

            centerLatitude =
                newCenter.getLatitude();

            centerLongitude =
                newCenter.getLongitude();

            drawMap();

            event.consume();
        });
    }

    // =========================================
    // HARITA MERKEZI VE ZOOM
    // =========================================

    public void setCenter(
            double latitude,
            double longitude) {

        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)) {

            return;
        }

        centerLatitude = Math.max(

            -MAX_LATITUDE,

            Math.min(MAX_LATITUDE, latitude)
        );

        centerLongitude =
            normalizeLongitude(longitude);

        drawMap();
    }

    public double getCenterLatitude() {

        return centerLatitude;
    }

    public double getCenterLongitude() {

        return centerLongitude;
    }

    public int getZoom() {

        return zoom;
    }

    public void setZoom(int zoom) {

        this.zoom = Math.max(

            MIN_ZOOM,

            Math.min(MAX_ZOOM, zoom)
        );

        drawMap();
    }

    public void zoomIn() {

        if (zoom < MAX_ZOOM) {

            zoom++;

            drawMap();
        }
    }

    public void zoomOut() {

        if (zoom > MIN_ZOOM) {

            zoom--;

            drawMap();
        }
    }

    // =========================================
    // KOORDINAT SECIMI
    // =========================================

    public void setOnCoordinateSelected(
            Consumer<MapCoordinate> listener) {

        coordinateSelectedListener = listener;
    }

    public MapCoordinate screenToCoordinate(
            double screenX,
            double screenY) {

        Point2D center = toWorld(

            centerLatitude,

            centerLongitude,

            zoom
        );

        double worldX = center.getX()
            + screenX
            - canvas.getWidth() / 2.0;

        double worldY = center.getY()
            + screenY
            - canvas.getHeight() / 2.0;

        return fromWorld(
            worldX,
            worldY,
            zoom
        );
    }

    public Point2D coordinateToScreen(
            MapCoordinate coordinate) {

        Point2D center = toWorld(

            centerLatitude,

            centerLongitude,

            zoom
        );

        Point2D point = toWorld(

            coordinate.getLatitude(),

            coordinate.getLongitude(),

            zoom
        );

        double worldSize =
            TILE_SIZE * Math.pow(2, zoom);

        double deltaX =
            point.getX() - center.getX();

        if (deltaX > worldSize / 2.0) {

            deltaX -= worldSize;

        } else if (deltaX < -worldSize / 2.0) {

            deltaX += worldSize;
        }

        return new Point2D(

            deltaX
                + canvas.getWidth() / 2.0,

            point.getY()
                - center.getY()
                + canvas.getHeight() / 2.0
        );
    }

    // =========================================
    // WEB MERCATOR DONUSUMLERI
    // =========================================

    private Point2D toWorld(
            double latitude,
            double longitude,
            int zoomLevel) {

        latitude = Math.max(

            -MAX_LATITUDE,

            Math.min(MAX_LATITUDE, latitude)
        );

        double worldSize =
            TILE_SIZE * Math.pow(2, zoomLevel);

        double x =
            (longitude + 180.0)
                / 360.0
                * worldSize;

        double latitudeRad =
            Math.toRadians(latitude);

        double y = (

            1.0 - Math.log(

                Math.tan(latitudeRad)
                    + 1.0 / Math.cos(latitudeRad)

            ) / Math.PI

        ) / 2.0 * worldSize;

        return new Point2D(x, y);
    }

    private MapCoordinate fromWorld(
            double x,
            double y,
            int zoomLevel) {

        double worldSize =
            TILE_SIZE * Math.pow(2, zoomLevel);

        y = Math.max(
            0,
            Math.min(worldSize, y)
        );

        double longitude =
            x / worldSize * 360.0 - 180.0;

        double n = Math.PI
            - 2.0 * Math.PI * y / worldSize;

        double latitude = Math.toDegrees(

            Math.atan(Math.sinh(n))
        );

        return new MapCoordinate(

            latitude,

            normalizeLongitude(longitude)
        );
    }

    private double normalizeLongitude(
            double longitude) {

        return (

            (longitude + 180.0) % 360.0
                + 360.0

        ) % 360.0 - 180.0;
    }

    // =========================================
    // ISARETCI YONETIMI
    // =========================================

    public void addMarker(MapMarker marker) {

        if (marker == null) {

            return;
        }

        markers.add(marker);

        drawMap();
    }

    public void removeMarker(MapMarker marker) {

        markers.remove(marker);

        drawMap();
    }

    public void clearMarkers() {

        markers.clear();
        markerDetails.clear();

        drawMap();
    }

    public List<MapMarker> getMarkers() {

        return List.copyOf(markers);
    }

    // =========================================
    // ARAMA BOLGESI YONETIMI
    // =========================================

    public void addSearchArea(SearchArea area) {

        if (area == null) {

            return;
        }

        searchAreas.add(area);

        drawMap();
    }

    public void removeSearchArea(SearchArea area) {

        searchAreas.remove(area);

        drawMap();
    }

    public void clearSearchAreas() {

        searchAreas.clear();

        drawMap();
    }

    public List<SearchArea> getSearchAreas() {

        return List.copyOf(searchAreas);
    }

    public void clearAll() {

        markers.clear();
        markerDetails.clear();

        searchAreas.clear();

        drawMap();
    }

    // =========================================
    // ANA HARITA CIZIMI
    // =========================================

    public void drawMap() {

        double width = canvas.getWidth();

        double height = canvas.getHeight();

        if (width <= 0 || height <= 0) {

            return;
        }

        GraphicsContext gc =
            canvas.getGraphicsContext2D();

        gc.setFill(
            Color.web("#181d23")
        );

        gc.fillRect(
            0, 0, width, height
        );

        drawTiles(gc);

        labelBounds.clear();
        drawSearchAreas(gc);

        drawMarkers(gc);

        drawScale(gc);

        drawAttribution(gc);
    }

    // =========================================
    // HARITA KAROLARI
    // =========================================

    private void drawTiles(GraphicsContext gc) {

        Point2D center = toWorld(

            centerLatitude,

            centerLongitude,

            zoom
        );

        double startX = center.getX()
            - canvas.getWidth() / 2.0;

        double startY = center.getY()
            - canvas.getHeight() / 2.0;

        double endX =
            startX + canvas.getWidth();

        double endY =
            startY + canvas.getHeight();

        int firstTileX = (int) Math.floor(
            startX / TILE_SIZE
        );

        int firstTileY = (int) Math.floor(
            startY / TILE_SIZE
        );

        int lastTileX = (int) Math.ceil(
            endX / TILE_SIZE
        ) - 1;

        int lastTileY = (int) Math.ceil(
            endY / TILE_SIZE
        ) - 1;

        int tileCount = 1 << zoom;

        for (int y = firstTileY;
                y <= lastTileY;
                y++) {

            if (y < 0 || y >= tileCount) {

                continue;
            }

            for (int x = firstTileX;
                    x <= lastTileX;
                    x++) {

                int wrappedX =
                    Math.floorMod(x, tileCount);

                double screenX =
                    x * TILE_SIZE - startX;

                double screenY =
                    y * TILE_SIZE - startY;

                String key = zoom
                    + "/" + wrappedX
                    + "/" + y;

                Image image = tileCache.get(key);

                if (image != null) {

                    gc.drawImage(

                        image,

                        screenX,

                        screenY,

                        TILE_SIZE,

                        TILE_SIZE
                    );

                } else {

                    gc.setFill(
                        Color.web("#252c33")
                    );

                    gc.fillRect(

                        screenX,

                        screenY,

                        TILE_SIZE,

                        TILE_SIZE
                    );

                    gc.setStroke(
                        Color.web("#303942")
                    );

                    gc.setLineWidth(1);

                    gc.strokeRect(

                        screenX,

                        screenY,

                        TILE_SIZE,

                        TILE_SIZE
                    );

                    loadTile(
                        wrappedX,
                        y,
                        zoom,
                        key
                    );
                }
            }
        }
    }

    // =========================================
    // KARO INDIRME VE ONBELLEK
    // =========================================

    private void loadTile(
            int x,
            int y,
            int zoomLevel,
            String key) {

        if (tileCache.containsKey(key)
                || loadingTiles.contains(key)) {

            return;
        }

        if (loadingTiles.size()
                >= MAX_LOADING_TILES) {

            return;
        }

        long now = System.currentTimeMillis();

        if (retryAfter.getOrDefault(key, 0L)
                > now) {

            return;
        }

        loadingTiles.add(key);

        Path tilePath = cacheDirectory

            .resolve(String.valueOf(zoomLevel))

            .resolve(String.valueOf(x))

            .resolve(y + ".png");

        CompletableFuture.supplyAsync(() -> {

            try {

                if (Files.exists(tilePath)) {

                    long modified =
                        Files.getLastModifiedTime(
                            tilePath
                        ).toMillis();

                    if (System.currentTimeMillis()
                            - modified
                            < CACHE_DURATION) {

                        return Files.readAllBytes(
                            tilePath
                        );
                    }
                }

            } catch (Exception ignored) {

                // Disk onbellegi okunamazsa
                // internetten yuklemeye devam et.
            }

            return null;

        }).thenCompose(cachedBytes -> {

            if (cachedBytes != null) {

                return CompletableFuture
                    .completedFuture(cachedBytes);
            }

            String url =
                "https://tile.openstreetmap.org/"
                + zoomLevel
                + "/" + x
                + "/" + y
                + ".png";

            HttpRequest request =
                HttpRequest.newBuilder()

                    .uri(URI.create(url))

                    .timeout(
                        Duration.ofSeconds(15)
                    )

                    .header(
                        "User-Agent",
                        "PUSULA-Educational-JavaFX/1.0"
                    )

                    .GET()

                    .build();

            return httpClient.sendAsync(

                request,

                HttpResponse.BodyHandlers
                    .ofByteArray()

            ).thenApply(response -> {

                if (response.statusCode() != 200) {

                    return null;
                }

                byte[] bytes = response.body();

                try {

                    Files.createDirectories(
                        tilePath.getParent()
                    );

                    Files.write(tilePath, bytes);

                } catch (Exception ignored) {

                    // Disk kaydi basarisiz olsa bile
                    // haritayi gostermeye devam et.
                }

                return bytes;
            });

        }).whenComplete((bytes, error) -> {

            Platform.runLater(() -> {

                loadingTiles.remove(key);

                if (error == null && bytes != null) {

                    Image image = new Image(

                        new ByteArrayInputStream(
                            bytes
                        )
                    );

                    if (!image.isError()) {

                        tileCache.put(key, image);

                        retryAfter.remove(key);

                    } else {

                        retryAfter.put(

                            key,

                            System.currentTimeMillis()
                                + 60000
                        );

                        CompletableFuture.runAsync(() -> {

                            try {

                                Files.deleteIfExists(
                                    tilePath
                                );

                            } catch (Exception ignored) {
                            }
                        });
                    }

                } else {

                    retryAfter.put(

                        key,

                        System.currentTimeMillis()
                            + 60000
                    );
                }

                if (getScene() != null) {

                    drawMap();
                }
            });
        });
    }

    // =========================================
    // ARAMA BOLGELERINI CIZ
    // =========================================

    private void drawSearchAreas(
            GraphicsContext gc) {

        for (SearchArea area : searchAreas) {

            Point2D northWest =
                coordinateToScreen(
                    area.getNorthWest()
                );

            Point2D southEast =
                coordinateToScreen(
                    area.getSouthEast()
                );

            double x = Math.min(

                northWest.getX(),

                southEast.getX()
            );

            double y = Math.min(

                northWest.getY(),

                southEast.getY()
            );

            double width = Math.abs(

                southEast.getX()
                    - northWest.getX()
            );

            double height = Math.abs(

                southEast.getY()
                    - northWest.getY()
            );

            if (x + width < 0
                    || y + height < 0
                    || x > canvas.getWidth()
                    || y > canvas.getHeight()) {

                continue;
            }

            Color color = area.getColor();

            // Yari saydam bolge dolgusu

            gc.setFill(

                new Color(

                    color.getRed(),

                    color.getGreen(),

                    color.getBlue(),

                    0.25
                )
            );

            var vertices = area.getVertices();
            double[] px = new double[vertices.size()], py = new double[vertices.size()];
            for(int i=0;i<vertices.size();i++){var pt=coordinateToScreen(vertices.get(i));px[i]=pt.getX();py[i]=pt.getY();}
            if(vertices.isEmpty()) gc.fillRect(x,y,width,height); else if(vertices.size()>=3) gc.fillPolygon(px,py,px.length);

            // Bolge sinirlari

            gc.setStroke(color);

            gc.setLineWidth(2.5);

            if ("BEKLIYOR".equals(
                    area.getStatus())) {

                gc.setLineDashes(8, 5);

            } else {

                gc.setLineDashes();
            }

            if(vertices.isEmpty()) gc.strokeRect(x,y,width,height); else if(vertices.size()>=3) gc.strokePolygon(px,py,px.length); else gc.strokePolyline(px,py,px.length);

            gc.setLineDashes();

            // Kose noktalari
            if(vertices.isEmpty()) {

            gc.setFill(color);

            gc.fillOval(
                x - 3, y - 3, 6, 6
            );

            gc.fillOval(
                x + width - 3,
                y - 3,
                6, 6
            );

            gc.fillOval(
                x - 3,
                y + height - 3,
                6, 6
            );

            gc.fillOval(
                x + width - 3,
                y + height - 3,
                6, 6
            );

            } else { for(int i=0;i<px.length;i++) gc.fillOval(px[i]-3,py[i]-3,6,6); }
            // Bolge adi ve durum etiketi

            double centerX = x + width / 2.0;

            double centerY = y + height / 2.0;

            String statusText = switch (
                    area.getStatus()) {

                case "TAMAMLANDI" ->
                    "TAMAMLANDI";

                case "ARANIYOR" ->
                    "ARANIYOR";

                default ->
                    "BEKLIYOR";
            };

            String title = area.getName();

            double labelWidth = Math.max(

                title.length() * 7.5 + 20,

                statusText.length() * 7 + 20
            );

            if (!reserveLabel(centerX-labelWidth/2, centerY-22,labelWidth,44)) continue;
            gc.setFill(

                Color.web("#181d23", 0.90)
            );

            gc.fillRoundRect(

                centerX - labelWidth / 2.0,

                centerY - 22,

                labelWidth,

                44,

                4,

                4
            );

            gc.setTextAlign(

                javafx.scene.text.TextAlignment
                    .CENTER
            );

            gc.setFont(

                Font.font(
                    "Segoe UI",
                    FontWeight.BOLD,
                    12
                )
            );

            gc.setFill(Color.WHITE);

            gc.fillText(

                title,

                centerX,

                centerY - 5
            );

            gc.setFont(

                Font.font(
                    "Segoe UI",
                    10
                )
            );

            gc.setFill(color);

            gc.fillText(

                statusText,

                centerX,

                centerY + 12
            );

            gc.setTextAlign(

                javafx.scene.text.TextAlignment
                    .LEFT
            );
        }
    }

    // =========================================
    // HARITA ISARETCILERINI CIZ
    // =========================================

    private void drawMarkers(GraphicsContext gc) {

        for (MapMarker marker : markers) {

            Point2D point =
                coordinateToScreen(
                    marker.getCoordinate()
                );

            double x = point.getX();

            double y = point.getY();

            if (x < -50
                    || y < -50
                    || x > canvas.getWidth() + 50
                    || y > canvas.getHeight() + 50) {

                continue;
            }

            Color color = marker.getColor();

            // Dis halka

            gc.setFill(

                new Color(

                    color.getRed(),

                    color.getGreen(),

                    color.getBlue(),

                    0.25
                )
            );

            gc.fillOval(

                x - 15,

                y - 15,

                30,

                30
            );

            // Ana isaretci

            gc.setFill(color);

            gc.fillOval(

                x - 7,

                y - 7,

                14,

                14
            );

            gc.setStroke(Color.WHITE);

            gc.setLineWidth(2);

            gc.strokeOval(

                x - 7,

                y - 7,

                14,

                14
            );

            // Isaretci etiketi

            String title = marker.getTitle();

            if (title == null
                    || title.isBlank()) {

                continue;
            }

            double labelWidth =
                title.length() * 7.2 + 18;

            double labelY = y - 40;
            boolean placed = false;
            for (int offset : new int[]{0,-25,55,-50,80}) {
                if (reserveLabel(x-labelWidth/2,labelY+offset,labelWidth,22)) { labelY+=offset; placed=true; break; }
            }
            if (!placed) continue;
            if (labelY != y-40) { gc.setStroke(color); gc.setLineWidth(1); gc.strokeLine(x,y,x,labelY+11); }
            gc.setFill(

                Color.web("#181d23", 0.90)
            );

            gc.fillRoundRect(

                x - labelWidth / 2.0,

                labelY,

                labelWidth,

                22,

                4,

                4
            );

            gc.setFont(

                Font.font(
                    "Segoe UI",
                    FontWeight.BOLD,
                    11
                )
            );

            gc.setFill(Color.WHITE);

            gc.setTextAlign(

                javafx.scene.text.TextAlignment
                    .CENTER
            );

            gc.fillText(

                title,

                x,

                labelY + 15
            );

            gc.setTextAlign(

                javafx.scene.text.TextAlignment
                    .LEFT
            );
        }
    }

    // =========================================
    // HARITA OLCEGI
    // =========================================

    private void drawScale(GraphicsContext gc) {

        double metersPerPixel =

            156543.03392

            * Math.cos(
                Math.toRadians(centerLatitude)
            )

            / Math.pow(2, zoom);

        double targetMeters =
            metersPerPixel * 100;

        double magnitude = Math.pow(

            10,

            Math.floor(
                Math.log10(targetMeters)
            )
        );

        double normalized =
            targetMeters / magnitude;

        double scaleMeters;

        if (normalized >= 5) {

            scaleMeters = 5 * magnitude;

        } else if (normalized >= 2) {

            scaleMeters = 2 * magnitude;

        } else {

            scaleMeters = magnitude;
        }

        double scalePixels =
            scaleMeters / metersPerPixel;

        double x = 15;

        double y = canvas.getHeight() - 25;

        String label;

        if (scaleMeters >= 1000) {

            label = String.format(

                java.util.Locale.US,

                "%.1f km",

                scaleMeters / 1000.0
            );

        } else {

            label = Math.round(scaleMeters)
                + " m";
        }

        gc.setFill(
            Color.web("#181d23", 0.85)
        );

        gc.fillRect(

            x - 7,

            y - 25,

            Math.max(scalePixels + 14, 75),

            38
        );

        gc.setStroke(Color.WHITE);

        gc.setLineWidth(2);

        gc.strokeLine(

            x,

            y,

            x + scalePixels,

            y
        );

        gc.strokeLine(

            x,

            y - 5,

            x,

            y + 3
        );

        gc.strokeLine(

            x + scalePixels,

            y - 5,

            x + scalePixels,

            y + 3
        );

        gc.setFill(Color.WHITE);

        gc.setFont(
            Font.font("Segoe UI", 10)
        );

        gc.fillText(

            label,

            x,

            y - 9
        );
    }

    // =========================================
    // OPENSTREETMAP ATIF BILGISI
    // =========================================

    private void drawAttribution(
            GraphicsContext gc) {

        String attribution =
            "© OpenStreetMap contributors";

        double width = 205;

        double height = 22;

        double x = Math.max(

            0,

            canvas.getWidth() - width
        );

        double y =
            canvas.getHeight() - height;

        gc.setFill(

            Color.web("#181d23", 0.85)
        );

        gc.fillRect(

            x,

            y,

            width,

            height
        );

        gc.setFill(Color.WHITE);

        gc.setFont(

            Font.font(
                "Segoe UI",
                10
            )
        );

        gc.setTextAlign(

            javafx.scene.text.TextAlignment
                .RIGHT
        );

        gc.fillText(

            attribution,

            canvas.getWidth() - 8,

            canvas.getHeight() - 7
        );

        gc.setTextAlign(

            javafx.scene.text.TextAlignment
                .LEFT
        );
    }
}
