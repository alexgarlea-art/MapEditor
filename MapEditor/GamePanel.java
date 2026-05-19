import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.*;

public final class GamePanel extends JPanel {

    private final TiledMap map;
    private final TileSetPanel tilesetPanel;
    private float scale = 1.0f;
    private boolean placingObject = false;
    private TileObject currentObject = null;

    public float getScale() { return scale; }

    public void setPlacingObject(boolean placing) {
        placingObject = placing;
    }

    public void setCurrentObject(TileObject obj) {
        currentObject = obj;
    }

    /** Recalculates the preferred size based on current map dimensions and scale. */
    public void setScale(float s) {
        scale = s;
        int w = (int)(map.getCols() * map.getTileSet().getTileWidth() * scale);
        int h = (int)(map.getRows() * map.getTileSet().getTileHeight() * scale);
        setPreferredSize(new Dimension(w, h));
    }

    private boolean dragging = false;
    private Point lastMouse;

    public GamePanel(TiledMap map, TileSetPanel tilesetPanel) {
        this.map = map;
        this.tilesetPanel = tilesetPanel;

        // Set initial preferred size so the JScrollPane has the right scrollable area
        setScale(1.0f);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isMiddleMouseButton(e)) {
                    gestisciClick(e);
                }
                if (SwingUtilities.isMiddleMouseButton(e)) {
                    dragging = true;
                    lastMouse = e.getPoint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isMiddleMouseButton(e)) {
                    dragging = false;
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragging) {
                    JViewport viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, GamePanel.this);
                    if (viewport != null) {
                        Point current = e.getPoint();
                        int dx = lastMouse.x - current.x;
                        int dy = lastMouse.y - current.y;

                        Point viewPos = viewport.getViewPosition();
                        viewPos.x = Math.max(0, viewPos.x + dx);
                        viewPos.y = Math.max(0, viewPos.y + dy);

                        Dimension viewSize = viewport.getViewSize();
                        Dimension extentSize = viewport.getExtentSize();
                        viewPos.x = Math.min(viewPos.x, Math.max(0, viewSize.width - extentSize.width));
                        viewPos.y = Math.min(viewPos.y, Math.max(0, viewSize.height - extentSize.height));

                        viewport.setViewPosition(viewPos);
                        lastMouse = e.getPoint();
                    }
                } else if (!SwingUtilities.isMiddleMouseButton(e)) {
                    gestisciClick(e);
                }
            }
        });
    }

    private void gestisciClick(MouseEvent e) {
        double mouseX = e.getX() / scale;
        double mouseY = e.getY() / scale;

        int col = (int)(mouseX / map.getTileSet().getTileWidth());
        int row = (int)(mouseY / map.getTileSet().getTileHeight());

        if (col >= 0 && col < map.getCols() && row >= 0 && row < map.getRows()) {
            if (placingObject && currentObject != null) {
                // Place object starting from bottom left
                for (int r = 0; r < currentObject.getHeight(); r++) {
                    for (int c = 0; c < currentObject.getWidth(); c++) {
                        int tile = currentObject.getTile(r, c);
                        if (tile != 0) {
                            map.setTile(col + c, row + r, tile);
                        }
                    }
                }
                placingObject = false; // place once
            } else if (SwingUtilities.isLeftMouseButton(e)) {
                map.setTile(col, row, tilesetPanel.getSelectedTile());
            } else if (SwingUtilities.isRightMouseButton(e)) {
                map.setTile(col, row, 0);
            }
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.scale(scale, scale);
        map.draw(g2d);
    }
}
