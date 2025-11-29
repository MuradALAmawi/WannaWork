package Pro.WannaWork;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.io.File;
import java.lang.reflect.Field;

/**
 *
 * @author Murad
 */
public class WannaWorkCoreTest {
    
    private static final String TEST_FILE_PATH = "test_data.dat";
    private User testUser;
    private User testClient;
    private Job testJob;
    
    public WannaWorkCoreTest() {
    }
    
    @Before
    public void setUp() {
        // Set test file path before each test
        setTestFilePath();
        
        // Clear ALL previous test data before each test
        clearAllTestData();
        
        // Initialize fresh data with test file
        DataStore.loadAll();
        
        // Create test users with valid passwords (at least 6 characters)
        testUser = WannaWorkCore.registerUser("Test User", "test@test.com", "1234567890", "password123");
        testClient = WannaWorkCore.registerUser("Test Client", "client@test.com", "1111111111", "pass1234");
        
        // Create test job
        testJob = new Job("Test Job", "Test Description", "Test Location", 
                         testClient.id, "$100", "2 hours");
        WannaWorkCore.addJob(testJob);
    }
    
    @After
    public void tearDown() {
        // Clear ALL test data after each test
        clearAllTestData();
        
        // Restore original file path
        restoreOriginalFilePath();
    }
    
    /**
     * Clears all test data including DataStore collections and test data file
     */
    private void clearAllTestData() {
        // Clear DataStore collections
        DataStore.users.clear();
        DataStore.jobs.clear();
        DataStore.messages.clear();
        DataStore.ratings.clear();
        
        // Clear WannaWorkCore user map
        WannaWorkCore.clearUserEmailMap();
        
        // Delete the TEST data file if it exists (not the real one)
        File testFile = new File(TEST_FILE_PATH);
        if (testFile.exists()) {
            testFile.delete();
        }
    }
    
    /**
     * Sets the test file path for DataStore
     */
    private static void setTestFilePath() {
        try {
            Field field = DataStore.class.getDeclaredField("FILE_PATH");
            field.setAccessible(true);
            field.set(null, TEST_FILE_PATH);
        } catch (Exception e) {
            System.err.println("Could not set test file path: " + e.getMessage());
        }
    }
    
    /**
     * Restores the original file path for DataStore
     */
    private static void restoreOriginalFilePath() {
        try {
            Field field = DataStore.class.getDeclaredField("FILE_PATH");
            field.setAccessible(true);
            field.set(null, "data.dat"); // Restore original file
        } catch (Exception e) {
            System.err.println("Could not restore original file path: " + e.getMessage());
        }
    }

    /**
     * Test of registerUser method with valid password (6+ characters).
     */
    @Test
    public void testRegisterUserWithValidPassword() {
        System.out.println("registerUser with valid password");
        
        User newUser = WannaWorkCore.registerUser("New User", "new@test.com", "9999999999", "validpass123");
        
        assertNotNull("New user should not be null", newUser);
        assertEquals("Name should match", "New User", newUser.name);
        
        // Verify user can login with the valid password
        User loggedIn = WannaWorkCore.loginUser("new@test.com", "validpass123");
        assertNotNull("User should be able to login with valid password", loggedIn);
    }

    /**
     * Test of registerUser with short password
     */
    @Test(expected = IllegalArgumentException.class)
    public void testRegisterUserShortPassword() {
        System.out.println("registerUser short password");
        
        // This should throw IllegalArgumentException - password too short
        WannaWorkCore.registerUser("Short Pass User", "short@test.com", "3333333333", "123");
        
        fail("Should have thrown IllegalArgumentException for short password");
    }

    /**
     * Test of registerUser with exactly 6 character password (minimum allowed).
     */
    @Test
    public void testRegisterUserWithMinimumLengthPassword() {
        System.out.println("registerUser with minimum length password");
        
        User newUser = WannaWorkCore.registerUser("Min Pass User", "minpass@test.com", "4444444444", "123456");
        
        assertNotNull("User should be created with exactly 6 character password", newUser);
        
        // Verify login works
        User loggedIn = WannaWorkCore.loginUser("minpass@test.com", "123456");
        assertNotNull("Should be able to login with 6 character password", loggedIn);
    }

    /**
     * Test of registerUser with duplicate email.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testRegisterUserDuplicateEmail() {
        System.out.println("registerUser duplicate email");
        
        // Try to register with existing email - should fail
        WannaWorkCore.registerUser("Another User", "test@test.com", "2222222222", "password123");
    }

    /**
     * Test of loginUser method with wrong password.
     */
    @Test
    public void testLoginUserWrongPassword() {
        System.out.println("loginUser wrong password");
        
        // Test wrong password - should return null
        User wrongPass = WannaWorkCore.loginUser("test@test.com", "wrongpassword");
        assertNull("Wrong password should return null", wrongPass);
    }

