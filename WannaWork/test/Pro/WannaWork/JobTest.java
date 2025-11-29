package Pro.WannaWork;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author Murad
 */
public class JobTest {
    
    private Job job;
    private String clientId;
    private String workerId;
    
    public JobTest() {
    }
    
    @Before
    public void setUp() {
        clientId = "client-123";
        workerId = "worker-456";
        job = new Job("Test Job", "Test Description", "Test Location", 
                     clientId, "$100", "2 hours");
    }
    
    @After
    public void tearDown() {
        job = null;
    }

    /**
     * Test of Job constructor and basic properties.
     */
    @Test
    public void testJobCreation() {
        System.out.println("Job creation");
        
        assertNotNull("Job ID should not be null", job.id);
        assertEquals("Title should match", "Test Job", job.title);
        assertEquals("Description should match", "Test Description", job.description);
        assertEquals("Location should match", "Test Location", job.location);
        assertEquals("Client ID should match", clientId, job.clientId);
        assertEquals("Expected payment should match", "$100", job.expectedPayment);
        assertEquals("Expected time should match", "2 hours", job.expectedTime);
        
        assertNull("Worker ID should be null initially", job.workerId);
        assertFalse("Job should not be confirmed initially", job.confirmed);
        assertFalse("Job should not be completed by client initially", job.completedByClient);
        assertFalse("Job should not be completed by worker initially", job.completedByWorker);
        assertFalse("Job should not be fully completed initially", job.fullyCompleted);
        
        assertNotNull("Created at should not be null", job.createdAt);
        assertTrue("Created at should be recent", 
                  job.createdAt.isAfter(LocalDateTime.now().minusMinutes(1)));
    }

    /**
     * Test of addApplicant method.
     */
    @Test
    public void testAddApplicant() {
        System.out.println("addApplicant");
        
        // Test adding first applicant
        job.addApplicant(workerId);
        assertTrue("Job should have applicant", job.hasApplicant(workerId));
        assertEquals("Should have one applicant", 1, job.getApplicantIds().size());
        assertTrue("Applicant list should contain worker ID", job.getApplicantIds().contains(workerId));
        
        // Test adding duplicate applicant
        job.addApplicant(workerId);
        assertEquals("Should not add duplicate applicant", 1, job.getApplicantIds().size());
        
        // Test adding multiple applicants
        String workerId2 = "worker-789";
        job.addApplicant(workerId2);
        assertEquals("Should have two applicants", 2, job.getApplicantIds().size());
        assertTrue("Should contain first worker", job.hasApplicant(workerId));
        assertTrue("Should contain second worker", job.hasApplicant(workerId2));
    }

    /**
     * Test of removeApplicant method.
     */
    @Test
    public void testRemoveApplicant() {
        System.out.println("removeApplicant");
        
        // Add applicants first
        job.addApplicant(workerId);
        String workerId2 = "worker-789";
        job.addApplicant(workerId2);
        
        assertEquals("Should have two applicants initially", 2, job.getApplicantIds().size());
        
        // Remove one applicant
        job.removeApplicant(workerId);
        assertFalse("Should not have first worker after removal", job.hasApplicant(workerId));
        assertTrue("Should still have second worker", job.hasApplicant(workerId2));
        assertEquals("Should have one applicant after removal", 1, job.getApplicantIds().size());
        
        // Remove non-existent applicant
        job.removeApplicant("non-existent-id");
        assertEquals("Should not change when removing non-existent applicant", 1, job.getApplicantIds().size());
    }

    /**
     * Test of getApplicantIds method.
     */
    @Test
    public void testGetApplicantIds() {
        System.out.println("getApplicantIds");
        
        // Test empty list
        List<String> emptyApplicants = job.getApplicantIds();
        assertNotNull("Empty applicant list should not be null", emptyApplicants);
        assertTrue("Empty applicant list should be empty", emptyApplicants.isEmpty());
        
        // Test with applicants
        job.addApplicant(workerId);
        String workerId2 = "worker-789";
        job.addApplicant(workerId2);
        
        List<String> applicants = job.getApplicantIds();
        assertEquals("Should return correct number of applicants", 2, applicants.size());
        assertTrue("Should contain first worker", applicants.contains(workerId));
        assertTrue("Should contain second worker", applicants.contains(workerId2));
        
        // Test that returned list is a copy
        applicants.add("new-worker");
        assertEquals("Modifying returned list should not affect original", 2, job.getApplicantIds().size());
    }

