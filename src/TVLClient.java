import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.io.FileInputStream;
import java.util.Scanner;

public class TVLClient {
    public static void main(String[] args){
        int port = 8080;
        String serverAddress="127.0.0.1";

        //File fileToSend = new File("Data Structures & Algorithms.pdf");

        //long totalFileSize=fileToSend.length();
        //long totalBytesSent=0;

         try (Socket socket = new Socket(serverAddress,port);
              DataOutputStream out = new DataOutputStream(socket.getOutputStream());
              Scanner scanner = new Scanner(System.in))
         {
             System.out.println("Connected to the server!");
             System.out.println("Available commands:");
             System.out.println("   SEND <filename> (e.g. SEND main.txt)");
             System.out.println("   QUIT");

             while(true){
                 String userInput=scanner.nextLine().trim();

                 if(userInput.equalsIgnoreCase("QUIT")){
                     out.writeByte(4);
                     out.writeInt(0);
                     System.out.println("Disconnecting from the server...");
                     break;
                 }
                 else if(userInput.startsWith("SEND ")){
                        String fileName = userInput.substring(5).trim();
                        sendFile(fileName,out);
                 }
                 else{
                     System.out.println("Unknown command. Please enter a valid command");
                 }
             }
         }
         catch(IOException e){
            System.out.println("Client error: " + e.getMessage());
         }
    }

    private static void sendFile(String fileName,DataOutputStream out){
        File fileToSend = new File(fileName);

        if(!fileToSend.exists()){
            System.err.println("Error: The file " + fileName + " does not exist in this directory");
            return;
        }

        long totalFileSize=fileToSend.length();
        long totalBytesSent=0;

        try(FileInputStream in = new FileInputStream(fileToSend)){
            System.out.println("Uploading file: " + fileToSend.getName() + "(" + totalFileSize + ")");

            // 1. File metadata
            byte[] fileNameBytes = fileToSend.getName().getBytes("UTF-8");
            out.writeByte(1);
            out.writeInt(fileNameBytes.length);
            out.write(fileNameBytes);

            // 2. Chunks of data with Progress Bar
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.writeByte(2);
                out.writeInt(bytesRead);
                out.write(buffer, 0, bytesRead);

                totalBytesSent += bytesRead;
                int percentage = (int) (((double) totalBytesSent / totalFileSize) * 100);
                int barWidth = 50;
                int progressFilled = (int) (((double) totalBytesSent / totalFileSize) * barWidth);

                StringBuilder bar = new StringBuilder("\r[");
                for (int i = 0; i < barWidth; i++) {
                    if (i < progressFilled) bar.append("=");
                    else if (i == progressFilled) bar.append(">");
                    else bar.append("_");
                }
                bar.append("] ").append(percentage).append("%");
                System.out.print(bar.toString());
            }
            System.out.println(); // Jump to next line after progress bar

            // 3. End of file
            out.writeByte(3);
            out.writeInt(0);

            System.out.println("File transfer complete!");
        }
        catch(IOException e){
            System.err.println("Error reading file: " + e.getMessage());
        }
    }
}
