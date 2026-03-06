import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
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
        } catch (IOException e) {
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

                System.out.println("Ready to receive files ...");
                FileOutputStream fileOutputStream =null;

                    while(true){
                        byte messageType=in.readByte();

                        int payloadLength=in.readInt();

                        byte[] payload= new byte[payloadLength];

                        if(payloadLength>0){
                            in.readFully(payload);
                        }

                        if(messageType == 1) { //Name of the file
                            String fileName= new String(payload,"UTF-8");
                            System.out.println("Receiving file: " + fileName);
                            fileOutputStream = new FileOutputStream("server_" + fileName);
                        }
                        else if(messageType == 2){//Data of the file
                            if(fileOutputStream != null){
                                fileOutputStream.write(payload);
                                System.out.println("Received chunk of " + payload.length + " bytes");
                            }
                        }
                        else{
                            System.out.println("End of file reached. File transfer complete");
                            if(fileOutputStream != null){
                                fileOutputStream.close();
                            }
                            break;
                        }
                    }
            }
            catch (IOException e){
                System.err.println("Client disconnected or error occurred");
            }
        }
    }