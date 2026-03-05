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
            try (DataInputStream in = new DataInputStream(socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(socket.getOutputStream())){

                System.out.println("Trying to receive the TLV packets...");

                    while(true){
                        byte messageType=in.readByte();

                        int payloadLength=in.readInt();

                        byte[] payload= new byte[payloadLength];
                        in.readFully(payload);

                        if(payloadLength > (1024 * 1024)) //1MB max
                        {
                            System.err.println("Payload is too large, closing connection");
                            break;
                        }

                        if (messageType == 1){  //Text Message
                            String textMessage= new String(payload,"UTF-8");
                            System.out.println("Received text package: " + textMessage);

                            out.writeUTF("Server received the message of length: " + payloadLength);
                        }

                        else if(messageType == 2){
                            System.out.println("System received the quiting package, closing connection");
                            break;
                        }
                        else{
                            System.out.println("Unknown package type: " + messageType);
                        }
                    }
            }
            catch (IOException e){
                System.err.println("Client disconnected or error occurred");
            }
        }
    }