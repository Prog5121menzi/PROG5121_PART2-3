package com.mycompany.poepart2;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.junit.*;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import static org.junit.Assert.*;

public class Poepart2Test {

    @Before
    public void setUp() {
        try {
            var field = Poepart2.class.getDeclaredField("messageStorage");
            field.setAccessible(true);
            ((JSONArray) field.get(null)).clear();

            var totalMessages = Poepart2.class.getDeclaredField("totalMessages");
            totalMessages.setAccessible(true);
            totalMessages.setInt(null, 0);

            var exitField = Poepart2.class.getDeclaredField("exit");
            exitField.setAccessible(true);
            exitField.setBoolean(null, false);
        } catch (Exception e) {
            fail("Failed to reset Poepart2 static fields: " + e.getMessage());
        }
    }

    @Test
    public void testCheckRecipient_Valid() throws Exception {
        var method = Poepart2.class.getDeclaredMethod("checkRecipient", String.class);
        method.setAccessible(true);
        String valid = "+27831234567";
        String result = (String) method.invoke(null, valid);
        assertEquals(valid, result);
    }

    @Test
    public void testCheckRecipient_Invalid() throws Exception {
        var method = Poepart2.class.getDeclaredMethod("checkRecipient", String.class);
        method.setAccessible(true);
        String invalid = "0831234567"; // missing +
        String result = (String) method.invoke(null, invalid);
        assertNull("Invalid number should return null", result);
    }

    @Test
    public void testSaveMessagesToJSON() throws Exception {
        JSONArray storage = (JSONArray) Poepart2.class.getDeclaredField("messageStorage").get(null);

        JSONObject fake = new JSONObject();
        fake.put("MessageID", 111L);
        fake.put("MessageHash", "11:1:HELLO");
        fake.put("Recipient", "+27830000000");
        fake.put("Message", "Test message");
        storage.add(fake);

        Poepart2.saveMessagesToJSON();

        File file = new File("storedMessages.json");
        assertTrue("JSON file should be created", file.exists());
        assertTrue("File should not be empty", file.length() > 0);

        try (FileReader fr = new FileReader(file)) {
            char[] buf = new char[200];
            int len = fr.read(buf);
            String json = new String(buf, 0, len);
            assertTrue(json.contains("Test message"));
        } catch (IOException e) {
            fail("Could not read JSON file: " + e.getMessage());
        }
    }

    @Test
    public void testShowRecentlySentMessages_EmptyAndFilled() throws Exception {
        JSONArray storage = (JSONArray) Poepart2.class.getDeclaredField("messageStorage").get(null);
        storage.clear();
        Poepart2.showRecentlySentMessages(); // should not crash

        JSONObject msg = new JSONObject();
        msg.put("MessageID", 222L);
        msg.put("Recipient", "+27831234567");
        msg.put("Message", "Sample text");
        storage.add(msg);
        Poepart2.showRecentlySentMessages(); // should also not crash
    }

    @After
    public void tearDown() {
        File f = new File("storedMessages.json");
        if (f.exists()) f.delete();
    }
}
