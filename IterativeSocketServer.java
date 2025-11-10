import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class IterativeSocketServer 
{
    public static void main(String[] args) 
    {
        if(args.length != 1)
        {
            System.out.println("Usage: java IterativeSocketServer <port>");
            return;
        }

        int port = Integer.parseInt(args[0]);
        long startTime = System.currentTimeMillis();

        try(ServerSocket serverSocket = new ServerSocket(port))
        {
            System.out.println("Server listening on port " + port + "...");

            while(true)
            {
                try(Socket clientSocket = serverSocket.accept();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                    PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true);)
                {
                    System.out.println("Client connected."); 

                    String command = reader.readLine();

                    switch(command.toLowerCase())
                    {
                        case "date and time":
                            String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                            writer.println("Current date and time: " + dateTime);
                            break;
                        case "uptime":
                            long uptime = (System.currentTimeMillis() - startTime);
                            writer.println("Time since last server boot up: " + uptime + " ms.");
                            break;
                        case "memory use":
                            Runtime runtime = Runtime.getRuntime();
                            long usedMem = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
                            writer.println("Memory used: " + usedMem + "MB");
                            break;
                        case "netstat":
                            writer.println(executeCommand("netstat -an"));
                            break;
                        case "current users":
                            writer.println(executeCommand("who"));
                            break;
                        case "running processes":
                            writer.println(executeCommand("ps -e"));
                            break;
                        default:
                            writer.println("Invalid command.");
                    }//end switch

                    System.out.println("Request completed. Waiting for next...");

                }
                catch(IOException | InterruptedException e)
                {
                    System.out.println("Error processing client request: " + e.getMessage());
                }
            }//end while
        }
        catch(IOException e)
        {
            System.out.println("Server error:" + e.getMessage());
        }

    }//end main

    private static String executeCommand(String command) throws IOException, InterruptedException
    {
        List<String> commandList = new ArrayList<>(Arrays.asList(command.split(" ")));

        ProcessBuilder pb = new ProcessBuilder(commandList);
        pb.redirectErrorStream(true);
        Process process = pb.start();

        StringBuilder output = new StringBuilder();

        try(BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream())))
        {
            String line;
            while((line = reader.readLine()) != null)
            {
                output.append(line).append("\n");
            }
        }//end try

        int exitCode = process.waitFor();
        if(exitCode != 0)
        {
            output.append("Process exited with code ").append(exitCode).append("\n");
        }

        String result = output.toString();

        return result.isEmpty() ? "No output" : result;
    }
}//end IterativeSocketServer
