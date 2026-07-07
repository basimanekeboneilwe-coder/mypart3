package mypart3;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class mypart3Test {

    private String msg4DynamicID;

    @Before
    public void setUp() {
        // Clear old states before each sequential test execution block
        mypart3.Message.clearData();

        // --- POPULATE THE DATA STRUCTURE BASED ON ASSIGNMENT REQUIREMENTS ---

        // Test Data Message 1: Sent
        mypart3.Message m1 = new mypart3.Message(1);
        m1.checkRecipientCell("+27834557896");
        m1.setMessageText("Did you get the cake?");
        m1.createMessageHash();
        m1.sentMessage("Sent");

        // Test Data Message 2: Stored
        mypart3.Message m2 = new mypart3.Message(2);
        m2.checkRecipientCell("+27838884567");
        m2.setMessageText("Where are you? You are late! I have asked you to be on time.");
        m2.createMessageHash();
        m2.sentMessage("Stored");

        // Test Data Message 3: Disregard
        mypart3.Message m3 = new mypart3.Message(3);
        m3.checkRecipientCell("+27834484567");
        m3.setMessageText("Yohoooo, I am at your gate.");
        m3.createMessageHash();
        m3.sentMessage("Disregard");

        // Test Data Message 4: Sent (Developer check)
        mypart3.Message m4 = new mypart3.Message(4);
        m4.checkRecipientCell("0838884567"); // Internally updates to +27838884567
        m4.setMessageText("It is dinner time!");
        m4.createMessageHash();
        m4.sentMessage("Sent");
        msg4DynamicID = m4.getMessageID(); // Holds live runtime ID sequence

        // Test Data Message 5: Stored
        mypart3.Message m5 = new mypart3.Message(5);
        m5.checkRecipientCell("+27838884567");
        m5.setMessageText("Ok, I am leaving without you.");
        m5.createMessageHash();
        m5.sentMessage("Stored");
    }

    @Test
    public void testSentMessagesArrayCorrectlyPopulated() {
        String allSentOutput = mypart3.Message.printMessages();
        
        // Assert that the array matches explicit assignment expectations
        Assert.assertTrue(allSentOutput.contains("Did you get the cake?"));
        Assert.assertTrue(allSentOutput.contains("It is dinner time!"));
        
        // Discarded data should not be printed in reports
        Assert.assertFalse(allSentOutput.contains("Yohoooo, I am at your gate."));
    }

    @Test
    public void testDisplayLongestMessage() {
        String longestMessageText = mypart3.Message.displayLongestMessage();
        String expectedText = "Where are you? You are late! I have asked you to be on time.";
        
        Assert.assertEquals(expectedText, longestMessageText);
    }

    @Test
    public void testSearchForMessageID() {
        // Query utilizing the specific dynamic generated trace key tracking Message 4
        String foundMessageText = mypart3.Message.searchByID(msg4DynamicID);
        String expectedText = "It is dinner time!";
        
        Assert.assertEquals(expectedText, foundMessageText);
    }

    @Test
    public void testSearchByRecipient() {
        String results = mypart3.Message.searchByRecipient("+27838884567");
        
        // Assignment requires returns of Message 2 and Message 5
        Assert.assertTrue(results.contains("Where are you? You are late! I have asked you to be on time."));
        Assert.assertTrue(results.contains("Ok, I am leaving without you."));
    }

    @Test
    public void testDeleteByMessageHash() {
        // Setup direct verification instance to capture precise runtime stamp hash
        mypart3.Message m2Dummy = new mypart3.Message(2);
        m2Dummy.checkRecipientCell("+27838884567");
        m2Dummy.setMessageText("Where are you? You are late! I have asked you to be on time.");
        String liveHash = m2Dummy.createMessageHash();

        String expectedReturn = "Message: \"Where are you? You are late! I have asked you to be on time.\" successfully deleted.";
        String actualReturn = mypart3.Message.deleteByHash(liveHash);
        
        Assert.assertEquals(expectedReturn, actualReturn);
    }

    @Test
    public void testDisplayReport() {
        String report = mypart3.Message.printMessages();
        
        // Verify structural headers are contained
        Assert.assertTrue(report.contains("Message Hash"));
        Assert.assertTrue(report.contains("Recipient"));
        Assert.assertTrue(report.contains("Message"));
    }
}