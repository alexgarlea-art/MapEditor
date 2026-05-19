public class TileObject {
    private final int[][] tiles;
    private final int width, height;
    private final String name;

    public TileObject(int[][] tiles, String name) {
        this.tiles = tiles;
        this.height = tiles.length;
        this.width = tiles[0].length;
        this.name = name;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public String getName() { return name; }
    public int getTile(int r, int c) { return tiles[r][c]; }
}