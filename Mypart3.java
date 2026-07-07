package mypart3;

import java.util.Scanner;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.IOException;

/**
 *
 * @author keboneilwe Basimane
 */
public class mypart3 {

    // ==========================================
    // LOGIN CLASS
    // ==========================================
    static class Login {

        private String firstName = "";
        private String lastName = "";
        private String username = "";
        private String password = "";
        private String cellNumber = "";

        // CHECK THAT USERNAME CONTAINS '_' AND IS 5 CHAR OR LESS.
        public boolean checkUserName(String username) {
            if (username == null) return false;
            if (!username.contains("_")) return false;
            if (username.length() > 5) return false;
            return true;
        }

        // CHECKS THAT PASSWORD IS 8+ CHARS, HAS UPPERCASE, DIGIT AND SPECIAL CHAR.
        public boolean checkPasswordComplexity(String password) {
            if (password == null || password.length() < 8) return false;

            boolean capital = false;
            boolean number = false;
            boolean special = false;

            for (int i = 0; i < password.length(); i++) {
                char c = password.charAt(i);
                if (Character.isUpperCase(c)) capital = true;
                else if (Character.isDigit(c)) number = true;
                else if (!Character.isLetter(c)) special = true;
            }

            return capital && number && special;
        }

        // VALIDATES SOUTH AFRICAN INTERNATIONAL CELL FORMAT +27*********
        public boolean checkCellPhoneNumber(String cell) {
            if (cell == null) return false;
            return cell.matches("\\+27[0-9]{9}");
        }

        // REGISTERS USER AFTER VALIDATING ALL FIELDS.
        public String registerUser(String firstName, String lastName, String username, String password, String cell) {

            if (!checkUserName(username)) {
                return "Username is not correctly formatted; please ensure that your username contains an underscore and is no more than five characters in length.";
            }

            if (!checkPasswordComplexity(password)) {
                return "Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.";
            }

            if (!checkCellPhoneNumber(cell)) {
                return "Cell phone number incorrectly formatted or does not contain international code.";
            }

            this.firstName = firstName;
            this.lastName = lastName;
            this.username = username;
            this.password = password;
            this.cellNumber = cell;

            return "Username successfully captured.\nPassword successfully captured.\nCell phone number successfully added.\nRegistration successful!";
        }

        // RETURNS TRUE IF CORRECT CREDENTIALS MATCH STORED CREDENTIAL.
        public boolean loginUser(String enteredUsername, String enteredPassword) {
            return this.username.equals(enteredUsername) && this.password.equals(enteredPassword);
        }

        // RETURNS A WELCOME OR FAILED ATTEMPT MESSAGE.
        public String returnLoginStatus(String enteredUsername, String enteredPassword) {
            if (loginUser(enteredUsername, enteredPassword)) {
                return "Welcome " + this.firstName + ", " + this.lastName + " it is great to see you again.";
            }
            return "Username or password incorrect, please try again.";
        }
    } // <-- FIXED: Added this bracket to close Login class

    // ==========================================
    // MESSAGE CLASS
    // ==========================================
    static class Message {

        private String messageID;
        private int messageNumber;
        private String recipient;
        private String messageText;
        private String messageHash;

        // Parallel arrays to store sent message data
        private static String[] sentIDs        = new String[100];
        private static String[] sentRecipients = new String[100];
        private static String[] sentTexts      = new String[100];
        private static String[] sentHashes     = new String[100];
        private static int sentCount = 0;

        public Message(int messageNumber) {
            this.messageNumber = messageNumber;
            this.messageID = generateID();
        }

        private String generateID() {
            String base = String.valueOf(System.currentTimeMillis());
            String part1 = base.substring(base.length() - 5);
            String part2 = String.format("%05d", messageNumber);
            return (part1 + part2).substring(0, 10);
        }

        public boolean checkMessageID() {
            return messageID.length() <= 10;
        }

