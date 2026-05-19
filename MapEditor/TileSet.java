import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class TileSet {

    private BufferedImage image;
    private Tile[] tiles;

    private int tileWidth;
    private int tileHeight;
    private String filename;

    private int cols;
    private int rows;

    public TileSet(String filename, int tileWidth, int tileHeight) {
        this.tileWidth  = tileWidth;
        this.tileHeight = tileHeight;
        this.filename   = filename;

        try {
            System.out.println("Carico file: " + filename);
            System.out.println("Path assoluto: " + new File(filename).getAbsolutePath());
            image = ImageIO.read(new File(filename));

            if (image == null) {
                throw new Exception("ImageIO.read returned null for: " + filename);
            }

            cols = image.getWidth()  / tileWidth;
            rows = image.getHeight() / tileHeight;

            tiles = new Tile[cols * rows];

            int index = 0;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    tiles[index++] = new Tile(
                            c * tileWidth,
                            r * tileHeight,
                            tileWidth,
                            tileHeight
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Errore nel caricamento del tileset: " + filename);
            // Provide a fallback image and tileset
            image = new BufferedImage(tileWidth, tileHeight, BufferedImage.TYPE_INT_RGB);
            cols  = 1;
            rows  = 1;
            tiles = new Tile[]{ new Tile(0, 0, tileWidth, tileHeight) };
        }
    }

    public BufferedImage getImage() { return image; }

    /** Returns the tile at the given index, clamping to valid range to avoid IOOBE. */
    public Tile getTile(int index) {
        if (tiles == null || tiles.length == 0) {
            return new Tile(0, 0, tileWidth, tileHeight);
        }
        if (index < 0 || index >= tiles.length) {
            return tiles[0];
        }
        return tiles[index];
    }

    public int getSize()        { return tiles == null ? 0 : tiles.length; }
    public int getTileWidth()   { return tileWidth; }
    public int getTileHeight()  { return tileHeight; }
    public int getCols()        { return cols; }
    public int getRows()        { return rows; }
    public String getFileName() { return filename; }
}
