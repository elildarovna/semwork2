package org.example;


import java.awt.*;

public class Player {
    private int x, y;
    private final int size = 20;
    private boolean hunter;

    public Player(int x, int y, boolean hunter) {
        this.x = x;
        this.y = y;
        this.hunter = hunter;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isHunter() { return hunter; }
    public void setHunter(boolean hunter) { this.hunter = hunter; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }

    public Rectangle getBounds() { return new Rectangle(x, y, size, size); }

    public void move(int dx, int dy, java.util.List<Barrier> barriers, int panelWidth, int panelHeight) {
        int newX = x + dx;
        int newY = y + dy;

        Rectangle newBounds = new Rectangle(newX, newY, size, size);
        for (Barrier b : barriers) {
            if (b.getBounds().intersects(newBounds)) return; // нельзя пройти через барьер
        }

        if (newX >= 0 && newX + size <= panelWidth && newY >= 0 && newY + size <= panelHeight) {
            x = newX;
            y = newY;
        }
    }

    public void draw(Graphics g) {
        g.setColor(hunter ? Color.GREEN : Color.RED);
        g.fillOval(x, y, size, size);
    }
}


