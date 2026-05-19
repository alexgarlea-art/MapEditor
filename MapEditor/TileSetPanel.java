import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class TileSetPanel extends JPanel {

    private TileSet tileset;
    private int selectedTile = 0;

    public TileSetPanel(TileSet tileset) {
        this.tileset = tileset;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (tileset == null || tileset.getImage() == null) return;

                int col = e.getX() / tileset.getTileWidth();
                int row = e.getY() / tileset.getTileHeight();
                int index = row * tileset.getCols() + col;

                if (index >= 0 && index < tileset.getSize()) {
                    selectedTile = index;
                    repaint();
                }
            }
        });
    }

    /** Called after map.open() to sync the panel to the newly loaded TileSet. */
    public void updateTileSet(TileSet ts) {
        this.tileset = ts;
        this.selectedTile = 0;
        revalidate();
        repaint();
    }

    public int getSelectedTile() {
        return selectedTile;
    }

    /** Required so JScrollPane knows how large to make the scrollable area. */
    @Override
    public Dimension getPreferredSize() {
        if (tileset == null || tileset.getImage() == null) {
            return new Dimension(200, 200);
        }
        return new Dimension(
                tileset.getCols() * tileset.getTileWidth(),
                tileset.getRows() * tileset.getTileHeight()
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (tileset == null || tileset.getImage() == null) return;

        Graphics2D g2d = (Graphics2D) g;

        int tileW = tileset.getTileWidth();
        int tileH = tileset.getTileHeight();

        for (int i = 0; i < tileset.getSize(); i++) {

            int col = i % tileset.getCols();
            int row = i / tileset.getCols();

            Tile tile = tileset.getTile(i);
            Rectangle r = tile.getRect();

            int x = col * tileW;
            int y = row * tileH;

            g2d.drawImage(
                    tileset.getImage(),
                    x, y, x + tileW, y + tileH,
                    r.x, r.y, r.x + r.width, r.y + r.height,
                    null
            );

            // grid
            g2d.setColor(new Color(0, 0, 0, 80));
            g2d.drawRect(x, y, tileW, tileH);

            // highlight selected
            if (i == selectedTile) {
                g2d.setColor(Color.YELLOW);
                g2d.drawRect(x, y, tileW, tileH);
                g2d.drawRect(x + 1, y + 1, tileW - 2, tileH - 2);
            }
        }
    }
}