        public String checkRecipientCell(String cell) {
            if (cell == null) {
                return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
            }

            cell = cell.replaceAll("\\s+", "");

            if (cell.matches("\\+27\\d{9}")) {
                this.recipient = cell;
                return "Cell phone number successfully captured.";
            }

            if (cell.matches("0\\d{9}")) {
                this.recipient = "+27" + cell.substring(1);
                return "Cell phone number successfully captured.";
            }

            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }

        // CHECKS THAT MESSAGE DOES NOT EXCEED 250 CHARACTERS
        public String checkMessageLength(String message) {
            if (message.length() <= 250) {
                return "Message ready to send.";
            }
            int over = message.length() - 250;
            return "Message exceeds 250 characters by " + over + "; please reduce the size.";
        }

        public String createMessageHash() {
            String idStart = messageID.substring(0, 2);
            String[] words = messageText.trim().split("\\s+");
            String first = words[0];
            String last = words.length > 1 ? words[words.length - 1] : words[0];
            messageHash = (idStart + ":" + messageNumber + ":" + first + last).toUpperCase();
            return messageHash;
        }

        // SENDS, DISREGARDS OR STORES THE MESSAGE WITHOUT CONSOLE INTERFERENCE
        public String sentMessage(String choice) {
            if (choice.equals("1")) {
                sentIDs[sentCount]        = messageID;
                sentRecipients[sentCount] = recipient;
                sentTexts[sentCount]      = messageText;
                sentHashes[sentCount]     = messageHash;
                sentCount++;
                return "Message successfully sent.";

            } else if (choice.equals("2")) {
                return "Message discarded.";

            } else if (choice.equals("3")) {
                storeMessage();
                return "Message successfully stored.";

            } else {
                return "Invalid choice.";
            }
        }

        public void storeMessage() {
            String json = "{\n"
                    + "  \"messageID\": \"" + messageID + "\",\n"
                    + "  \"messageNumber\": " + messageNumber + ",\n"
                    + "  \"recipient\": \"" + recipient + "\",\n"
                    + "  \"message\": \"" + messageText + "\",\n"
                    + "  \"hash\": \"" + messageHash + "\"\n"
                    + "}\n";

            try {
                FileWriter fw = new FileWriter("stored_messages.json", true);
                fw.write(json);
                fw.close();
            } catch (IOException e) {
                System.out.println("Could not save message: " + e.getMessage());
            }
        }

        // PRINTS ALL SENT MESSAGES
        public static String printMessages() {
            if (sentCount == 0) {
                return "No messages sent this session.";
            }
            String output = "\n===== SENT MESSAGES =====\n";
            for (int i = 0; i < sentCount; i++) {
                output += "\nMessage " + (i + 1) + ":\n";
                output += "  ID        : " + sentIDs[i]        + "\n";
                output += "  Hash      : " + sentHashes[i]     + "\n";
                output += "  Recipient : " + sentRecipients[i] + "\n";
                output += "  Message   : " + sentTexts[i]      + "\n";
            }
            return output;
        }

        public static int returnTotalMessages() {
            return sentCount;
        }

        // SEARCH FOR ALL MESSAGES SENT TO A SPECIFIC RECIPIENT
        public static String searchByRecipient(String cell) {
            String result = "\n===== MESSAGES TO " + cell + " =====\n";
            boolean found = false;
            for (int i = 0; i < sentCount; i++) {
                if (sentRecipients[i].equals(cell)) {
                    result += "  ID      : " + sentIDs[i]    + "\n";
                    result += "  Hash    : " + sentHashes[i] + "\n";
                    result += "  Message : " + sentTexts[i]  + "\n\n";
                    found = true;
                }
            }
            if (!found) return "No messages found for recipient: " + cell;
            return result;
        }

