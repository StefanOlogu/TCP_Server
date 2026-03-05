import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TVLClient {
    public static void main(String[] args){
        int port = 8080;
        String serverAddress="localhost";
         try (Socket socket = new Socket(serverAddress,port);
              DataInputStream in = new DataInputStream(socket.getInputStream());
              DataOutputStream out = new DataOutputStream(socket.getOutputStream()))
         {
             System.out.println("Connected to the server, waiting for packets");

             //1.Text message
             String textMessage= "This is a packed message";
             byte[] messageBytes= textMessage.getBytes("UTF-8");

             out.writeByte(1);

             out.writeInt(messageBytes.length);

             out.write(messageBytes);

             System.out.println("Sent packet 1. Waiting for acknowledgment...");

             String serverResponse = in.readUTF();
             System.out.println("Server replied: " + serverResponse);

             //2.Quit packet
             out.writeByte(2);

             out.writeInt(0);

             System.out.println("Sent packet 2. Quitting...");

         }
         catch(IOException e){
            System.out.println("Client error: " + e.getMessage());
         }
    }
}
