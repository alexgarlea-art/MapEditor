import java.awt.event.*;
import java.io.File;
import java.util.*;
import javax.swing.*;

public class app {

    private final static int FPS = 1000 / 30;

    private static List<TileObject> objects = new ArrayList<>();
    private static TileObject currentObject = null;

    public static void main(String[] args) {

        TileSet tileset = new TileSet(
                "assets/tiledImage.png",
                48,
                48
        );

        TiledMap map = new TiledMap(tileset, 100, 100);

        TileSetPanel tilesetPanel = new TileSetPanel(tileset);

        GamePanel mapPanel = new GamePanel(map, tilesetPanel);

        JFrame frame = new JFrame("Tile Editor");

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JMenuBar menuBar = new JMenuBar();
        frame.setJMenuBar(menuBar);

        JMenu mnuFile = new JMenu("File");
        menuBar.add(mnuFile);

        JMenuItem mnuItem;

        mnuItem = new JMenuItem("Load");
        mnuItem.addActionListener((ActionEvent e) -> {
            JFileChooser dialog = new JFileChooser();
            int result = dialog.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                String path = dialog.getSelectedFile().getAbsolutePath();
                map.open(path);
                
                // Sync the tileset panel to the newly loaded tileset
                tilesetPanel.updateTileSet(map.getTileSet());
                
                // Recalculate map panel preferred size for the new map dimensions
                mapPanel.setScale(mapPanel.getScale());
                mapPanel.revalidate();
                mapPanel.repaint();
            }
        });
        mnuFile.add(mnuItem);

        mnuItem = new JMenuItem("Save");
        mnuItem.addActionListener((ActionEvent e) -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Specifica dove salvare il file");
            
            int userSelection = fileChooser.showSaveDialog(frame);
            
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                
                // Ensure the file has a .txt extension (add only if missing)
                String filePath = fileToSave.getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".txt")) {
                    filePath = filePath + ".txt";
                }
                
                // Delegate all writing to map.save()
                try {
                    map.save(filePath);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Errore durante il salvataggio: " + ex.getMessage());
                }
            }
        });
        mnuFile.add(mnuItem);

        // Layer menu
        JMenu mnuLayer = new JMenu("Layer");
        menuBar.add(mnuLayer);

        // Add layer
        mnuItem = new JMenuItem("Add Layer");
        mnuItem.addActionListener(e -> {
            map.addLayer();
            mapPanel.repaint();
        });
        mnuLayer.add(mnuItem);

        // Select layer submenu
        JMenu mnuSelectLayer = new JMenu("Select Layer");
        mnuLayer.add(mnuSelectLayer);

        // We'll add items dynamically, but for now, assume up to 10 layers
        for (int i = 0; i < 10; i++) {
            final int layerIndex = i;
            mnuItem = new JMenuItem("Layer " + (i + 1));
            mnuItem.addActionListener(e -> {
                map.setCurrentLayer(layerIndex);
                mapPanel.repaint();
            });
            mnuSelectLayer.add(mnuItem);
        }

        // Object menu
        JMenu mnuObject = new JMenu("Object");
        menuBar.add(mnuObject);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(tilesetPanel),
                new JScrollPane(mapPanel)
        );

        splitPane.setDividerLocation(300);

        frame.add(splitPane);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        mapPanel.addMouseWheelListener(e -> {
            if (e.isControlDown()) {
                int notches = e.getWheelRotation();
                float scale = mapPanel.getScale();

                if (notches < 0) {
                    scale *= 1.1f;
                } else {
                    scale /= 1.1f;
                }

                scale = Math.max(0.5f, Math.min(3.0f, scale));
                mapPanel.setScale(scale);
                mapPanel.revalidate();
                mapPanel.repaint();
            }
        });

        while (true) {
            try {
                frame.repaint();
                Thread.sleep(FPS);
            } catch (InterruptedException e) {
            }
        }
    }

    /*private static void updateSelectObjectMenu(JMenu menu, GamePanel mapPanel) {
        menu.removeAll();
        for (TileObject obj : objects) {
            JMenuItem item = new JMenuItem(obj.getName());
            item.addActionListener(e -> {
                currentObject = obj;
                mapPanel.setCurrentObject(obj);
                mapPanel.setPlacingObject(true);
            });
            menu.add(item);
        }
    }*/
}