    /**
     * Test of hasApplicant method.
     */
    @Test
    public void testHasApplicant() {
        System.out.println("hasApplicant");
        
        // Test when no applicants
        assertFalse("Should not have applicant when empty", job.hasApplicant(workerId));
        
        // Test when applicant exists
        job.addApplicant(workerId);
        assertTrue("Should have applicant after adding", job.hasApplicant(workerId));
        
        // Test with different ID
        assertFalse("Should not have different applicant ID", job.hasApplicant("different-id"));
        
        // Test after removal
        job.removeApplicant(workerId);
        assertFalse("Should not have applicant after removal", job.hasApplicant(workerId));
    }

    /**
     * Test of confirmApplicant method.
     */
    @Test
    public void testConfirmApplicant() {
        System.out.println("confirmApplicant");
        
        // Add applicant first
        job.addApplicant(workerId);
        
        // Confirm applicant
        job.confirmApplicant(workerId);
        
        assertTrue("Applicant should be confirmed", job.isApplicantConfirmed(workerId));
        assertEquals("Worker ID should be set", workerId, job.workerId);
        assertEquals("Should have one confirmed applicant", 1, job.getConfirmedApplicantIds().size());
        assertTrue("Confirmed applicant list should contain worker ID", 
                  job.getConfirmedApplicantIds().contains(workerId));
        
        // Test confirming non-existent applicant
        job.confirmApplicant("non-existent-id");
        assertEquals("Worker ID should not change when confirming non-existent applicant", 
                    workerId, job.workerId);
        assertEquals("Confirmed applicants count should not change", 
                    1, job.getConfirmedApplicantIds().size());
    }

    /**
     * Test of isApplicantConfirmed method.
     */
    @Test
    public void testIsApplicantConfirmed() {
        System.out.println("isApplicantConfirmed");
        
        // Test when no applicants
        assertFalse("Non-existent applicant should not be confirmed", 
                   job.isApplicantConfirmed(workerId));
        
        // Test when applicant exists but not confirmed
        job.addApplicant(workerId);
        assertFalse("Applicant should not be confirmed before confirmation", 
                   job.isApplicantConfirmed(workerId));
        
        // Test after confirmation
        job.confirmApplicant(workerId);
        assertTrue("Applicant should be confirmed after confirmation", 
                  job.isApplicantConfirmed(workerId));
        
        // Test with different ID
        assertFalse("Different applicant ID should not be confirmed", 
                   job.isApplicantConfirmed("different-id"));
    }

    /**
     * Test of getConfirmedApplicantIds method.
     */
    @Test
    public void testGetConfirmedApplicantIds() {
        System.out.println("getConfirmedApplicantIds");
        
        // Test empty confirmed applicants
        List<String> emptyConfirmed = job.getConfirmedApplicantIds();
        assertNotNull("Empty confirmed list should not be null", emptyConfirmed);
        assertTrue("Empty confirmed list should be empty", emptyConfirmed.isEmpty());
        
        // Add and confirm applicants
        job.addApplicant(workerId);
        String workerId2 = "worker-789";
        job.addApplicant(workerId2);
        
        job.confirmApplicant(workerId);
        
        List<String> confirmed = job.getConfirmedApplicantIds();
        assertEquals("Should have one confirmed applicant", 1, confirmed.size());
        assertTrue("Should contain confirmed worker", confirmed.contains(workerId));
        assertFalse("Should not contain unconfirmed worker", confirmed.contains(workerId2));
        
        // Test that returned list is a copy
        confirmed.add("new-worker");
        assertEquals("Modifying returned list should not affect original", 
                    1, job.getConfirmedApplicantIds().size());
    }

