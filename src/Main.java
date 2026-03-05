import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    public static void main(String[] args) {
        int port = 8080;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port :" + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected from: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket);
                new Thread(handler).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

    class ClientHandler implements Runnable{
        private Socket socket;

        public ClientHandler(Socket socket){
            this.socket=socket;
        }

        public void run(){
            try{
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(),true);

                writer.println("Welcome to the server! Type 'quit' to exit");

                String clientMessage;
                while((clientMessage = reader.readLine()) != null){
                    System.out.println("Client says: " + clientMessage);

                    if(clientMessage.equalsIgnoreCase("quit")){
                        writer.println("Goodbye");
                        break;
                    }
                    writer.println("Server echoes: " + clientMessage);
                }

                System.out.println("Served closed");
                socket.close();
            }
            catch (IOException e){
                System.err.println("Error handling exception: " + e.getMessage());
            }
        }
    }