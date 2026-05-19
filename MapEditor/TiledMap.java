import java.awt.*;
import java.io.*;
import java.util.*;

public final class TiledMap {

    private java.util.List<int[][]> layers;
    private int cols;
    private int rows;
    private TileSet tileset;
    private int currentLayer = 0;

    public TiledMap(TileSet tileset, int cols, int rows) {
        this.tileset = tileset;
        this.cols = cols;
        this.rows = rows;

        layers = new ArrayList<>();
        addLayer(); // start with one layer
    }

    public void addLayer() {
        int[][] newLayer = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                newLayer[r][c] = 0;
            }
        }
        layers.add(newLayer);
    }

    public int getLayerCount() { return layers.size(); }

    public void setCurrentLayer(int layer) {
        if (layer >= 0 && layer < layers.size()) {
            currentLayer = layer;
        }
    }

    public int getCurrentLayer() { return currentLayer; }

    public int getCols()         { return cols; }
    public int getRows()         { return rows; }
    public TileSet getTileSet()  { return tileset; }

    public void setTile(int col, int row, int tileIndex) {
        if (col >= 0 && col < cols && row >= 0 && row < rows && currentLayer < layers.size()) {
            layers.get(currentLayer)[row][col] = tileIndex;
        }
    }

    public int getTile(int col, int row) {
        if (currentLayer < layers.size()) {
            return layers.get(currentLayer)[row][col];
        }
        return 0;
    }

    public void draw(Graphics2D g) {
        int tileW = tileset.getTileWidth();
        int tileH = tileset.getTileHeight();

        // Draw all layers from bottom to top
        for (int l = 0; l < layers.size(); l++) {
            int[][] layer = layers.get(l);
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int tileIndex = layer[r][c];
                    if (tileIndex != 0) { // assume 0 is transparent
                        Tile tile = tileset.getTile(tileIndex);
                        Rectangle rect = tile.getRect();

                        int x = c * tileW;
                        int y = r * tileH;

                        g.drawImage(
                                tileset.getImage(),
                                x, y, x + tileW, y + tileH,
                                rect.x, rect.y,
                                rect.x + rect.width,
                                rect.y + rect.height,
                                null
                        );
                    }
                }
            }
        }

        // draw grid
        g.setColor(new Color(0, 0, 0, 100));
        for (int x = 0; x <= cols * tileW; x += tileW) {
            g.drawLine(x, 0, x, rows * tileH);
        }
        for (int y = 0; y <= rows * tileH; y += tileH) {
            g.drawLine(0, y, cols * tileW, y);
        }
    }

    public void clear() {
        for (int[][] layer : layers) {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    layer[r][c] = 0;
                }
            }
        }
    }

    /** Throws RuntimeException so the caller (app.java) can show an error dialog. */
    public void save(String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            System.out.println("Salvando file in: " + new File(filename).getAbsolutePath());
            writer.println(tileset.getFileName() + "," + tileset.getTileWidth() + "," + tileset.getTileHeight());
            writer.println(rows + "," + cols + "," + layers.size());
            for (int l = 0; l < layers.size(); l++) {
                int[][] layer = layers.get(l);
                for (int r = 0; r < rows; r++) {
                    StringBuilder sb = new StringBuilder();
                    for (int c = 0; c < cols; c++) {
                        sb.append(layer[r][c]);
                        if (c < cols - 1) sb.append(",");
                    }
                    writer.println(sb.toString());
                }
            }
        } catch (FileNotFoundException fnfe) {
            throw new RuntimeException("File non disponibile: " + filename, fnfe);
        }
    }

    public void open(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            // line 1: tileset path, tileWidth, tileHeight
            String line = reader.readLine();
            String[] par = line.split(",");
            tileset = new TileSet(par[0],
                    Integer.parseInt(par[1]),
                    Integer.parseInt(par[2]));

            // line 2: rows, cols, layers
            line = reader.readLine();
            par = line.split(",");
            rows = Integer.parseInt(par[0]);
            cols = Integer.parseInt(par[1]);
            int numLayers = Integer.parseInt(par[2]);
            layers = new ArrayList<>();
            for (int l = 0; l < numLayers; l++) {
                int[][] layer = new int[rows][cols];
                for (int r = 0; r < rows; r++) {
                    line = reader.readLine();
                    par = line.split(",");
                    for (int c = 0; c < cols; c++) {
                        layer[r][c] = Integer.parseInt(par[c]);
                    }
                }
                layers.add(layer);
            }
        } catch (FileNotFoundException fnfe) {
            System.out.println("File non disponibile: " + filename);
        } catch (IOException ioe) {
            System.out.println(ioe.getMessage());
        }
    }
}
