package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.List;


public class RadarPanel extends JPanel {
    private Player me;
    private Player other;
    private List<Barrier> barriers;
    private double distanceToOther = -1;
    private boolean gameStopped;

    public RadarPanel(Player me, Player other, List<Barrier> barriers) {
        this.me = me;
        this.other = other;
        this.barriers = barriers;
    }

    public void setDistanceToOther(double d) { this.distanceToOther = d; }
    public void setGameStopped(boolean stopped) { this.gameStopped = stopped; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.DARK_GRAY.darker());
        g.fillRect(0,0,getWidth(),getHeight());

        g.setColor(Color.GRAY);
        for(int i=0;i<getWidth();i+=50) g.drawLine(i,0,i,getHeight());
        for(int i=0;i<getHeight();i+=50) g.drawLine(0,i,getWidth(),i);

        for (Barrier b : barriers) b.draw(g);

        me.draw(g);
        other.draw(g);


        g.setColor(Color.WHITE);
        g.drawString((me.isHunter() ? "Hunter" : "Hider"), 10, 15);
        if(me.isHunter() && distanceToOther >= 0)
            g.drawString("Distance to player: "+(int)distanceToOther,10,30);

        if(gameStopped){
            g.setColor(Color.RED);
            g.setFont(new Font("Arial",Font.BOLD,20));
            g.drawString("Player caught!", getWidth()/2-80,getHeight()/2);
        }
    }
}




