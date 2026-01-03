package org.example;

import javax.swing.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.List;
import java.util.Random;



import javax.swing.Timer;
import java.awt.*;

import java.util.*;



public class Client extends JFrame {
    private Player me, other;
    private List<Barrier> barriers;
    private RadarPanel radarPanel;

    private DataOutputStream out;
    private DataInputStream in;
    private JTextArea chatArea;
    private JTextField chatInput;
    private boolean gameStopped = false;

    public Client() {
        setTitle("Radar Hide and Seek");
        setSize(700,600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());


        me = new Player(0,0,false);
        other = new Player(50,50,false);

        // барьеры
        barriers = new ArrayList<>();
        barriers.add(new Barrier(200,150,100,20, Color.LIGHT_GRAY));
        barriers.add(new Barrier(400,300,150,20, Color.LIGHT_GRAY));
        barriers.add(new Barrier(100,400,20,100, Color.LIGHT_GRAY));

        radarPanel = new RadarPanel(me, other, barriers);
        add(radarPanel, BorderLayout.CENTER);

        JPanel chatPanel = new JPanel(new BorderLayout());
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatInput = new JTextField();
        chatPanel.add(new JScrollPane(chatArea), BorderLayout.CENTER);
        chatPanel.add(chatInput, BorderLayout.SOUTH);
        chatPanel.setPreferredSize(new Dimension(200,600));
        add(chatPanel, BorderLayout.EAST);

        JButton restartButton = new JButton("Restart");
        add(restartButton, BorderLayout.SOUTH);

        setVisible(true);

        connectToServer();

        setupKeyBindings();
        chatInput.addActionListener(e -> {
            String msg = chatInput.getText();
            if(!msg.isEmpty()){ sendChat(msg); chatInput.setText(""); }
        });
        restartButton.addActionListener(e -> sendRestart());

        Timer timer = new Timer(30,e->radarPanel.repaint());
        timer.start();
    }

    private void connectToServer() {
        try {
            Socket socket = new Socket("localhost",12345);
            out = new DataOutputStream(socket.getOutputStream());
            in = new DataInputStream(socket.getInputStream());

            int clientId = in.readInt();
            boolean mustChooseRole = in.readBoolean();
            if(mustChooseRole){
                int choice = JOptionPane.showConfirmDialog(this,
                        "Хотите быть Hunter (Да) или Hider (Нет)?",
                        "Выбор роли", JOptionPane.YES_NO_OPTION);
                me.setHunter(choice == JOptionPane.YES_OPTION);
                out.writeBoolean(me.isHunter());
                out.flush();
            }
            me.setHunter(in.readBoolean());

            Random rand = new Random();
            me.setPosition(rand.nextInt(600), rand.nextInt(400));

            new Thread(() -> {
                try {
                    while(true){
                        String type = in.readUTF();
                        switch(type){
                            case "UPDATE" -> {
                                int x = in.readInt();
                                int y = in.readInt();
                                double d = in.readDouble();
                                other.setPosition(x,y);
                                radarPanel.setDistanceToOther(d);
                            }
                            case "CHAT" -> chatArea.append(in.readUTF()+"\n");
                            case "CAUGHT" -> {
                                gameStopped = true;
                                radarPanel.setGameStopped(true);
                                JOptionPane.showMessageDialog(this,"Игрок пойман!");
                            }
                            case "RESTART" -> {
                                int x = in.readInt();
                                int y = in.readInt();
                                boolean hunter = in.readBoolean();
                                me.setPosition(x,y);
                                me.setHunter(hunter);
                                gameStopped = false;
                                radarPanel.setGameStopped(false);
                            }
                        }
                        radarPanel.repaint();
                    }
                } catch(IOException e){ e.printStackTrace(); }
            }).start();
        } catch(IOException e){ e.printStackTrace(); }
    }

    private void setupKeyBindings() {
        int condition = JComponent.WHEN_IN_FOCUSED_WINDOW;
        radarPanel.getInputMap(condition).put(KeyStroke.getKeyStroke("W"),"up");
        radarPanel.getActionMap().put("up",new AbstractAction() {
            public void actionPerformed(ActionEvent e){ movePlayer(0,-5); }
        });
        radarPanel.getInputMap(condition).put(KeyStroke.getKeyStroke("S"),"down");
        radarPanel.getActionMap().put("down",new AbstractAction() {
            public void actionPerformed(ActionEvent e){ movePlayer(0,5); }
        });
        radarPanel.getInputMap(condition).put(KeyStroke.getKeyStroke("A"),"left");
        radarPanel.getActionMap().put("left",new AbstractAction() {
            public void actionPerformed(ActionEvent e){ movePlayer(-5,0); }
        });
        radarPanel.getInputMap(condition).put(KeyStroke.getKeyStroke("D"),"right");
        radarPanel.getActionMap().put("right",new AbstractAction() {
            public void actionPerformed(ActionEvent e){ movePlayer(5,0); }
        });
    }

    private void movePlayer(int dx,int dy){
        if(gameStopped) return;
        me.move(dx,dy,barriers,radarPanel.getWidth(),radarPanel.getHeight());
        sendMove();
    }

    private void sendMove(){
        try{ out.writeUTF("MOVE"); out.writeInt(me.getX()); out.writeInt(me.getY()); out.flush(); }
        catch(IOException ignored){}
    }

    private void sendChat(String msg){
        try{ out.writeUTF("CHAT"); out.writeUTF((me.isHunter()?"Hunter":"Hider")+": "+msg); out.flush(); }
        catch(IOException ignored){}
    }

    private void sendRestart(){
        try{ out.writeUTF("RESTART"); out.flush(); }
        catch(IOException ignored){}
    }

    public static void main(String[] args){ SwingUtilities.invokeLater(Client::new); }
}