    /**
     * Test of RatingEntry constructor and properties.
     */
    @Test
    public void testRatingEntryCreation() {
        System.out.println("RatingEntry creation");
        
        // Test basic constructor
        Job.RatingEntry rating = new Job.RatingEntry("user1", "user2", 5, "Great work!");
        
        assertNotNull("Rating ID should not be null", rating.id);
        assertEquals("From user ID should match", "user1", rating.fromUserId);
        assertEquals("To user ID should match", "user2", rating.toUserId);
        assertEquals("Rating value should match", 5, rating.rating);
        assertEquals("Comment should match", "Great work!", rating.comment);
        assertEquals("Job ID should be empty by default", "", rating.jobId);
        assertTrue("Timestamp should be recent", 
                  rating.timestamp > System.currentTimeMillis() - 1000);
        
        // Test constructor with job ID
        Job.RatingEntry ratingWithJob = new Job.RatingEntry("user1", "user2", 4, "Good job", "job-123");
        assertEquals("Job ID should match", "job-123", ratingWithJob.jobId);
    }

    /**
     * Test of addRating method.
     */
    @Test
    public void testAddRating() {
        System.out.println("addRating");
        
        // Add first rating
        job.addRating("user1", "user2", 5, "Excellent work!");
        
        List<Job.RatingEntry> ratings = job.getAllRatings();
        assertEquals("Should have one rating", 1, ratings.size());
        
        Job.RatingEntry addedRating = ratings.get(0);
        assertEquals("From user ID should match", "user1", addedRating.fromUserId);
        assertEquals("To user ID should match", "user2", addedRating.toUserId);
        assertEquals("Rating value should match", 5, addedRating.rating);
        assertEquals("Comment should match", "Excellent work!", addedRating.comment);
        
        // Add second rating
        job.addRating("user3", "user2", 4, "Good work!");
        assertEquals("Should have two ratings", 2, job.getAllRatings().size());
    }

    /**
     * Test of getRatingsForUser method.
     */
    @Test
    public void testGetRatingsForUser() {
        System.out.println("getRatingsForUser");
        
        // Add ratings for different users
        job.addRating("user1", "targetUser", 5, "Excellent");
        job.addRating("user2", "targetUser", 4, "Good");
        job.addRating("targetUser", "user1", 3, "Average");
        job.addRating("user3", "otherUser", 2, "Poor");
        
        // Get ratings for target user
        List<Job.RatingEntry> targetRatings = job.getRatingsForUser("targetUser");
        assertEquals("Should find 2 ratings for target user", 2, targetRatings.size());
        
        // Verify correct ratings are returned
        for (Job.RatingEntry rating : targetRatings) {
            assertEquals("All ratings should be for target user", "targetUser", rating.toUserId);
        }
        
        // Test with user that has no ratings
        List<Job.RatingEntry> noRatings = job.getRatingsForUser("nonexistent");
        assertNotNull("Should return empty list for non-existent user", noRatings);
        assertTrue("List should be empty for non-existent user", noRatings.isEmpty());
    }

    /**
     * Test of getAverageRatingForUser method.
     */
    @Test
    public void testGetAverageRatingForUser() {
        System.out.println("getAverageRatingForUser");
        
        // Test with no ratings
        double noRatingAverage = job.getAverageRatingForUser("user1");
        assertEquals("Average should be 0.0 when no ratings", 0.0, noRatingAverage, 0.001);
        
        // Add ratings
        job.addRating("user2", "user1", 5, "Excellent");
        job.addRating("user3", "user1", 3, "Average");
        job.addRating("user4", "user1", 4, "Good");
        
        double average = job.getAverageRatingForUser("user1");
        assertEquals("Average should be calculated correctly", 4.0, average, 0.001);
        
        // Add more ratings
        job.addRating("user5", "user1", 2, "Poor");
        job.addRating("user6", "user1", 5, "Excellent");
        
        average = job.getAverageRatingForUser("user1");
        assertEquals("Average should update correctly", 3.8, average, 0.001);
        
        // Test for user with no ratings
        double otherAverage = job.getAverageRatingForUser("otherUser");
        assertEquals("Average should be 0.0 for user with no ratings", 0.0, otherAverage, 0.001);
    }

    /**
     * Test of getAllRatings method.
     */
    @Test
    public void testGetAllRatings() {
        System.out.println("getAllRatings");
        
        // Test empty ratings
        List<Job.RatingEntry> emptyRatings = job.getAllRatings();
        assertNotNull("Empty ratings should not be null", emptyRatings);
        assertTrue("Empty ratings should be empty", emptyRatings.isEmpty());
        
        // Add ratings
        job.addRating("user1", "user2", 5, "Great");
        job.addRating("user2", "user1", 4, "Good");
        
        List<Job.RatingEntry> allRatings = job.getAllRatings();
        assertEquals("Should return all ratings", 2, allRatings.size());
        
        // Test that returned list is a copy
        allRatings.add(new Job.RatingEntry("user3", "user4", 3, "Test"));
        assertEquals("Modifying returned list should not affect original", 
                    2, job.getAllRatings().size());
    }

