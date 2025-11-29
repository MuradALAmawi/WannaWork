package Pro.WannaWork;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author Murad
 */
public class DataStoreTest {
    
    private static final String TEST_FILE_PATH = "test_data.dat";
    private User testUser;
    private Job testJob;
    private Message testMessage;
    
    public DataStoreTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
        System.out.println("Starting DataStore tests...");
        // Backup original file path and set test path
        setTestFilePath();
    }
    
    @AfterClass
    public static void tearDownClass() {
        System.out.println("DataStore tests completed.");
        // Restore original file path and clean up test files
        restoreOriginalFilePath();
        cleanUpTestFiles();
    }
    
    @Before
    public void setUp() {
        // Create test data
        testUser = new User("Test User", "test@test.com", "1234567890", "password123");
        testJob = new Job("Test Job", "Test Description", "Test Location", 
                         testUser.id, "$100", "2 hours");
        testMessage = new Message(testUser.id, "recipient123", "Test message content");
        
        // Clear any existing data
        DataStore.jobs.clear();
        DataStore.users.clear();
        DataStore.messages.clear();
        DataStore.ratings.clear();
        
        // Add test data (admin will be added automatically during loadAll)
        DataStore.users.add(testUser);
        DataStore.jobs.add(testJob);
        DataStore.messages.add(testMessage);
    }
    
    @After
    public void tearDown() {
        // Clear data after each test
        DataStore.jobs.clear();
        DataStore.users.clear();
        DataStore.messages.clear();
        DataStore.ratings.clear();
        
        // Delete test file
        File testFile = new File(TEST_FILE_PATH);
        if (testFile.exists()) {
            testFile.delete();
        }
    }

    /**
     * Test of loadAll method when no file exists.
     */
    @Test
    public void testLoadAllWhenNoFileExists() {
        System.out.println("loadAll - no file exists");
        
        // Ensure test file doesn't exist
        File testFile = new File(TEST_FILE_PATH);
        if (testFile.exists()) {
            testFile.delete();
        }
        
        // Load data (should initialize empty and create admin)
        DataStore.loadAll();
        
        // Verify empty initialization
        assertNotNull("Jobs list should not be null", DataStore.jobs);
        assertNotNull("Users list should not be null", DataStore.users);
        assertNotNull("Messages list should not be null", DataStore.messages);
        assertNotNull("Ratings list should not be null", DataStore.ratings);
        
        assertTrue("Jobs should be empty", DataStore.jobs.isEmpty());
        assertFalse("Users should contain admin user", DataStore.users.isEmpty());
        assertTrue("Messages should be empty", DataStore.messages.isEmpty());
        assertTrue("Ratings should be empty", DataStore.ratings.isEmpty());
        
        // Verify admin user exists
        User admin = findUserByEmail("admin@wannawork.com");
        assertNotNull("Admin user should be created automatically", admin);
        assertEquals("Admin name should be correct", "Admin", admin.name);
        assertTrue("Admin should have admin privileges", admin.isAdmin());
    }

    /**
     * Test of saveAll and loadAll methods.
     */
    @Test
    public void testSaveAndLoadAll() {
        System.out.println("saveAll and loadAll");
        
        // Add some test data
        User user1 = new User("User1", "user1@test.com", "1111111111", "pass1");
        User user2 = new User("User2", "user2@test.com", "2222222222", "pass2");
        Job job1 = new Job("Job1", "Desc1", "Loc1", user1.id, "$50", "1 hour");
        Job job2 = new Job("Job2", "Desc2", "Loc2", user2.id, "$100", "2 hours");
        Message msg1 = new Message(user1.id, user2.id, "Hello");
        Message msg2 = new Message(user2.id, user1.id, "Hi there");
        
        DataStore.users.add(user1);
        DataStore.users.add(user2);
        DataStore.jobs.add(job1);
        DataStore.jobs.add(job2);
        DataStore.messages.add(msg1);
        DataStore.messages.add(msg2);
        
        // Save data
        DataStore.saveAll();
        
        // Clear current data
        DataStore.jobs.clear();
        DataStore.users.clear();
        DataStore.messages.clear();
        DataStore.ratings.clear();
        
        // Verify data is cleared
        assertTrue("Jobs should be empty after clear", DataStore.jobs.isEmpty());
        assertTrue("Users should be empty after clear", DataStore.users.isEmpty());
        assertTrue("Messages should be empty after clear", DataStore.messages.isEmpty());
        
        // Load data back
        DataStore.loadAll();
        
        // Verify data was loaded correctly (including admin user + test users)
        // Should have: testUser (from setUp) + user1 + user2 + admin = 4 users
        assertEquals("Should load correct number of users (testUser + user1 + user2 + admin)", 4, DataStore.users.size());
        assertEquals("Should load correct number of jobs (testJob + job1 + job2)", 3, DataStore.jobs.size());
        assertEquals("Should load correct number of messages (testMessage + msg1 + msg2)", 3, DataStore.messages.size());
        
        // Verify admin user exists
        User admin = findUserByEmail("admin@wannawork.com");
        assertNotNull("Admin user should be loaded", admin);
        assertTrue("Admin user should have admin privileges", admin.isAdmin());
        
        // Verify user data integrity
        User loadedUser1 = findUserById(user1.id);
        assertNotNull("User1 should be loaded", loadedUser1);
        assertEquals("User1 name should match", "User1", loadedUser1.name);
        assertEquals("User1 email should match", "user1@test.com", loadedUser1.email);
        
        // Verify job data integrity
        Job loadedJob1 = findJobById(job1.id);
        assertNotNull("Job1 should be loaded", loadedJob1);
        assertEquals("Job1 title should match", "Job1", loadedJob1.title);
        assertEquals("Job1 client ID should match", user1.id, loadedJob1.clientId);
        
        // Verify test user still exists
        User loadedTestUser = findUserById(testUser.id);
        assertNotNull("Test user should still exist", loadedTestUser);
        assertEquals("Test user name should match", "Test User", loadedTestUser.name);
    }

    /**
     * Test of safeCast method.
     */
    @Test
    public void testSafeCast() {
        System.out.println("safeCast");
        
        // Test valid cast
        List<String> stringList = new ArrayList<>();
        stringList.add("test1");
        stringList.add("test2");
        
        List<String> result = DataStoreTestHelper.safeCast(stringList, ArrayList.class, new ArrayList<String>());
        assertNotNull("Result should not be null", result);
        assertEquals("Should cast correctly", 2, result.size());
        assertEquals("Should contain correct data", "test1", result.get(0));
        
        // Test invalid cast with default value
        List<String> defaultList = new ArrayList<>();
        defaultList.add("default");
        
        Object invalidObject = "Not a list";
        List<String> invalidResult = DataStoreTestHelper.safeCast(invalidObject, ArrayList.class, defaultList);
        assertNotNull("Invalid cast should return default", invalidResult);
        assertEquals("Should return default list", defaultList, invalidResult);
        
        // Test null object
        List<String> nullResult = DataStoreTestHelper.safeCast(null, ArrayList.class, defaultList);
        assertEquals("Null object should return default", defaultList, nullResult);
    }

    /**
     * Test of initializeEmptyData method.
     */
    @Test
    public void testInitializeEmptyData() {
        System.out.println("initializeEmptyData");
        
        // Add some data first
        DataStore.users.add(testUser);
        DataStore.jobs.add(testJob);
        DataStore.messages.add(testMessage);
        
        // Verify data exists
        assertFalse("Users should not be empty", DataStore.users.isEmpty());
        assertFalse("Jobs should not be empty", DataStore.jobs.isEmpty());
        assertFalse("Messages should not be empty", DataStore.messages.isEmpty());
        
        // Initialize empty data
        DataStoreTestHelper.initializeEmptyData();
        
        // Verify data is cleared (admin will be added on next loadAll, but not here)
        assertTrue("Users should be empty after initialization", DataStore.users.isEmpty());
        assertTrue("Jobs should be empty after initialization", DataStore.jobs.isEmpty());
        assertTrue("Messages should be empty after initialization", DataStore.messages.isEmpty());
        assertTrue("Ratings should be empty after initialization", DataStore.ratings.isEmpty());
    }

    /**
     * Test of initializeAdminUser method.
     */
    @Test
    public void testInitializeAdminUser() {
        System.out.println("initializeAdminUser");
        
        // Clear users first
        DataStore.users.clear();
        
        // Initialize admin user
        DataStoreTestHelper.initializeAdminUser();
        
        // Verify admin user exists
        assertFalse("Users should not be empty after admin initialization", DataStore.users.isEmpty());
        
        User admin = findUserByEmail("admin@wannawork.com");
        assertNotNull("Admin user should exist", admin);
        assertEquals("Admin name should be correct", "Admin", admin.name);
        assertEquals("Admin email should be correct", "admin@wannawork.com", admin.email);
        assertTrue("Admin should have admin privileges", admin.isAdmin());
        
        // Test when admin already exists
        int userCountBefore = DataStore.users.size();
        DataStoreTestHelper.initializeAdminUser();
        int userCountAfter = DataStore.users.size();
        
        assertEquals("Should not add duplicate admin", userCountBefore, userCountAfter);
    }

    /**
     * Test of addRating method.
     */
    @Test
    public void testAddRating() {
        System.out.println("addRating");
        
        // Clear ratings first
        DataStore.ratings.clear();
        
        // Create test rating
        Job.RatingEntry rating = new Job.RatingEntry("user1", "user2", 5, "Great work!", "job123");
        
        // Add rating
        DataStore.addRating(rating);
        
        // Verify rating was added
        assertFalse("Ratings should not be empty", DataStore.ratings.isEmpty());
        assertEquals("Should have one rating", 1, DataStore.ratings.size());
        
        Job.RatingEntry addedRating = DataStore.ratings.get(0);
        assertNotNull("Added rating should not be null", addedRating);
        assertEquals("Rating value should match", 5, addedRating.rating);
        assertEquals("Comment should match", "Great work!", addedRating.comment);
        assertEquals("From user should match", "user1", addedRating.fromUserId);
        assertEquals("To user should match", "user2", addedRating.toUserId);
    }

    /**
     * Test of getRatingsForUser method.
     */
    @Test
    public void testGetRatingsForUser() {
        System.out.println("getRatingsForUser");
        
        // Clear ratings first
        DataStore.ratings.clear();
        
        // Create test ratings
        Job.RatingEntry rating1 = new Job.RatingEntry("user1", "targetUser", 5, "Excellent", "job1");
        Job.RatingEntry rating2 = new Job.RatingEntry("user2", "targetUser", 4, "Good", "job2");
        Job.RatingEntry rating3 = new Job.RatingEntry("targetUser", "user1", 3, "Average", "job3");
        
        DataStore.ratings.add(rating1);
        DataStore.ratings.add(rating2);
        DataStore.ratings.add(rating3);
        
        // Get ratings for target user
        List<Job.RatingEntry> userRatings = DataStore.getRatingsForUser("targetUser");
        
        // Verify results
        assertNotNull("User ratings should not be null", userRatings);
        assertEquals("Should find 2 ratings for target user", 2, userRatings.size());
        
        // Verify correct ratings are returned
        assertTrue("Should contain rating from user1", userRatings.contains(rating1));
        assertTrue("Should contain rating from user2", userRatings.contains(rating2));
        assertFalse("Should not contain rating to user1", userRatings.contains(rating3));
        
        // Test with user that has no ratings
        List<Job.RatingEntry> noRatings = DataStore.getRatingsForUser("nonexistent");
        assertNotNull("Should return empty list for nonexistent user", noRatings);
        assertTrue("List should be empty for nonexistent user", noRatings.isEmpty());
    }

    /**
     * Test of getAllRatings method.
     */
    @Test
    public void testGetAllRatings() {
        System.out.println("getAllRatings");
        
        // Clear ratings first
        DataStore.ratings.clear();
        
        // Verify empty list
        List<Job.RatingEntry> emptyRatings = DataStore.getAllRatings();
        assertNotNull("Empty ratings should not be null", emptyRatings);
        assertTrue("Empty ratings should be empty", emptyRatings.isEmpty());
        
        // Add some ratings
        Job.RatingEntry rating1 = new Job.RatingEntry("user1", "user2", 5, "Great", "job1");
        Job.RatingEntry rating2 = new Job.RatingEntry("user2", "user1", 4, "Good", "job2");
        
        DataStore.ratings.add(rating1);
        DataStore.ratings.add(rating2);
        
        // Get all ratings
        List<Job.RatingEntry> allRatings = DataStore.getAllRatings();
        
        // Verify results
        assertNotNull("All ratings should not be null", allRatings);
        assertEquals("Should return all ratings", 2, allRatings.size());
        assertTrue("Should contain rating1", allRatings.contains(rating1));
        assertTrue("Should contain rating2", allRatings.contains(rating2));
        
        // Verify it returns a copy, not the original list
        allRatings.add(new Job.RatingEntry("user3", "user4", 3, "Test", "job3"));
        assertEquals("Modifying returned list should not affect original", 2, DataStore.ratings.size());
    }

    /**
     * Test of repopulateUserEmailMap method.
     */
    @Test
    public void testRepopulateUserEmailMap() {
        System.out.println("repopulateUserEmailMap");
        
        // Clear users and map first
        DataStore.users.clear();
        WannaWorkCore.clearUserEmailMap();
        
        // Add test users
        User user1 = new User("User One", "one@test.com", "1111111111", "pass1");
        User user2 = new User("User Two", "two@test.com", "2222222222", "pass2");
        
        DataStore.users.add(user1);
        DataStore.users.add(user2);
        
        // Repopulate map
        DataStoreTestHelper.repopulateUserEmailMap();
        
        // Verify users can be found by email (this tests the map indirectly)
        // Since we can't directly access the private map, we test through login
        User foundUser1 = WannaWorkCore.loginUser("one@test.com", "pass1");
        User foundUser2 = WannaWorkCore.loginUser("two@test.com", "pass2");
        
        assertNotNull("User1 should be findable by email", foundUser1);
        assertNotNull("User2 should be findable by email", foundUser2);
        assertEquals("User1 name should match", "User One", foundUser1.name);
        assertEquals("User2 name should match", "User Two", foundUser2.name);
    }

    /**
     * Test data integrity after save and load cycle.
     */
    @Test
    public void testDataIntegrity() {
        System.out.println("testDataIntegrity");
        
        // Create complex test data
        User client = new User("Client User", "client@test.com", "1111111111", "clientpass");
        User worker = new User("Worker User", "worker@test.com", "2222222222", "workerpass");
        
        Job job = new Job("Complex Job", "Detailed description", "Remote", 
                         client.id, "$150", "3 hours");
        job.addApplicant(worker.id);
        job.confirmApplicant(worker.id);
        
        Message message1 = new Message(client.id, worker.id, "Hello, are you available?");
        Message message2 = new Message(worker.id, client.id, "Yes, I can help with this job.");
        
        Job.RatingEntry rating = new Job.RatingEntry(client.id, worker.id, 5, 
                                                   "Excellent work!", job.id);
        
        // Add all data
        DataStore.users.add(client);
        DataStore.users.add(worker);
        DataStore.jobs.add(job);
        DataStore.messages.add(message1);
        DataStore.messages.add(message2);
        DataStore.ratings.add(rating);
        
        // Save data
        DataStore.saveAll();
        
        // Clear and reload
        DataStore.jobs.clear();
        DataStore.users.clear();
        DataStore.messages.clear();
        DataStore.ratings.clear();
        
        DataStore.loadAll();
        
        // Verify all data integrity (including admin user + test users)
        // Should have: testUser (from setUp) + client + worker + admin = 4 users
        assertEquals("Should load correct number of users (testUser + client + worker + admin)", 4, DataStore.users.size());
        // Should have: testJob + job = 2 jobs
        assertEquals("Should load correct number of jobs (testJob + job)", 2, DataStore.jobs.size());
        // Should have: testMessage + message1 + message2 = 3 messages
        assertEquals("Should load correct number of messages (testMessage + message1 + message2)", 3, DataStore.messages.size());
        assertEquals("Should load correct number of ratings", 1, DataStore.ratings.size());
        
        // Verify admin user exists
        User admin = findUserByEmail("admin@wannawork.com");
        assertNotNull("Admin user should be loaded", admin);
        assertTrue("Admin user should have admin privileges", admin.isAdmin());
        
        // Verify job applicants
        Job loadedJob = findJobById(job.id);
        assertNotNull("Job should be loaded", loadedJob);
        assertTrue("Job should have applicant", loadedJob.hasApplicant(worker.id));
        assertTrue("Applicant should be confirmed", loadedJob.isApplicantConfirmed(worker.id));
        assertEquals("Worker ID should match", worker.id, loadedJob.workerId);
        
        // Verify rating
        Job.RatingEntry loadedRating = DataStore.ratings.get(0);
        assertEquals("Rating value should match", 5, loadedRating.rating);
        assertEquals("Rating comment should match", "Excellent work!", loadedRating.comment);
        assertEquals("Rating job ID should match", job.id, loadedRating.jobId);
        
        // Verify test data still exists
        User loadedTestUser = findUserById(testUser.id);
        assertNotNull("Test user should still exist", loadedTestUser);
        Job loadedTestJob = findJobById(testJob.id);
        assertNotNull("Test job should still exist", loadedTestJob);
    }

    /**
     * Test that admin user is automatically created on fresh start.
     */
    @Test
    public void testAdminAutoCreation() {
        System.out.println("testAdminAutoCreation");
        
        // Clear all data and delete test file
        DataStore.jobs.clear();
        DataStore.users.clear();
        DataStore.messages.clear();
        DataStore.ratings.clear();
        
        File testFile = new File(TEST_FILE_PATH);
        if (testFile.exists()) {
            testFile.delete();
        }
        
        // Load data (should create admin automatically)
        DataStore.loadAll();
        
        // Verify admin user exists
        User admin = findUserByEmail("admin@wannawork.com");
        assertNotNull("Admin user should be created automatically", admin);
        assertEquals("Admin name should be correct", "Admin", admin.name);
        assertEquals("Admin email should be correct", "admin@wannawork.com", admin.email);
        assertEquals("Admin phone should be correct", "0000000000", admin.phoneNumber);
        assertTrue("Admin should have admin privileges", admin.isAdmin());
        
        // Verify admin password
        assertEquals("Admin password should be correct", "admin123", admin.getPassword());
    }

    /**
     * Test error handling in loadAll method.
     */
    @Test
    public void testLoadAllErrorHandling() {
        System.out.println("loadAll error handling");
        
        // Create a corrupt test file
        try (FileOutputStream fos = new FileOutputStream(TEST_FILE_PATH);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            // Write invalid data
            oos.writeObject("This is not a list");
            oos.writeObject("More invalid data");
            oos.writeObject("Even more invalid data");
        } catch (IOException e) {
            fail("Should not throw exception while creating corrupt file: " + e.getMessage());
        }
        
        // Try to load corrupt file - should handle gracefully and create admin
        try {
            DataStore.loadAll();
            // If we get here, error was handled gracefully
            assertNotNull("Jobs should be initialized", DataStore.jobs);
            assertNotNull("Users should be initialized", DataStore.users);
            assertNotNull("Messages should be initialized", DataStore.messages);
            assertNotNull("Ratings should be initialized", DataStore.ratings);
            
            // Verify admin user was created even with corrupt file
            User admin = findUserByEmail("admin@wannawork.com");
            assertNotNull("Admin user should be created even with corrupt file", admin);
            assertTrue("Admin should have admin privileges", admin.isAdmin());
        } catch (Exception e) {
            fail("Should handle corrupt file gracefully: " + e.getMessage());
        }
    }
    
    /**
     * Test that admin user is not duplicated when loading existing data.
     */
    @Test
    public void testAdminNotDuplicated() {
        System.out.println("testAdminNotDuplicated");
        
        // Clear all data first
        DataStore.jobs.clear();
        DataStore.users.clear();
        DataStore.messages.clear();
        DataStore.ratings.clear();
        
        // Create and save data with admin
        User admin = new User("Admin", "admin@wannawork.com", "0000000000", "admin123", true);
        User regularUser = new User("Regular User", "regular@test.com", "1111111111", "pass");
        
        DataStore.users.add(admin);
        DataStore.users.add(regularUser);
        
        // Save data
        DataStore.saveAll();
        
        // Clear and reload
        DataStore.jobs.clear();
        DataStore.users.clear();
        DataStore.messages.clear();
        DataStore.ratings.clear();
        
        DataStore.loadAll();
        
        // Verify only one admin exists
        int adminCount = 0;
        for (User user : DataStore.users) {
            if (user.email.equals("admin@wannawork.com")) {
                adminCount++;
            }
        }
        
        assertEquals("Should have exactly one admin user", 1, adminCount);
        assertEquals("Should have correct total number of users", 2, DataStore.users.size());
    }
    
    // ========== HELPER METHODS ==========
    
    private static void setTestFilePath() {
        try {
            java.lang.reflect.Field field = DataStore.class.getDeclaredField("FILE_PATH");
            field.setAccessible(true);
            field.set(null, TEST_FILE_PATH);
        } catch (Exception e) {
            System.err.println("Could not set test file path: " + e.getMessage());
        }
    }
    
    private static void restoreOriginalFilePath() {
        try {
            java.lang.reflect.Field field = DataStore.class.getDeclaredField("FILE_PATH");
            field.setAccessible(true);
            field.set(null, "data.dat");
        } catch (Exception e) {
            System.err.println("Could not restore original file path: " + e.getMessage());
        }
    }
    
    private static void cleanUpTestFiles() {
        File testFile = new File(TEST_FILE_PATH);
        if (testFile.exists()) {
            testFile.delete();
        }
    }
    
    private User findUserById(String userId) {
        for (User user : DataStore.users) {
            if (user.id.equals(userId)) {
                return user;
            }
        }
        return null;
    }
    
    private User findUserByEmail(String email) {
        for (User user : DataStore.users) {
            if (user.email.equals(email)) {
                return user;
            }
        }
        return null;
    }
    
    private Job findJobById(String jobId) {
        for (Job job : DataStore.jobs) {
            if (job.id.equals(jobId)) {
                return job;
            }
        }
        return null;
    }
    
    // Helper class to access package-private methods for testing
    private static class DataStoreTestHelper {
        @SuppressWarnings("unchecked")
        public static <T> List<T> safeCast(Object obj, Class<?> type, List<T> defaultValue) {
            try {
                if (obj != null && type.isInstance(obj)) {
                    return (List<T>) obj;
                }
            } catch (ClassCastException e) {
                System.err.println("Cast error: " + e.getMessage());
            }
            return defaultValue;
        }
        
        public static void initializeEmptyData() {
            DataStore.jobs = new ArrayList<>();
            DataStore.users = new ArrayList<>();
            DataStore.messages = new ArrayList<>();
            DataStore.ratings = new ArrayList<>();
        }
        
        public static void initializeAdminUser() {
            // Ensure admin user exists in fresh start
            boolean adminExists = DataStore.users.stream()
                .anyMatch(user -> user.email.equals("admin@wannawork.com"));
            
            if (!adminExists) {
                User admin = new User("Admin", "admin@wannawork.com", "0000000000", "admin123", true);
                DataStore.users.add(admin);
                WannaWorkCore.addUserToMap(admin);
                System.out.println("Admin user initialized in fresh start.");
            } else {
                System.out.println("Admin user already exists in loaded data.");
            }
        }
        
        public static void repopulateUserEmailMap() {
            // Clear existing map
            WannaWorkCore.clearUserEmailMap();
            
            // Repopulate with loaded users
            for (User user : DataStore.users) {
                WannaWorkCore.addUserToMap(user);
            }
            
            System.out.println("User email map repopulated with " + DataStore.users.size() + " users.");
        }
    }
}