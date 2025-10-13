package com.mycompany.poepart2;

import javax.swing.JOptionPane;
import java.util.*;
import java.io.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class Poepart2 {
    private static boolean exit = false;
    private static int totalMessages = 0;
    private static int messageCounter = 0;
   static final JSONArray messageStorage = new JSONArray();

    
    public static void main(String[] args) {
        // Login loop
        boolean loggedIn = false;
        while (!loggedIn) {
            loggedIn = login("", "");
        }
        while (!exit) {
            String[] options = {"Compose message", "View Saved Messages ", "Exit"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Select an option:",
                    "Yapper Message System",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            switch (choice) {
                case 0 -> sendMessage();
                case 1 -> showRecentlySentMessages();
                case 2 -> exit = true;
                default -> JOptionPane.showMessageDialog(null, "Invalid selection. Please try again.");
            }
        }

        JOptionPane.showMessageDialog(null, "Total Messages Sent: " + totalMessages);
        saveMessagesToJSON();
    }

    static boolean login(String administrator,String password){
        String User_name = JOptionPane.showInputDialog("Please Enter Username:");
         String pass_word = JOptionPane.showInputDialog("Please Enter password:");
         
    if ("administrator".equals(User_name) && "5678". equals(pass_word)) {
        return true;
       
    } else{ 
        JOptionPane.showInputDialog(null,"Login attempt failed,Please check credentials.");
        return false;
    } 
    }

    static void sendMessage() {
        long messageId = 10000000000L + new Random().nextInt(900000000);
        messageCounter++;

        String recipient = JOptionPane.showInputDialog("Enter recipient’s phone number (format: +CCXXXXXXXXX):");
        recipient = checkRecipient(recipient);
        if (recipient == null) return;

        String message = JOptionPane.showInputDialog("Type your message (maximum 250 characters):");
        if (message == null || message.length() > 250) {
            JOptionPane.showMessageDialog(null, "Your message must be less than 250 characters.");
            return;
        }

        String[] words = message.trim().split("\\s+");
        String hash = String.format("%02d:%d:%s%s",
                Long.valueOf(Long.toString(messageId).substring(0, 2)),
                messageCounter,
                words[0].toUpperCase(),
                words.length > 1 ? words[words.length - 1].toUpperCase() : ""
        );

        String[] actions = {"Send", "Cancel", "Save for Later"};
        int action = JOptionPane.showOptionDialog(
                null,
                "What would you like to do with this message?:",
                "Message Options",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                actions,
                actions[0]
        );

        if (action == 1) { // Cancel
            JOptionPane.showMessageDialog(null, "Message cancelled.");
            return;
        }

        JSONObject jsonMessage = new JSONObject();
        jsonMessage.put("MessageID", messageId);
        jsonMessage.put("MessageHash", hash);
        jsonMessage.put("Recipient", recipient);
        jsonMessage.put("Message", message);

        if (action == 2) { // Store
            messageStorage.add(jsonMessage);
            JOptionPane.showMessageDialog(null, "Message saved successfully.");
            return;
        }

        totalMessages++;
        JOptionPane.showMessageDialog(null,
                """
                Message Sent!
                Message ID: """ + messageId + "\n" +
                        "Message Hash: " + hash + "\n" +
                        "Recipient: " + recipient + "\n" +
                        "Message: " + message
        );
    }

    static void saveMessagesToJSON() {
        try (FileWriter file = new FileWriter("storedMessages.json")) {
            file.write(messageStorage.toJSONString());
            file.flush();
            System.out.println("Messages stored saved to storedMessages.json");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String checkRecipient(String recipient) {
        if (recipient == null || !recipient.matches("\\+\\d{9,12}")) {
            JOptionPane.showMessageDialog(null, "Number invalid. Must include international code and be ≤ 12 digits.");
            return null;
        }
        return recipient;
    }

    static void showRecentlySentMessages() {
        if (messageStorage.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Message is coming soon!");
            return;
        }

        StringBuilder output = new StringBuilder("Saved Messages:\n\n");
        for (Object obj : messageStorage) {
            JSONObject msg = (JSONObject) obj;
            output.append("ID: ").append(msg.get("MessageID")).append("\n")
                    .append("Recipient: ").append(msg.get("Recipient")).append("\n")
                    .append("Message: ").append(msg.get("Message")).append("\n")
                    .append("---\n");
        }

        JOptionPane.showMessageDialog(null, output.toString());
    }
}