    /**
     * Test of assignWorker method.
     */
    @Test
    public void testAssignWorker() {
        System.out.println("assignWorker");
        
        // Assign worker
        job.assignWorker(workerId);
        
        assertEquals("Worker ID should be set", workerId, job.workerId);
        assertFalse("Job should not be confirmed after assignment", job.confirmed);
        
        // Test assigning when worker already exists
        job.assignWorker("different-worker");
        assertEquals("Worker ID should not change when reassigning", workerId, job.workerId);
    }

    /**
     * Test of confirmJobCompletion method.
     */
    @Test
    public void testConfirmJobCompletion() {
        System.out.println("confirmJobCompletion");
        
        // Confirm job completion
        job.confirmJobCompletion();
        
        assertTrue("Job should be confirmed", job.confirmed);
    }

    /**
     * Test of markCompletedByClient and markCompletedByWorker methods.
     */
    @Test
    public void testJobCompletionFlow() {
        System.out.println("jobCompletionFlow");
        
        // Client marks completion
        job.markCompletedByClient();
        assertTrue("Job should be completed by client", job.completedByClient);
        assertFalse("Job should not be completed by worker yet", job.completedByWorker);
        assertFalse("Job should not be fully completed yet", job.fullyCompleted);
        assertFalse("Job should not be confirmed yet", job.confirmed);
        
        // Worker marks completion
        job.markCompletedByWorker();
        assertTrue("Job should be completed by worker", job.completedByWorker);
        assertTrue("Job should be fully completed", job.fullyCompleted);
        assertTrue("Job should be confirmed", job.confirmed);
        
        // Test in reverse order
        Job job2 = new Job("Job 2", "Desc", "Loc", clientId, "$50", "1h");
        job2.markCompletedByWorker();
        assertTrue("Job should be completed by worker", job2.completedByWorker);
        assertFalse("Job should not be completed by client yet", job2.completedByClient);
        assertFalse("Job should not be fully completed yet", job2.fullyCompleted);
        
        job2.markCompletedByClient();
        assertTrue("Job should be fully completed", job2.fullyCompleted);
        assertTrue("Job should be confirmed", job2.confirmed);
    }

    /**
     * Test of isFullyCompleted method.
     */
    @Test
    public void testIsFullyCompleted() {
        System.out.println("isFullyCompleted");
        
        // Test initial state
        assertFalse("Job should not be fully completed initially", job.isFullyCompleted());
        
        // Test after client completion only
        job.markCompletedByClient();
        assertFalse("Job should not be fully completed with only client", job.isFullyCompleted());
        
        // Test after worker completion only
        Job job2 = new Job("Job 2", "Desc", "Loc", clientId, "$50", "1h");
        job2.markCompletedByWorker();
        assertFalse("Job should not be fully completed with only worker", job2.isFullyCompleted());
        
        // Test after both completions
        job.markCompletedByWorker();
        assertTrue("Job should be fully completed after both", job.isFullyCompleted());
    }

    /**
     * Test of toString method.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        
        // Test open job
        String openJobString = job.toString();
        assertNotNull("toString should not return null", openJobString);
        assertTrue("Should contain title", openJobString.contains("Test Job"));
        assertTrue("Should contain location", openJobString.contains("Test Location"));
        assertTrue("Should contain payment", openJobString.contains("$100"));
        assertTrue("Should contain time", openJobString.contains("2 hours"));
        assertTrue("Should indicate open status", openJobString.contains("Open"));
        
        // Test assigned job
        job.assignWorker(workerId);
        String assignedJobString = job.toString();
        assertTrue("Should indicate assigned status", assignedJobString.contains("Assigned"));
        
        // Test completed job
        job.confirmJobCompletion();
        String completedJobString = job.toString();
        assertTrue("Should indicate completed status", completedJobString.contains("Completed"));
    }

    /**
     * Test job status transitions.
     */
    @Test
    public void testJobStatusTransitions() {
        System.out.println("jobStatusTransitions");
        
        // Initial state
        assertNull("Worker should be null initially", job.workerId);
        assertFalse("Job should not be confirmed initially", job.confirmed);
        
        // Add and confirm applicant
        job.addApplicant(workerId);
        job.confirmApplicant(workerId);
        
        assertEquals("Worker should be set after confirmation", workerId, job.workerId);
        assertFalse("Job should not be confirmed yet", job.confirmed);
        
        // Complete job
        job.markCompletedByClient();
        job.markCompletedByWorker();
        
        assertTrue("Job should be fully completed", job.fullyCompleted);
        assertTrue("Job should be confirmed", job.confirmed);
    }

