/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.chatapp;

/**
 *
 * @author mushw
 */

import org.json.JSONObject;
import java.util.*;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;


public class Message {
    
    private static int totalMessagesSent = 0;
    private static int messageCounter = 0;
    private static final List<Message> sentMessages = new ArrayList<>();
    private static final Map<String, Message> storedMessages = new HashMap<>();
    private static final List<Message> disregardedMessages = new ArrayList<>();
    private static final Map<String, String> messageHashes = new HashMap<>();
    private static final List<String> messageIDs = new ArrayList<>();

    public static void resetForTesting() {
        totalMessagesSent = 0;
        messageCounter = 0;
        sentMessages.clear();
        storedMessages.clear();
        disregardedMessages.clear();
        messageIDs.clear();
        messageHashes.clear();
    }
 
    public final String messageID;
    public final String messageHash;
    private final String recipient;
    private final String content;
    private boolean isSent;
    private boolean isStored;
    private final int numMessagesSent;
 
    public Message(String recipient, String content){
        this.messageID = generateMessageID();
        this.content = content;
        this.messageHash = createMessageHash();
        this.isSent = false;
        this.isStored = false;
        this.recipient = recipient;
        this.numMessagesSent = ++messageCounter;
 }
   
    //Method to generate message ID
    private String generateMessageID(){
        Random random = new Random();
        long id = 1000000000L + random.nextInt(900000000);
        return String.valueOf(id);
    }
    
    //Method to check message ID
    public boolean checkMessageID(){
            return messageID != null && 
           messageID.matches("\\d{10}");
    }
    
    //Method to cheack recipient cell.
    public int checkRecipientCell(){
            if (recipient == null || recipient.isEmpty()){
                return -1;
            }
            
            if (recipient.startsWith("+") && recipient.length() == 12){
            return 1;
            }
            else if (recipient.matches("\\d{10}")) {
            return 1;
            }   
            return 0;
        }
    
    //Method to generate mesage hash
    public String createMessageHash(){
        String[] words = content.split("\\s+");
        String firstWord = words.length > 0 ? words[0] : "";
        String lastWord = words.length > 1 ? words[words.length - 1] : firstWord;
        String firstTwoDigits = messageID.substring(0, 2);
        
        return (firstTwoDigits + ":" + words.length + "-" + firstWord + lastWord).toUpperCase();
    }
    
    //Method for message menu
  public String sentMessage() {
        String[] options = {"Send Message", "Disregard Message", "Store Message to send later"};
        int choice = JOptionPane.showOptionDialog(null,
            "Choose an action for the message:\n" + this.toString(),
            "Message Action",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);
       
        switch (choice) {
            case 0: // Send
                return sendMessage();
            case 1: // Disregard
                return "Message disregarded.";
            case 2: // Store
                return storeMessage();
            default:
                return "No action selected.";
        }
    }
   
  //Method to send messages
    public String sendMessage() {
        isSent = true;
        totalMessagesSent++;
        sentMessages.add(this);
        messageHashes.put(messageID, messageHash);
        messageIDs.add(messageID);
        return "Message successfully sent.\n" + this.toString();
    }
   
    //Method to store messages
    public String storeMessage() {
        isStored = true;
        storedMessages.put(messageID, this);
        JSONObject jsonMessage = toJSON();
        System.out.println("Stored message (JSON): " + jsonMessage.toString());
        return "Message successfully stored.\nMessage ID: " + messageID + content;
    }
   