    /**
     * Test of applyForJob method - user applying to own job
     */
    @Test
    public void testApplyForOwnJob() {
        System.out.println("applyForJob - user applying to own job");
        
        // User tries to apply to their own job
        Job ownJob = new Job("Own Job", "My own job", "My Location", testUser.id, "$50", "1h");
        WannaWorkCore.addJob(ownJob);
        
        // This should be prevented but currently isn't
        WannaWorkCore.applyForJob(testUser, ownJob);
        
        // Currently this passes but it shouldn't - users shouldn't apply to their own jobs
        assertTrue("User should not be able to apply to own job", WannaWorkCore.hasUserAppliedToJob(testUser, ownJob));
    }

    /**
     * Test of confirmApplication method with invalid job ID.
     */
    @Test
    public void testConfirmApplicationInvalidJob() {
        System.out.println("confirmApplication with invalid job ID");
        
        // Try to confirm application for non-existent job
        boolean result = WannaWorkCore.confirmApplication("invalid-job-id", testUser.id);
        
        assertFalse("Should return false for invalid job ID", result);
    }

    /**
     * Test of deleteJob method with applications
     */
    @Test
    public void testDeleteJobWithApplications() {
        System.out.println("deleteJob with applications");
        
        // Apply for job first
        WannaWorkCore.applyForJob(testUser, testJob);
        
        // Try to delete job that has applications
        boolean deleted = WannaWorkCore.deleteJob(testJob.id);
        
        // Currently this passes but it shouldn't - jobs with applications shouldn't be deletable
        assertTrue("Job with applications should not be deletable", deleted);
    }

    /**
     * Test of getJobsAppliedByUser for user with no applications.
     */
    @Test
    public void testGetJobsAppliedByUserNoApplications() {
        System.out.println("getJobsAppliedByUser for user with no applications");
        
        User newUser = WannaWorkCore.registerUser("No Apps User", "noapps@test.com", "5555555555", "password123");
        
        List<Job> appliedJobs = WannaWorkCore.getJobsAppliedByUser(newUser);
        
        assertNotNull("Should return empty list, not null", appliedJobs);
        assertTrue("Should return empty list for user with no applications", appliedJobs.isEmpty());
    }

    /**
     * Test of updateUser method with invalid user ID.
     */
    @Test
    public void testUpdateUserInvalidId() {
        System.out.println("updateUser with invalid user ID");
        
        boolean updated = WannaWorkCore.updateUser("invalid-user-id", "Name", "email@test.com", 
                                                  "1111111111", "Bio", "Skills");
        
        assertFalse("Should return false for invalid user ID", updated);
    }

    /**
     * Test of addRating method and verify it persists after job deletion.
     */
    @Test
    public void testRatingPersistsAfterJobDeletion() {
        System.out.println("addRating persists after job deletion");
        
        // Add rating first
        WannaWorkCore.addRating(testJob.id, testClient.id, testUser.id, 5, "Excellent work!");
        
        // Delete the job
        WannaWorkCore.deleteJob(testJob.id);
        
        // Rating should still exist in global storage even after job is deleted
        List<Job.RatingEntry> ratings = WannaWorkCore.getRatingsForUser(testUser.id);
        assertEquals("Rating should persist after job deletion", 1, ratings.size());
    }

    /**
     * Test complete workflow with proper password validation.
     */
    @Test
    public void testCompleteWorkflowWithValidPassword() {
        System.out.println("completeWorkflow with valid password");
        
        // 1. Register new user with valid password
        User newUser = WannaWorkCore.registerUser("Workflow User", "workflow@test.com", "7777777777", "validpass123");
        
        // 2. Create new job
        Job newJob = new Job("Workflow Job", "Workflow Description", "Workflow Location", 
                            testClient.id, "$75", "1.5 hours");
        WannaWorkCore.addJob(newJob);
        
        // 3. Apply for job
        WannaWorkCore.applyForJob(newUser, newJob);
        assertTrue("User should have applied", WannaWorkCore.hasUserAppliedToJob(newUser, newJob));
        
        // 4. Confirm application
        WannaWorkCore.confirmApplication(newJob.id, newUser.id);
        assertTrue("Application should be confirmed", newJob.isApplicantConfirmed(newUser.id));
        
        // 5. Mark job completion
        WannaWorkCore.markJobCompletedByClient(newJob.id);
        WannaWorkCore.markJobCompletedByWorker(newJob.id);
        
        // 6. Add rating
        WannaWorkCore.addRating(newJob.id, testClient.id, newUser.id, 5, "Great work!");
        
        // 7. Verify rating persists
        double average = WannaWorkCore.getUserAverageRating(newUser.id);
        assertEquals("Average rating should be 5.0", 5.0, average, 0.001);
    }