    /**
     * Test multiple applicants scenario.
     */
    @Test
    public void testMultipleApplicants() {
        System.out.println("multipleApplicants");
        
        String worker1 = "worker-1";
        String worker2 = "worker-2";
        String worker3 = "worker-3";
        
        // Add multiple applicants
        job.addApplicant(worker1);
        job.addApplicant(worker2);
        job.addApplicant(worker3);
        
        assertEquals("Should have three applicants", 3, job.getApplicantIds().size());
        assertTrue("Should contain worker1", job.hasApplicant(worker1));
        assertTrue("Should contain worker2", job.hasApplicant(worker2));
        assertTrue("Should contain worker3", job.hasApplicant(worker3));
        
        // Confirm one applicant
        job.confirmApplicant(worker2);
        
        assertTrue("Worker2 should be confirmed", job.isApplicantConfirmed(worker2));
        assertFalse("Worker1 should not be confirmed", job.isApplicantConfirmed(worker1));
        assertFalse("Worker3 should not be confirmed", job.isApplicantConfirmed(worker3));
        assertEquals("Worker ID should be set to confirmed worker", worker2, job.workerId);
        
        // Remove unconfirmed applicant
        job.removeApplicant(worker1);
        assertFalse("Worker1 should be removed", job.hasApplicant(worker1));
        assertTrue("Worker2 should still exist", job.hasApplicant(worker2));
        assertTrue("Worker3 should still exist", job.hasApplicant(worker3));
    }

    /**
     * Test rating statistics.
     */
    @Test
    public void testRatingStatistics() {
        System.out.println("ratingStatistics");
        
        // Add various ratings for a user
        job.addRating("user1", "targetUser", 5, "Excellent");
        job.addRating("user2", "targetUser", 4, "Good");
        job.addRating("user3", "targetUser", 3, "Average");
        job.addRating("user4", "targetUser", 5, "Great");
        job.addRating("user5", "targetUser", 2, "Poor");
        
        // Calculate average
        double average = job.getAverageRatingForUser("targetUser");
        assertEquals("Average should be calculated correctly", 3.8, average, 0.001);
        
        // Get ratings for user
        List<Job.RatingEntry> userRatings = job.getRatingsForUser("targetUser");
        assertEquals("Should find all ratings for target user", 5, userRatings.size());
        
        // Verify all ratings are for the correct user
        for (Job.RatingEntry rating : userRatings) {
            assertEquals("All ratings should be for target user", "targetUser", rating.toUserId);
        }
    }

    /**
     * Test job completion edge cases.
     */
    @Test
    public void testJobCompletionEdgeCases() {
        System.out.println("jobCompletionEdgeCases");
        
        // Test marking completion multiple times
        job.markCompletedByClient();
        job.markCompletedByClient(); // Second time
        assertTrue("Job should still be completed by client", job.completedByClient);
        
        job.markCompletedByWorker();
        job.markCompletedByWorker(); // Second time
        assertTrue("Job should still be completed by worker", job.completedByWorker);
        assertTrue("Job should be fully completed", job.fullyCompleted);
        
        // Test new job after completion
        Job newJob = new Job("New Job", "Desc", "Loc", clientId, "$75", "1.5h");
        assertFalse("New job should not be completed", newJob.isFullyCompleted());
        
        // Test partial completion
        newJob.markCompletedByClient();
        assertFalse("Job should not be fully completed with only client", newJob.isFullyCompleted());
        
        newJob.markCompletedByWorker();
        assertTrue("Job should be fully completed after both", newJob.isFullyCompleted());
    }
}