    //Storee profile contents using JSONObject
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("messageId", messageID);
        json.put("messageHash", messageHash);
        json.put("recipient", recipient);
        json.put("content", content);
        json.put("isSent", isSent);
        json.put("isStored", isStored);
        json.put("numMessagesSent", numMessagesSent);
        return json;
    }
   
    //Print sent messages
    public static String printMessageIds() {
        if (sentMessages.isEmpty()) {
            return "No messages have been sent yet.";
        }
       
        StringBuilder sb = new StringBuilder();
        sb.append("Sent Messages:\n");
        for (Message msg : sentMessages) {
            sb.append("ID: ").append(msg.messageID)
              .append(" | To: ").append(msg.recipient)
              .append(" | ").append(msg.content)
              .append(" chars\n");
        }
        return sb.toString();
    }
   
    public static int returnTotalMessages() {
        return totalMessagesSent;
    }
   
    public static String showStoredMessages() {
        if (storedMessages.isEmpty()) {
            return "No messages are currently stored.";
        }
       
        StringBuilder sb = new StringBuilder();
        sb.append("Stored Messages:\n");
        for (Map.Entry<String, Message> entry : storedMessages.entrySet()) {
            Message msg = entry.getValue();
            sb.append("ID: ").append(msg.messageID)
              .append(" | To: ").append(msg.recipient)
              .append(" | ").append(msg.content).append(" chars\n");
        }
        return sb.toString();
    }
   
    @Override
    public String toString() {
        return """
               Message Details:
               ID: """ + messageID + "\n" +
               "Hash: " + messageHash + "\n" +
               "Recipient: " + recipient + "\n" +
               "Content: " + content + "\n" +
               "Length: " + content.length() + " characters\n" +
               "Message #" + numMessagesSent + " of " + messageCounter;
    }
    
    // Ensure messages are not longer than 250 characters
    public static boolean validateMessageContent(String content) {
        return content != null && content.length() <= 250;
    }
   
    
    public static String getMessageContentValidationMessage(String content) {
        if (content == null) {
            return "Message cannot be null.";
        }
        if (content.length() > 250) {
            return String.format("Message exceeds 250 characters by %d, please reduce size.",
                   content.length() - 250);
        }
        return "Message ready to send.";
    }
   
    public static String getRecipientValidationMessage(String recipient) {
        Message temp = new Message(recipient, "test");
        int result = temp.checkRecipientCell();
        if (result == 1) {
            return "Cell phone number successfully captured.";
        } else {
            return "Cell phone number is incorrectly formatted or does not contain an international code. " +
                   "Please correct the number and try again.";
        }
    }

 
    // Validate the length of the message
    public String validateMessageLength() {
        int messageLength = this.content.length();
        if (messageLength <= 250) {
            return "Message is ready to send.";
        } else {
            int excess = messageLength - 250;
            return "Message exceeds 250 charectars by " + excess + " characters.";
                }
        }
    
    // Display seneder and recipient of sent messages
    public static String displaySenderRecipientOfSentMessages() {
    if (sentMessages.isEmpty()) return "No sent messages.";
    StringBuilder sb = new StringBuilder("Sent Messages:\n");
    for (Message msg : sentMessages) {
        sb.append("To: ").append(msg.recipient)
          .append(" | Content: ").append(msg.content.substring(0, Math.min(20, msg.content.length())))
          .append(msg.content.length() > 20 ? "..." : "")
          .append("\n");
    }
    return sb.toString();
}

// Display the longest message sent
public static String displayLongestSentMessage() {
    if (sentMessages.isEmpty()) return "No sent messages.";
    Message longest = sentMessages.stream()
        .max(Comparator.comparingInt(m -> m.content.length()))
        .get();
    return "Longest message (" + longest.content.length() + " chars):\n" + longest.content;
}

// Search messages by message ID
public static String searchByMessageID(String id) {
    Optional<Message> found = sentMessages.stream()
        .filter(m -> m.messageID.equals(id))
        .findFirst();
    if (found.isEmpty()) {
        found = storedMessages.values().stream()
            .filter(m -> m.messageID.equals(id))
            .findFirst();
    }
    if (found.isEmpty()) {
        found = disregardedMessages.stream()
            .filter(m -> m.messageID.equals(id))
            .findFirst();
    }
    return found.map(m -> "Message found:\n" + m.toString())
               .orElse("Message not found.");
}
// Search messages by recipient 
public static String searchByRecipient(String recipient) {
    List<Message> matches = new ArrayList<>();
    matches.addAll(sentMessages.stream()
        .filter(m -> m.recipient.equals(recipient))
        .collect(Collectors.toList()));
    matches.addAll(storedMessages.values().stream()
        .filter(m -> m.recipient.equals(recipient))
        .collect(Collectors.toList()));
    if (matches.isEmpty()) return "No messages found for recipient.";
    StringBuilder sb = new StringBuilder("Messages for " + recipient + ":\n");
    matches.forEach(m -> sb.append("- ").append(m.content).append("\n"));
    return sb.toString();
}

public String getMessageHash() {
    return this.messageHash;
}


public static String deleteByMessageHash(String hash) {
    // Find the message ID by hash value
    Optional<String> idToDelete = messageHashes.entrySet().stream()
        .filter(e -> e.getValue().equals(hash))
        .map(Map.Entry::getKey)
        .findFirst();

    if (idToDelete.isEmpty()) {
        return "Message not found.";
    }

    String id = idToDelete.get();
    boolean removed = false;
    
    // Remove from all collections
    removed |= sentMessages.removeIf(m -> m.messageID.equals(id));
    removed |= storedMessages.remove(id) != null;
    removed |= disregardedMessages.removeIf(m -> m.messageID.equals(id));
    
    if (removed) {
        messageHashes.remove(id);
        messageIDs.remove(id);
        totalMessagesSent = sentMessages.size();
        return "Message deleted successfully.";
    }
    return "Failed to delete message.";
}

//Display full report
public static String displayFullReport() {
    if (sentMessages.isEmpty()) return "No sent messages to report.";
    StringBuilder sb = new StringBuilder("=== Message Report ===\n");
    sb.append("Total sent: ").append(totalMessagesSent).append("\n\n");
    for (Message msg : sentMessages) {
        sb.append("ID: ").append(msg.messageID).append("\n")
          .append("Hash: ").append(msg.messageHash).append("\n")
          .append("Recipient: ").append(msg.recipient).append("\n")
          .append("Content: ").append(msg.content).append("\n")
          .append("Length: ").append(msg.content.length()).append(" chars\n")
          .append("-------------------\n");
    }
    return sb.toString();
}
}
