package org.example.pattern.structural.Flyweight;

import java.awt.*;

public class TreeType {
  private String name;
  private Color color;
  private String otherTreeType;

  public TreeType(String name, Color color, String otherTreeType) {
    this.name = name;
    this.color = color;
    this.otherTreeType = otherTreeType;
  }

  public void draw(Graphics g, int x, int y) {
    g.setColor(Color.BLACK);
    g.fillRect(x - 1, y, 3, 5);
    g.setColor(color);
    g.fillOval(x - 5, y - 10, 10, 10);
  }
}
