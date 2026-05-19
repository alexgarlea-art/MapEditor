import java.awt.*;

public class Tile{
  private TileType type;
  private final Rectangle rect;


  public Tile(int x, int y, int width, int height){
    this.rect = new Rectangle(x, y, width, height);
    this.type = TileType.NONE;
  }


  public TileType getTileType(){
    return type;
  }


  public Rectangle getRect(){
    return rect;
  }


  public void setType(TileType value){
    this.type = value;
  }
}