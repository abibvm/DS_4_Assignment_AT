package com.assignment4.tasks;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class VectorClientThread implements Runnable {

  private final DatagramSocket clientSocket;
  private final VectorClock vcl;
  private final int id;
  private final List<Message> buffer = new ArrayList<>(); // This buffer can be used for Task 2.2

  public VectorClientThread(DatagramSocket clientSocket, VectorClock vcl, int id) {
    this.clientSocket = clientSocket;
    this.vcl = vcl;
    this.id = id;
  }

  @Override
  public void run() {

    // TODO:
  /*
      Write your code here to continuously listen for incoming messages from the server
      You should first process the received message and then update the vector clock based on the received message (you can use .replaceAll("[\\[\\]]", "").split(",\\s*"); to split a received vector clock into its components)
      Then display the received message and its vector clock
  */

    try {
      while (true) {
        byte[] receiveData = new byte[1024]; // Create NEW buffer for each receive
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        clientSocket.receive(receivePacket);
        String receivedData = new String(receivePacket.getData(), 0, receivePacket.getLength());
        String[] parts = receivedData.split(":", 3);
        if (parts.length < 3) {
          continue;
        }
        String messageBody = parts[0];
        String vectorClockString = parts[1];
        int senderId = Integer.parseInt(parts[2]);
        String[] vectorClockParts = vectorClockString.replaceAll("[\\[\\]]", "").split(",\\s*");
        VectorClock senderClock = new VectorClock(vectorClockParts.length);
        for (int i = 0; i < vectorClockParts.length; i++) {
          senderClock.setVectorClock(i, Integer.parseInt(vectorClockParts[i]));
        }
        Message message = new Message(messageBody, senderClock, senderId);
        if (vcl.checkAcceptMessage(senderId, senderClock)) {
          vcl.updateClock(senderClock);
          displayMessage(message);
          checkBuffer();
        } else {
          buffer.add(message);
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void checkBuffer() {
    boolean delivered;
    do {
      delivered = false;
      Iterator<Message> iterator = buffer.iterator();
      while (iterator.hasNext()) {
        Message bufferedMessage = iterator.next();
        if (vcl.checkAcceptMessage(bufferedMessage.getSenderID(), bufferedMessage.getClock())) {
          vcl.updateClock(bufferedMessage.getClock());
          displayMessage(bufferedMessage);
          iterator.remove();
          delivered = true;
        }
      }
    } while (delivered);
  }



  // TODO:
/*
    This method should print out the message (e.g. Client 1: Hello World!: [1, 0, 0]) and update
    the vector clock without ticking on receive. Then it should display the the updated vector clock.
    Example: Initial clock [0,0,0], updated clock after message from Client 1: [1, 0, 0]
*/
  private void displayMessage(Message message) {
    System.out.println("Client " + message.getSenderID() + ": " + message.getMessage() + ": " + message.getClock().showClock());
    System.out.println("Current clock: " + vcl.showClock());
  }
}