        // DISPLAYS THE LONGEST MESSAGE
        public static String displayLongestMessage() {
            if (sentCount == 0) return "No messages sent yet.";
            int longestIndex  = 0;
            int longestLength = sentTexts[0].length();
            for (int i = 1; i < sentCount; i++) {
                if (sentTexts[i].length() > longestLength) {
                    longestLength = sentTexts[i].length();
                    longestIndex  = i;
                }
            }
            return "\n===== LONGEST MESSAGE =====\n"
                 + "  ID        : " + sentIDs[longestIndex]        + "\n"
                 + "  Hash      : " + sentHashes[longestIndex]     + "\n"
                 + "  Recipient : " + sentRecipients[longestIndex] + "\n"
                 + "  Message   : " + sentTexts[longestIndex]      + "\n"
                 + "  Length    : " + longestLength + " characters\n";
        }

        // DELETE BY HASH
        public static String deleteByHash(String hash) {
            int foundIndex = -1;
            for (int i = 0; i < sentCount; i++) {
                if (sentHashes[i].equalsIgnoreCase(hash)) {
                    foundIndex = i;
                    break;
                }
            }
            if (foundIndex == -1) return "No message found with hash: " + hash;
            for (int i = foundIndex; i < sentCount - 1; i++) {
                sentIDs[i]        = sentIDs[i + 1];
                sentRecipients[i] = sentRecipients[i + 1];
                sentTexts[i]      = sentTexts[i + 1];
                sentHashes[i]     = sentHashes[i + 1];
            }
            sentCount--;
            return "Message successfully deleted.";
        }

