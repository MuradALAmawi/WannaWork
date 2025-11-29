/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package Pro.WannaWork;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Murad
 */
public class UserTest {
    
    private User regularUser;
    private User adminUser;
    
    public UserTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
        System.out.println("Starting User tests...");
    }
    
    @AfterClass
    public static void tearDownClass() {
        System.out.println("User tests completed.");
    }
    
    @Before
    public void setUp() {
        // Create a regular user for testing
        regularUser = new User("John Doe", "john@test.com", "1234567890", "password123");
        
        // Create an admin user for testing
        adminUser = new User("Admin User", "admin@wannawork.com", "0000000000", "admin123", true);
    }
    
    @After
    public void tearDown() {
        regularUser = null;
        adminUser = null;
    }

    /**
     * Test of getBio method, of class User.
     */
    @Test
    public void testGetBio() {
        System.out.println("getBio");
        
        // Test initial empty bio
        String result = regularUser.getBio();
        assertEquals("Initial bio should be empty string", "", result);
        
        // Test after setting bio
        regularUser.setBio("Software Developer with 5 years experience");
        result = regularUser.getBio();
        assertEquals("Bio should match what was set", "Software Developer with 5 years experience", result);
        
        // Test with null bio (should return empty string)
        User userWithNullBio = new User("Test", "test@test.com", "1111111111", "pass");
        // Simulate null bio by not setting it
        assertEquals("Should return empty string for null bio", "", userWithNullBio.getBio());
    }

    /**
     * Test of setBio method, of class User.
     */
    @Test
    public void testSetBio() {
        System.out.println("setBio");
        
        // Test setting normal bio
        regularUser.setBio("Experienced Java Developer");
        assertEquals("Bio should be set correctly", "Experienced Java Developer", regularUser.getBio());
        
        // Test setting empty bio
        regularUser.setBio("");
        assertEquals("Empty bio should be allowed", "", regularUser.getBio());
        
        // Test setting null bio
        regularUser.setBio(null);
        assertEquals("Null bio should be converted to empty string", "", regularUser.getBio());
        
        // Test updating bio
        regularUser.setBio("First bio");
        regularUser.setBio("Updated bio");
        assertEquals("Bio should update correctly", "Updated bio", regularUser.getBio());
    }

    /**
     * Test of getSkills method, of class User.
     */
    @Test
    public void testGetSkills() {
        System.out.println("getSkills");
        
        // Test initial empty skills
        String result = regularUser.getSkills();
        assertEquals("Initial skills should be empty string", "", result);
        
        // Test after setting skills
        regularUser.setSkills("Java, JavaScript, SQL, Spring Boot");
        result = regularUser.getSkills();
        assertEquals("Skills should match what was set", "Java, JavaScript, SQL, Spring Boot", result);
        
        // Test with null skills (should return empty string)
        User userWithNullSkills = new User("Test", "test@test.com", "1111111111", "pass");
        assertEquals("Should return empty string for null skills", "", userWithNullSkills.getSkills());
    }

    /**
     * Test of setSkills method, of class User.
     */
    @Test
    public void testSetSkills() {
        System.out.println("setSkills");
        
        // Test setting normal skills
        regularUser.setSkills("Python, Django, PostgreSQL");
        assertEquals("Skills should be set correctly", "Python, Django, PostgreSQL", regularUser.getSkills());
        
        // Test setting empty skills
        regularUser.setSkills("");
        assertEquals("Empty skills should be allowed", "", regularUser.getSkills());
        
        // Test setting null skills
        regularUser.setSkills(null);
        assertEquals("Null skills should be converted to empty string", "", regularUser.getSkills());
        
        // Test updating skills
        regularUser.setSkills("Initial skills");
        regularUser.setSkills("Updated skills");
        assertEquals("Skills should update correctly", "Updated skills", regularUser.getSkills());
    }

    /**
     * Test of getPassword method, of class User.
     */
    @Test
    public void testGetPassword() {
        System.out.println("getPassword");
        
        // Test initial password
        String result = regularUser.getPassword();
        assertEquals("Password should match constructor value", "password123", result);
        
        // Test password after change
        regularUser.setPassword("newSecurePassword");
        result = regularUser.getPassword();
        assertEquals("Password should match updated value", "newSecurePassword", result);
        
        // Test with null password (should return empty string)
        User userWithNullPassword = new User("Test", "test@test.com", "1111111111", null);
        assertEquals("Should return empty string for null password", "", userWithNullPassword.getPassword());
    }

    /**
     * Test of setPassword method, of class User.
     */
    @Test
    public void testSetPassword() {
        System.out.println("setPassword");
        
        // Test setting new password
        regularUser.setPassword("newPassword456");
        assertEquals("Password should be updated", "newPassword456", regularUser.getPassword());
        
        // Test setting empty password
        regularUser.setPassword("");
        assertEquals("Empty password should be allowed", "", regularUser.getPassword());
        
        // Test setting null password
        regularUser.setPassword(null);
        assertEquals("Null password should be converted to empty string", "", regularUser.getPassword());
        
        // Test password update sequence
        regularUser.setPassword("first");
        regularUser.setPassword("second");
        regularUser.setPassword("third");
        assertEquals("Password should reflect last set value", "third", regularUser.getPassword());
    }

    /**
     * Test of isAdmin method, of class User.
     */
    @Test
    public void testIsAdmin() {
        System.out.println("isAdmin");
        
        // Test regular user (should not be admin)
        boolean result = regularUser.isAdmin();
        assertFalse("Regular user should not be admin", result);
        
        // Test admin user
        result = adminUser.isAdmin();
        assertTrue("Admin user should return true for isAdmin", result);
        
        // Test user created with admin constructor set to false
        User nonAdmin = new User("Non Admin", "nonadmin@test.com", "2222222222", "pass", false);
        assertFalse("User created with admin=false should not be admin", nonAdmin.isAdmin());
    }

    /**
     * Test of setAdmin method, of class User.
     */
    @Test
    public void testSetAdmin() {
        System.out.println("setAdmin");
        
        // Test setting regular user to admin
        regularUser.setAdmin(true);
        assertTrue("Regular user should become admin after setAdmin(true)", regularUser.isAdmin());
        
        // Test setting admin user to regular
        adminUser.setAdmin(false);
        assertFalse("Admin user should become regular after setAdmin(false)", adminUser.isAdmin());
        
        // Test toggle back and forth
        regularUser.setAdmin(true);
        assertTrue("User should be admin after setAdmin(true)", regularUser.isAdmin());
        regularUser.setAdmin(false);
        assertFalse("User should not be admin after setAdmin(false)", regularUser.isAdmin());
    }

    /**
     * Test of toString method, of class User.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        
        // Test regular user toString
        String result = regularUser.toString();
        assertNotNull("toString should not return null", result);
        assertTrue("toString should contain user name", result.contains("John Doe"));
        assertTrue("toString should contain user email", result.contains("john@test.com"));
        assertTrue("toString should indicate user type", result.contains("User"));
        
        // Test admin user toString
        result = adminUser.toString();
        assertNotNull("Admin toString should not return null", result);
        assertTrue("Admin toString should contain admin name", result.contains("Admin User"));
        assertTrue("Admin toString should contain admin email", result.contains("admin@wannawork.com"));
        assertTrue("Admin toString should indicate admin type", result.contains("Admin"));
        
        // Test that toString follows expected format
        User testUser = new User("Test Name", "test@email.com", "9999999999", "testpass");
        String toString = testUser.toString();
        assertTrue("Should contain name", toString.contains("Test Name"));
        assertTrue("Should contain email", toString.contains("test@email.com"));
    }
    
    /**
     * Additional test for User constructor and basic properties
     */
    @Test
    public void testUserConstructor() {
        System.out.println("UserConstructor");
        
        // Test regular constructor
        User user = new User("Alice Smith", "alice@example.com", "5551234567", "alicepassword");
        
        assertNotNull("User ID should not be null", user.id);
        assertEquals("Name should match constructor parameter", "Alice Smith", user.name);
        assertEquals("Email should match constructor parameter", "alice@example.com", user.email);
        assertEquals("Phone should match constructor parameter", "5551234567", user.phoneNumber);
        assertEquals("Password should match constructor parameter", "alicepassword", user.getPassword());
        assertFalse("User created with regular constructor should not be admin", user.isAdmin());
        
        // Test admin constructor
        User admin = new User("Bob Admin", "bob@admin.com", "5559876543", "bobpass", true);
        assertTrue("User created with admin constructor should be admin", admin.isAdmin());
        
        User nonAdmin = new User("Carol User", "carol@user.com", "5551112233", "carolpass", false);
        assertFalse("User created with admin=false should not be admin", nonAdmin.isAdmin());
    }
    
    /**
     * Test for User field accessibility
     */
    @Test
    public void testUserFieldsAccessibility() {
        System.out.println("UserFieldsAccessibility");
        
        // Test that public fields are accessible and mutable
        regularUser.name = "Updated Name";
        regularUser.email = "updated@email.com";
        regularUser.phoneNumber = "9998887777";
        
        assertEquals("Name field should be mutable", "Updated Name", regularUser.name);
        assertEquals("Email field should be mutable", "updated@email.com", regularUser.email);
        assertEquals("Phone field should be mutable", "9998887777", regularUser.phoneNumber);
        
        // Test that ID is final and cannot be changed (compile-time check)
        // regularUser.id = "new-id"; // This should cause compilation error
    }
    
    /**
     * Test for edge cases and null safety
     */
    @Test
    public void testNullSafety() {
        System.out.println("NullSafety");
        
        // Test constructor with null values
        User userWithNulls = new User(null, null, null, null);
        
        assertNotNull("ID should never be null even with null constructor params", userWithNulls.id);
        assertNull("Name can be null if passed as null", userWithNulls.name);
        assertNull("Email can be null if passed as null", userWithNulls.email);
        assertNull("Phone can be null if passed as null", userWithNulls.phoneNumber);
        
        // Test getters with null internal state
        assertEquals("getBio should handle null bio", "", userWithNulls.getBio());
        assertEquals("getSkills should handle null skills", "", userWithNulls.getSkills());
        assertEquals("getPassword should handle null password", "", userWithNulls.getPassword());
    }
    
    /**
     * Test for multiple user instances
     */
    @Test
    public void testMultipleUsers() {
        System.out.println("MultipleUsers");
        
        User user1 = new User("User One", "one@test.com", "1111111111", "pass1");
        User user2 = new User("User Two", "two@test.com", "2222222222", "pass2");
        User user3 = new User("User Three", "three@test.com", "3333333333", "pass3");
        
        // Each user should have unique ID
        assertNotEquals("User IDs should be unique", user1.id, user2.id);
        assertNotEquals("User IDs should be unique", user1.id, user3.id);
        assertNotEquals("User IDs should be unique", user2.id, user3.id);
        
        // Each user should maintain their own data
        user1.setBio("Bio 1");
        user2.setBio("Bio 2");
        user3.setBio("Bio 3");
        
        assertEquals("User1 bio should be independent", "Bio 1", user1.getBio());
        assertEquals("User2 bio should be independent", "Bio 2", user2.getBio());
        assertEquals("User3 bio should be independent", "Bio 3", user3.getBio());
    }
}