package org.example;



import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;



public class Server {
    private static final int PORT = 12345;
    private static Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();
    private static int clientIdCounter = 1;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server started on port " + PORT);

        while (true) {
            Socket socket = serverSocket.accept();
            int clientId = clientIdCounter++;
            ClientHandler handler = new ClientHandler(socket, clientId);
            clients.put(clientId, handler);
            new Thread(handler).start();
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private int id;
        private DataInputStream in;
        private DataOutputStream out;
        private int x, y;
        private boolean isHunter = false;

        public ClientHandler(Socket socket, int id) throws IOException {
            this.socket = socket;
            this.id = id;
            this.in = new DataInputStream(socket.getInputStream());
            this.out = new DataOutputStream(socket.getOutputStream());

            Random rand = new Random();
            this.x = rand.nextInt(600);
            this.y = rand.nextInt(400);
        }

        public void run() {
            try {
                out.writeInt(id);


                boolean mustChooseRole = (clients.size() == 1);
                out.writeBoolean(mustChooseRole);
                if (mustChooseRole) {
                    isHunter = in.readBoolean();
                } else {
                    isHunter = false;
                }
                out.writeBoolean(isHunter);

                while (true) {
                    String type = in.readUTF();
                    switch (type) {
                        case "MOVE" -> {
                            x = in.readInt();
                            y = in.readInt();
                            broadcastPositions();
                        }
                        case "CHAT" -> {
                            String msg = in.readUTF();
                            broadcastChat(msg);
                        }
                        case "RESTART" -> {
                            Random rand = new Random();
                            for (ClientHandler c : clients.values()) {
                                c.x = rand.nextInt(600);
                                c.y = rand.nextInt(400);
                            }
                            assignRoles();
                            broadcastRestart();
                            broadcastPositions();
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Client " + id + " disconnected");
                clients.remove(id);
            }
        }

        private void assignRoles() throws IOException {
            boolean first = true;
            for (ClientHandler c : clients.values()) {
                c.isHunter = first;
                first = false;
            }
        }

        private void broadcastPositions() throws IOException {
            for (ClientHandler client : clients.values()) {
                for (ClientHandler other : clients.values()) {
                    if (client.id != other.id) {
                        double distance = Math.hypot(client.x - other.x, client.y - other.y);
                        client.out.writeUTF("UPDATE");
                        client.out.writeInt(client.x);
                        client.out.writeInt(client.y);
                        client.out.writeDouble(distance);

                        if (distance <= 5 && client.isHunter) {
                            client.out.writeUTF("CAUGHT");
                            other.out.writeUTF("CAUGHT");
                        }
                        client.out.flush();
                    }
                }
            }
        }

        private void broadcastChat(String msg) throws IOException {
            for (ClientHandler client : clients.values()) {
                client.out.writeUTF("CHAT");
                client.out.writeUTF(msg);
                client.out.flush();
            }
        }

        private void broadcastRestart() throws IOException {
            for (ClientHandler client : clients.values()) {
                client.out.writeUTF("RESTART");
                client.out.writeInt(client.x);
                client.out.writeInt(client.y);
                client.out.writeBoolean(client.isHunter);
                client.out.flush();
            }
        }
    }
}










