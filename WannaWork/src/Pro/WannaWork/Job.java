package Pro.WannaWork;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Job implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String id;
    public String title;
    public String description;
    public String location;
    public String clientId;
    public String workerId;
    public boolean confirmed = false;
    public LocalDateTime createdAt;
    public String expectedPayment;
    public String expectedTime;
    public boolean completedByClient = false;
    public boolean completedByWorker = false;
    public boolean fullyCompleted = false;
    
    // Application management - stored as list of applicant IDs with confirmation status
    private List<String> applicantIds = new ArrayList<>();
    private List<String> confirmedApplicantIds = new ArrayList<>();
    
    // Rating management - stored as list of rating entries
    private List<RatingEntry> ratings = new ArrayList<>();

    public Job(String title, String description, String location, String clientId, String expectedPayment, String expectedTime) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.location = location;
        this.clientId = clientId;
        this.workerId = null;
        this.createdAt = LocalDateTime.now();
        this.expectedPayment = expectedPayment;
        this.expectedTime = expectedTime;
    }

    // Application management methods
    public void addApplicant(String userId) {
        if (!applicantIds.contains(userId)) {
            applicantIds.add(userId);
        }
    }

    public void removeApplicant(String userId) {
        applicantIds.remove(userId);
    }

    public List<String> getApplicantIds() {
        return new ArrayList<>(applicantIds);
    }

    public boolean hasApplicant(String userId) {
        return applicantIds.contains(userId);
    }

    public void confirmApplicant(String userId) {
        if (applicantIds.contains(userId) && !confirmedApplicantIds.contains(userId)) {
            confirmedApplicantIds.add(userId);
            this.workerId = userId;
        }
    }

    public boolean isApplicantConfirmed(String userId) {
        return confirmedApplicantIds.contains(userId);
    }

    public List<String> getConfirmedApplicantIds() {
        return new ArrayList<>(confirmedApplicantIds);
    }

    // Rating management methods
   public static class RatingEntry implements Serializable {
        private static final long serialVersionUID = 1L;
        public final String id;
        public final String fromUserId;
        public final String toUserId;
        public final int rating; // 1-5 stars
        public final String comment;
        public final long timestamp;
        public final String jobId; // Add jobId to track which job the rating is for

        public RatingEntry(String fromUserId, String toUserId, int rating, String comment) {
            this.id = UUID.randomUUID().toString();
            this.fromUserId = fromUserId;
            this.toUserId = toUserId;
            this.rating = rating;
            this.comment = comment;
            this.timestamp = System.currentTimeMillis();
            this.jobId = ""; // Default empty, can be set separately if needed
        }

        public RatingEntry(String fromUserId, String toUserId, int rating, String comment, String jobId) {
            this.id = UUID.randomUUID().toString();
            this.fromUserId = fromUserId;
            this.toUserId = toUserId;
            this.rating = rating;
            this.comment = comment;
            this.timestamp = System.currentTimeMillis();
            this.jobId = jobId;
        }
    }

    public void addRating(String fromUserId, String toUserId, int rating, String comment) {
        RatingEntry ratingEntry = new RatingEntry(fromUserId, toUserId, rating, comment);
        ratings.add(ratingEntry);
    }

    public List<RatingEntry> getRatingsForUser(String userId) {
        List<RatingEntry> userRatings = new ArrayList<>();
        for (RatingEntry rating : ratings) {
            if (rating.toUserId.equals(userId)) {
                userRatings.add(rating);
            }
        }
        return userRatings;
    }

    public double getAverageRatingForUser(String userId) {
        List<RatingEntry> userRatings = getRatingsForUser(userId);
        if (userRatings.isEmpty()) {
            return 0.0;
        }
        
        double sum = userRatings.stream()
            .mapToInt(rating -> rating.rating)
            .sum();
        
        return sum / userRatings.size();
    }

    public List<RatingEntry> getAllRatings() {
        return new ArrayList<>(ratings);
    }

    // Job completion methods
    public void assignWorker(String workerId) {
        if (this.workerId == null) {
            this.workerId = workerId;
            this.confirmed = false;
        }
    }

    public void confirmJobCompletion() {
        this.confirmed = true;
    }

    public void markCompletedByClient() {
        this.completedByClient = true;
        checkFullCompletion();
    }

    public void markCompletedByWorker() {
        this.completedByWorker = true;
        checkFullCompletion();
    }

    private void checkFullCompletion() {
        if (this.completedByClient && this.completedByWorker) {
            this.fullyCompleted = true;
            this.confirmed = true;
        }
    }

    public boolean isFullyCompleted() {
        return fullyCompleted;
    }

    @Override
    public String toString() {
        String status = confirmed ? "Completed" : (workerId != null ? "Assigned" : "Open");
        return String.format("%s - %s - %s - Payment: %s - Time: %s", 
            title, status, location, expectedPayment, expectedTime);
    }
}