        // READ STORED MESSAGES FROM JSON FILE INTO PARALLEL ARRAYS
        public static String loadStoredMessages() {
            int loaded = 0;
            try {
                BufferedReader br = new BufferedReader(new java.io.FileReader("stored_messages.json"));
                String line;
                String tmpID = "", tmpRecipient = "", tmpText = "", tmpHash = "";
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.contains("\"messageID\""))      tmpID        = extractJsonValue(line);
                    else if (line.contains("\"recipient\"")) tmpRecipient = extractJsonValue(line);
                    else if (line.contains("\"message\""))   tmpText      = extractJsonValue(line);
                    else if (line.contains("\"hash\""))      tmpHash      = extractJsonValue(line);
                    if (line.equals("}") && !tmpID.isEmpty()) {
                        sentIDs[sentCount]        = tmpID;
                        sentRecipients[sentCount] = tmpRecipient;
                        sentTexts[sentCount]      = tmpText;
                        sentHashes[sentCount]     = tmpHash;
                        sentCount++;
                        loaded++;
                        tmpID = ""; tmpRecipient = ""; tmpText = ""; tmpHash = "";
                    }
                }
                br.close();
            } catch (IOException e) {
                return "Could not read stored messages: " + e.getMessage();
            }
            return loaded + " stored message(s) loaded.";
        }

        private static String extractJsonValue(String line) {
            int colon = line.indexOf(':');
            if (colon == -1) return "";
            String value = line.substring(colon + 1).trim();
            value = value.replaceAll("^\"|\"[,]?$", "").trim();
            return value;
        }

        public void setRecipient(String r)   { this.recipient   = r; }
        public void setMessageText(String m) { this.messageText = m; }
        public String getMessageID()         { return messageID;     }
        public String getMessageHash()       { return messageHash;   }
        public String getRecipient()         { return recipient;     }
        public String getMessageText()       { return messageText;   }
    }

    
    // MAIN METHOD
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        Login login = new Login();

        System.out.println(" QUICKCHAT \n");

        // Registration
        System.out.println("--- Register ---");

        System.out.print("First name: ");
        String firstName = scanner.nextLine();

        System.out.print("Last name: ");
        String lastName = scanner.nextLine();

        System.out.print("Username (must have '_', 5 max chars): ");
        String username = scanner.nextLine();

        System.out.print("Password (8+ chars, capital, number, special char): ");
        String password = scanner.nextLine();

        System.out.print("Cell number (e.g. +27831234567): ");
        String cell = scanner.nextLine();

        String regResult = login.registerUser(firstName, lastName, username, password, cell);
        System.out.println("\n" + regResult + "\n");

        if (!regResult.contains("Registration successful")) {
            System.out.println("Registration failed. Please restart and try again.");
            scanner.close();
            return;
        }

        // Login
        System.out.println("--- Login ---");
        System.out.print("Username: ");
        String loginUser = scanner.nextLine();

        System.out.print("Password: ");
        String loginPass = scanner.nextLine();

        System.out.println(login.returnLoginStatus(loginUser, loginPass));

        if (!login.loginUser(loginUser, loginPass)) {
            System.out.println("Login failed. Please restart and try again.");
            scanner.close();
            return;
        }

        System.out.println("\nWelcome to QuickChat.\n");
        System.out.println(Message.loadStoredMessages());

        System.out.print("How many messages do you want to send? ");
        int numMessages = 0;
        try {
            numMessages = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Exiting.");
            scanner.close();
            return;
        }

        boolean running = true;

        while (running) {
            System.out.println("\n1) Send Messages");
            System.out.println("2) Show sent messages");
            System.out.println("3) Search messages by recipient");
            System.out.println("4) Display longest message");
            System.out.println("5) Delete message by hash");
            System.out.println("6) Quit");
            System.out.print("Your choice: ");
            String menuChoice = scanner.nextLine();

            if (menuChoice.equals("1")) {

                for (int i = 1; i <= numMessages; i++) {
                    System.out.println("\n--- Message " + i + " of " + numMessages + " ---");

                    Message msg = new Message(i);

                    String cellInput = "";
                    while (true) {
                        System.out.print("Recipient cell number: ");
                        cellInput = scanner.nextLine();
                        String cellCheck = msg.checkRecipientCell(cellInput);
                        System.out.println(cellCheck);
                        if (cellCheck.equals("Cell phone number successfully captured.")) {
                            break;
                        }
                    }

                    String text = "";
                    while (true) {
                        System.out.print("Message (max 250 characters): ");
                        text = scanner.nextLine();
                        String lengthCheck = msg.checkMessageLength(text);
                        if (lengthCheck.equals("Message ready to send.")) {
                            break;
                        } else {
                            System.out.println(lengthCheck);
                        }
                    }
                    msg.setMessageText(text);
                    String hash = msg.createMessageHash();

                    System.out.println("\nMessage ID   : " + msg.getMessageID());
                    System.out.println("Message Hash : " + hash);
                    System.out.println("Recipient    : " + msg.getRecipient());
                    System.out.println("Message      : " + msg.getMessageText());


                    System.out.println("\nWhat would you like to do with this message?");
                    System.out.println("1) Send Message");
                    System.out.println("2) Disregard Message");
                    System.out.println("3) Store Message to send later");
                    System.out.print("Your choice: ");
                    String actionChoice = scanner.nextLine();

                    System.out.println(msg.sentMessage(actionChoice));
                }

                System.out.println("\nTotal messages sent: " + Message.returnTotalMessages());
                System.out.println(Message.printMessages());

            } else if (menuChoice.equals("2")) {
                System.out.println(Message.printMessages());
                System.out.println("Total messages sent: " + Message.returnTotalMessages());

            } else if (menuChoice.equals("3")) {
                System.out.print("Enter recipient cell number: ");
                String searchCell = scanner.nextLine().trim();
                System.out.println(Message.searchByRecipient(searchCell));

            } else if (menuChoice.equals("4")) {
                System.out.println(Message.displayLongestMessage());

            } else if (menuChoice.equals("5")) {
                System.out.print("Enter message hash to delete: ");
                String hashInput = scanner.nextLine().trim();
                System.out.println(Message.deleteByHash(hashInput));

            } else if (menuChoice.equals("6")) {
                System.out.println(Message.printMessages());
                System.out.println("Total messages sent: " + Message.returnTotalMessages());
                System.out.println("Goodbye!");
                running = false;

            } else {
                System.out.println("Please enter a number between 1 and 6.");
            }
        }

        scanner.close();
    } // Closes main method
} // Closes mypart3 class