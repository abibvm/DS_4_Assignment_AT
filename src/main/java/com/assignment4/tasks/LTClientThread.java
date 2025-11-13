package com.assignment4.tasks;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

// This Class handles the continuous listening for incoming messages from the server
public class LTClientThread implements Runnable {

  private final DatagramSocket clientSocket;
  private final LamportTimestamp lc;
  byte[] receiveData = new byte[1024];

  public LTClientThread(DatagramSocket clientSocket, LamportTimestamp lc) {
    this.clientSocket = clientSocket;
    this.lc = lc;
  }

  @Override
  public void run() {
    // TODO:
    // Write your code here to continuously listen for incoming messages from the server and display them.
    // Make use of the Datagram sockets and functions in Java https://docs.oracle.com/javase/8/docs/api/java/net/DatagramSocket.html

    try {
      while (true) {
        // Prepare buffer for receiving data
        byte[] receiveData = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);

        // Wait for a packet to arrive
        clientSocket.receive(receivePacket);

        // Convert packet data into a readable string
        String receivedMessage = new String(
                receivePacket.getData(),
                0,
                receivePacket.getLength()
        ).trim();

        // Split the message into its expected parts
        String[] parts = receivedMessage.split(":");
        if (parts.length < 3) {
          // Invalid message format, ignore and continue listening
          continue;
        }

        String messageBody = parts[0];
        int receivedTimestamp = Integer.parseInt(parts[1]);
        int senderId = Integer.parseInt(parts[2]);

        // Display received information
        System.out.println("Message received from server: " + messageBody);
        System.out.println("Timestamp: " + receivedTimestamp + ", Sender ID: " + senderId);

        // TODO:
        // Update the clock based on the timestamp received from the server.
        lc.updateClock(receivedTimestamp);

        System.out.println("Client " + senderId + ": " + messageBody + ":" + receivedTimestamp);
        System.out.println("Current clock: " + lc.getCurrentTimestamp());
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
