import java.io.*;
import java.net.*;
import java.util.*;

/**
 * Client class
 * Creates multiple threads
 */
public class MultiClient 
{
    public static void main(String[] args) 
    {
        // Declare variables
        Scanner scn = new Scanner(System.in);
        String serverIP;

        // Query for IP
        System.out.println("Enter Server IP: ");
        serverIP = scn.nextLine();

        // Query for port
        System.out.println("Enter port number: ");
        int port = Integer.parseInt(scn.nextLine());

        while (true) 
        {
            int option = 0;
            int numClients = 0;
            
            // give options
            System.out.println("\nSelect a command 1-7:");
            System.out.print("1. Date & Time\n" +
                    "2. Uptime\n" +
                    "3. Memory Use\n" +
                    "4. Netstat\n" +
                    "5. Current Users\n" +
                    "6. Running Processes\n" +
                    "7. Quit\n");

            option = Integer.parseInt(scn.nextLine());

            while (!(option >= 1 && option <= 7)) 
            {
                System.out.println("Select a valid option 1-7: ");
                option = Integer.parseInt(scn.nextLine());
            }

            if (option == 7)
                break;

            String command = switch (option) 
            {
                case 1 -> "Date and Time";
                case 2 -> "Uptime";
                case 3 -> "Memory Use";
                case 4 -> "Netstat";
                case 5 -> "Current Users";
                case 6 -> "Running Processes";
                default -> "Invalid";
            };

            List<Integer> timesList = Arrays.asList(1, 5, 10, 15, 20, 25);

            // Query number of clients to run
            while (!timesList.contains(numClients)) 
            {
                System.out.println("\nEnter number of client requests (1, 5, 10, 15, 20, 25): ");
                numClients = Integer.parseInt(scn.nextLine());
            }

            List<Thread> threads = new ArrayList<>();
            List<Long> times = Collections.synchronizedList(new ArrayList<>());

            for (int i = 0; i < numClients; i++) 
            {
                Thread t = new Thread(() -> 
                {
                    try 
                    {
                        long start = System.nanoTime();
                        Socket socket = new Socket(serverIP, port);
                        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                        out.println(command);
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = in.readLine()) != null) 
                        {
                            response.append(line).append("\n");
                        }

                        long end = System.nanoTime();
                        long elapsed = (end - start) / 1000000; // milliseconds
                        times.add(elapsed);

                        System.out.println("\nClient response (" + elapsed + " ms):\n" + response);
                        socket.close();
                    } 
                    catch (IOException e) 
                    {
                        System.err.println("Client error: " + e.getMessage());
                    }
                });

                threads.add(t);
                t.start();
            }//end for

            // Wait for all threads
            for (Thread t : threads) 
            {
                try 
                {
                    t.join();
                } 
                catch (InterruptedException e) 
                {
                    e.printStackTrace();
                }
            }//end for

            // Calculate stats
            long total = times.stream().mapToLong(Long::longValue).sum();
            double avg = (double) total / times.size();
            System.out.println("\n--- Performance Summary ---");
            System.out.println("Total Turn-around Time: " + total + " ms");
            System.out.println("Average Turn-around Time: " + String.format("%.2f", avg) + " ms");

        } // end while

        System.out.println("\nProgram exiting...");
        scn.close();

    }// end main

}// end MultiClient