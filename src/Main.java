import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Main{
    public static void main(String[] args){
        int port = 8080;

        try(ServerSocket serverSocket = new ServerSocket(port)){
            System.out.println("Server listening on port :" + port);

            while(true){
                Socket clientSocket= serverSocket.accept();
                System.out.println("New client connected from " + clientSocket.getInetAddress());

                InputStream input = clientSocket.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(input));

                OutputStream output = clientSocket.getOutputStream();
                PrintWriter writer = new PrintWriter(output,true);

                String clientMessage= reader.readLine();
                System.out.println("Client transmits the message :" + clientMessage);

                writer.println("Server received the message: " + clientMessage);

                clientSocket.close();
            }
        }
        catch(Exception e){
            System.err.println("Server exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}