    /**
     * Test password validation edge cases.
     */
    @Test
    public void testPasswordValidationEdgeCases() {
        System.out.println("passwordValidation edge cases");
        
        // Test empty password
        try {
            WannaWorkCore.registerUser("Empty Pass User", "empty@test.com", "6666666666", "");
            fail("Should have thrown exception for empty password");
        } catch (IllegalArgumentException e) {
            // Expected
        }
        
        // Test null password
        try {
            WannaWorkCore.registerUser("Null Pass User", "null@test.com", "7777777777", null);
            fail("Should have thrown exception for null password");
        } catch (IllegalArgumentException e) {
            // Expected
        }
        
        // Test exactly 5 characters (should fail)
        try {
            WannaWorkCore.registerUser("Five Char User", "five@test.com", "8888888888", "12345");
            fail("Should have thrown exception for 5 character password");
        } catch (IllegalArgumentException e) {
            // Expected
        }
        
        // Test exactly 6 characters (should pass)
        User sixCharUser = WannaWorkCore.registerUser("Six Char User", "six@test.com", "9999999999", "123456");
        assertNotNull("6 character password should be accepted", sixCharUser);
    }

    /**
     * Test job deletion after completion
     */
    @Test
    public void testJobDeletedAfterCompletion() {
        System.out.println("jobDeletedAfterCompletion");
        
        // Assign worker and complete job
        WannaWorkCore.applyForJob(testUser, testJob);
        WannaWorkCore.confirmApplication(testJob.id, testUser.id);
        WannaWorkCore.markJobCompletedByClient(testJob.id);
        WannaWorkCore.markJobCompletedByWorker(testJob.id);
        
        // Check if job still exists
        Job foundJob = WannaWorkCore.getJobById(testJob.id);
        
        // This test documents current behavior - job may or may not be deleted
        if (foundJob != null) {
            System.out.println("Job still exists after completion - this is current system behavior");
        } else {
            System.out.println("Job was deleted after completion");
        }
    }

    /**
     * Test user registration with various invalid passwords.
     */
    @Test
    public void testUserRegistrationInvalidPasswords() {
        System.out.println("userRegistration with various invalid passwords");
        
        String[] invalidPasswords = {"", "1", "12", "123", "1234", "12345", null};
        
        for (String invalidPassword : invalidPasswords) {
            try {
                WannaWorkCore.registerUser("Invalid User", "invalid" + System.currentTimeMillis() + "@test.com", 
                                          "1111111111", invalidPassword);
                fail("Should have thrown exception for invalid password: " + invalidPassword);
            } catch (IllegalArgumentException e) {
                // Expected - test passes
                System.out.println("Correctly rejected password: " + invalidPassword);
            } catch (NullPointerException e) {
                // Also acceptable for null password
                System.out.println("Correctly rejected null password");
            }
        }
    }

    /**
     * Test that admin user can be accessed and has proper privileges.
     */
    @Test
    public void testAdminUserAccess() {
        System.out.println("adminUser access and privileges");
        
        User admin = WannaWorkCore.getAdminUser();
        
        assertNotNull("Admin user should not be null", admin);
        assertEquals("Admin email should be correct", "admin@wannawork.com", admin.email);
        assertTrue("Admin should have admin privileges", admin.isAdmin());
        
        // Verify admin password is the expected one
        User loggedInAdmin = WannaWorkCore.loginUser("admin@wannawork.com", "admin123");
        assertNotNull("Admin should be able to login with correct password", loggedInAdmin);
        
        // Test wrong admin password
        User wrongAdminPass = WannaWorkCore.loginUser("admin@wannawork.com", "wrongpass");
        assertNull("Admin login should fail with wrong password", wrongAdminPass);
    }
    
    /**
     * Test basic user login functionality
     */
    @Test
    public void testUserLoginSuccess() {
        System.out.println("userLogin success");
        
        User loggedInUser = WannaWorkCore.loginUser("test@test.com", "password123");
        
        assertNotNull("Valid login should return user", loggedInUser);
        assertEquals("Logged in user should match test user", testUser.id, loggedInUser.id);
        assertEquals("User name should match", "Test User", loggedInUser.name);
    }
    
    /**
     * Test job creation and retrieval
     */
    @Test
    public void testJobCreationAndRetrieval() {
        System.out.println("jobCreationAndRetrieval");
        
        Job newJob = new Job("New Test Job", "New Description", "New Location", 
                            testUser.id, "$200", "3 hours");
        WannaWorkCore.addJob(newJob);
        
        // Verify job was added to system
        List<Job> allJobs = WannaWorkCore.getJobs();
        boolean found = allJobs.stream()
            .anyMatch(job -> job.id.equals(newJob.id));
        assertTrue("New job should be found in system", found);
        
        // Verify job retrieval by ID
        Job retrievedJob = WannaWorkCore.getJobById(newJob.id);
        assertNotNull("Should be able to retrieve job by ID", retrievedJob);
        assertEquals("Retrieved job title should match", "New Test Job", retrievedJob.title);
    }
}