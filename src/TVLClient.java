import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.io.FileInputStream;

public class TVLClient {
    public static void main(String[] args){
        int port = 8080;
        String serverAddress="127.0.0.1";

        File fileToSend = new File("Data Structures & Algorithms.pdf");

        long totalFileSize=fileToSend.length();
        long totalBytesSent=0;

        if(!fileToSend.exists()){
            System.err.println("File does not exist. Please create the file " + fileToSend.getName());
            return;
        }
         try (Socket socket = new Socket(serverAddress,port);
              FileInputStream in = new FileInputStream(fileToSend);
              DataOutputStream out = new DataOutputStream(socket.getOutputStream()))
         {
             System.out.println("Connected to the server, starting the transfer...");
             System.out.println("Uploading " + fileToSend.getName() + " (" + totalFileSize + " bytes)");

             //1.File name
             byte[] fileNameBytes = fileToSend.getName().getBytes("UTF-8");
             out.writeByte(1);
             out.writeInt(fileNameBytes.length);
             out.write(fileNameBytes);

             //2.Chunks of data
             byte[] buffer = new byte[4096];//4KB chunk size
             int bytesRead;
             while((bytesRead = in.read(buffer)) != -1){
                 out.writeByte(2);
                 out.writeInt(bytesRead);
                 out.write(buffer,0,bytesRead);

                 totalBytesSent+=bytesRead;

                 int percentage = (int)(((double) totalBytesSent / totalFileSize) * 100);

                 int barWidth=50;
                 int progressFilled = (int)(((double) totalBytesSent / totalFileSize) * barWidth);

                 StringBuilder bar = new StringBuilder("\r[");//snap back to the beginning when using print(), not println()
                 for(int i=0; i<barWidth;i++){
                     if(i<progressFilled){
                         bar.append("=");
                     }
                     else if(i == progressFilled){
                         bar.append(">");
                     }
                     else{
                         bar.append("_");
                     }
                 }
                 bar.append("] ").append(percentage).append("%");

                 System.out.print(bar.toString()); // print the bar on a single line
             }
             System.out.println();//jump to next line

             //3.End of file
             out.writeByte(3);
             out.writeInt(0);

            System.out.println("File transfer complete");

         }
         catch(IOException e){
            System.out.println("Client error: " + e.getMessage());
         }
    }
}
