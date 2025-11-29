package Pro.WannaWork;
import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

public class WannaWorkCore {
    private static final Map<String, User> userEmailMap = new HashMap<>();
    private static boolean initialized = false;

    public static void initialize() {
        if (!initialized) {
            initializeAdminUser();
            initialized = true;
        }
    }

    private static void initializeAdminUser() {
        // Check if admin already exists to avoid duplicates
        if (userEmailMap.containsKey("admin@wannawork.com")) {
            return;
        }
        
        User admin = new User("Admin", "admin@wannawork.com", "0000000000", "admin123", true);
        userEmailMap.put("admin@wannawork.com", admin);
        
        // Add to DataStore if not already present
        boolean adminExists = DataStore.users.stream()
            .anyMatch(user -> user.email.equals("admin@wannawork.com"));
        if (!adminExists) {
            DataStore.users.add(admin);
        }
        
        System.out.println("Admin user initialized: " + admin.email);
    }

    // Helper methods for DataStore
    public static void clearUserEmailMap() {
        userEmailMap.clear();
    }
    
    public static void addUserToMap(User user) {
        if (user != null && user.email != null) {
            userEmailMap.put(user.email.toLowerCase(), user);
        }
    }

    // User registration with validation
    public static User registerUser(String name, String email, String phoneNumber, String password) {
        if (!initialized) initialize();
        
        if (userEmailMap.containsKey(email.toLowerCase())) {
            throw new IllegalArgumentException("User with this email already exists.");
        }
        
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        
        User newUser = new User(name, email, phoneNumber, password);
        DataStore.users.add(newUser);
        userEmailMap.put(email.toLowerCase(), newUser);
        DataStore.saveAll();
        return newUser;
    }

    // User login with password verification
    public static User loginUser(String email, String password) {
        if (!initialized) initialize();
        
        if (email == null || password == null) {
            return null;
        }
        
        User user = userEmailMap.get(email.trim().toLowerCase());
        
        if (user != null && user.getPassword() != null && user.getPassword().equals(password)) {
            return user;
        }
        
        return null;
    }

    // Get admin user
    public static User getAdminUser() {
        if (!initialized) initialize();
        return userEmailMap.get("admin@wannawork.com");
    }

    // Add job posting
    public static void addJob(Job job) {
        DataStore.jobs.add(job);
        DataStore.saveAll();
        System.out.println("Job added: " + job.title + " by user: " + job.clientId);
    }

    // Apply for a job
    public static void applyForJob(User user, Job job) {
        // Check if user already applied
        if (!job.hasApplicant(user.id)) {
            job.addApplicant(user.id);
            
            // Auto-create a chat connection when applying
            enableChatBetweenUsers(user.id, job.clientId);
            DataStore.saveAll();
            System.out.println("Application submitted: " + user.name + " applied for " + job.title);
        } else {
            System.out.println("User already applied for this job");
        }
    }

    // Enable chat between users when they have a job relationship
    private static void enableChatBetweenUsers(String user1Id, String user2Id) {
        System.out.println("Chat enabled between " + user1Id + " and " + user2Id);
    }

    // Get list of jobs
    public static List<Job> getJobs() {
        return new ArrayList<>(DataStore.jobs);
    }

    // Get all users (admin only)
    public static List<User> getUsers() {
        return new ArrayList<>(DataStore.users);
    }

    // Get jobs posted by a specific user
    public static List<Job> getJobsByUser(String userId) {
        return DataStore.jobs.stream()
            .filter(job -> job.clientId.equals(userId))
            .collect(Collectors.toList());
    }

    // Get applications for a job
    public static List<User> getApplicantsForJob(Job job) {
        return job.getApplicantIds().stream()
            .map(WannaWorkCore::getUserById)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    // Get jobs applied by user
    public static List<Job> getJobsAppliedByUser(User user) {
        return DataStore.jobs.stream()
            .filter(job -> job.hasApplicant(user.id))
            .collect(Collectors.toList());
    }

    // Check if user has applied to job
    public static boolean hasUserAppliedToJob(User user, Job job) {
        return job.hasApplicant(user.id);
    }

    // Assign worker to job (confirm application)
    public static boolean confirmApplication(String jobId, String userId) {
        Job job = getJobById(jobId);
        if (job != null && job.hasApplicant(userId)) {
            job.confirmApplicant(userId);
            DataStore.saveAll();
            System.out.println("Application confirmed: " + userId + " assigned to " + job.title);
            return true;
        }
        return false;
    }

    // Reject application
    public static boolean rejectApplication(String jobId, String userId) {
        Job job = getJobById(jobId);
        if (job != null) {
            job.removeApplicant(userId);
            DataStore.saveAll();
            return true;
        }
        return false;
    }

    // Complete job
    public static boolean completeJob(Job job) {
        Optional<Job> jobOpt = DataStore.jobs.stream()
            .filter(j -> j.id.equals(job.id))
            .findFirst();
        
        if (jobOpt.isPresent()) {
            jobOpt.get().confirmJobCompletion();
            DataStore.saveAll();
            return true;
        }
        return false;
    }

    /**
     * Delete job - can be used by admin OR by job poster if no applications
     */
    public static boolean deleteJob(String jobId) {
        Job job = getJobById(jobId);
        if (job == null) {
            return false;
        }
        
        // Check if job has applications or is assigned
        boolean hasApplications = !job.getApplicantIds().isEmpty();
        boolean isAssigned = job.workerId != null;
        
        // Remove the job itself
        boolean removed = DataStore.jobs.removeIf(j -> j.id.equals(jobId));
        
        if (removed) {
            DataStore.saveAll();
            System.out.println("Job deleted: " + jobId + 
                             " (Applications: " + hasApplications + 
                             ", Assigned: " + isAssigned + ")");
        }
        
        return removed;
    }

    /**
     * Delete job by poster - only allowed if no applications and not assigned
     */
    public static boolean deleteJobByPoster(String jobId, String posterId) {
        Job job = getJobById(jobId);
        if (job == null) {
            return false;
        }
        
        // Verify the requester is the actual poster
        if (!job.clientId.equals(posterId)) {
            System.out.println("Delete rejected: User " + posterId + " is not the poster of job " + jobId);
            return false;
        }
        
        // Check if job has applications
        if (!job.getApplicantIds().isEmpty()) {
            System.out.println("Delete rejected: Job " + jobId + " has applications");
            return false;
        }
        
        // Check if job is assigned to a worker
        if (job.workerId != null) {
            System.out.println("Delete rejected: Job " + jobId + " is assigned to worker " + job.workerId);
            return false;
        }
        
        // All checks passed - delete the job
        return deleteJob(jobId);
    }

    /**
     * Delete completed job (after both parties confirm completion)
     */
    public static boolean deleteCompletedJob(String jobId) {
        Job job = getJobById(jobId);
        if (job == null) {
            return false;
        }
        
        // Additional safety check - only delete if job is confirmed completed
        if (!job.confirmed) {
            System.out.println("Warning: Attempting to delete unconfirmed job: " + jobId);
        }
        
        // Remove the job itself
        boolean removed = DataStore.jobs.removeIf(j -> j.id.equals(jobId));
        
        if (removed) {
            DataStore.saveAll();
            System.out.println("Completed job deleted: " + jobId);
        }
        
        return removed;
    }

    /**
     * Check if job can be deleted by poster (no applications, not assigned)
     */
    public static boolean canDeleteJob(String jobId, String userId) {
        Job job = getJobById(jobId);
        if (job == null) {
            return false;
        }
        
        // Verify user is the poster
        if (!job.clientId.equals(userId)) {
            return false;
        }
        
        // Check if job has applications
        if (!job.getApplicantIds().isEmpty()) {
            return false;
        }
        
        // Check if job is assigned
        if (job.workerId != null) {
            return false;
        }
        
        return true;
    }

    /**
     * Enhanced job completion marking with validation
     */
    public static boolean markJobCompletedByClient(String jobId) {
        Job job = getJobById(jobId);
        if (job == null || job.workerId == null) {
            return false;
        }
        
        job.completedByClient = true;
        
        // If both parties have confirmed, mark as fully completed
        if (job.completedByClient && job.completedByWorker) {
            job.confirmed = true;
            System.out.println("Job fully completed: " + jobId);
        }
        
        DataStore.saveAll();
        return true;
    }

    public static boolean markJobCompletedByWorker(String jobId) {
        Job job = getJobById(jobId);
        if (job == null || job.workerId == null) {
            return false;
        }
        
        job.completedByWorker = true;
        
        // If both parties have confirmed, mark as fully completed
        if (job.completedByClient && job.completedByWorker) {
            job.confirmed = true;
            System.out.println("Job fully completed: " + jobId);
        }
        
        DataStore.saveAll();
        return true;
    }

    // Delete user (admin only)
    public static boolean deleteUser(String userId) {
        // Remove user's jobs and applications
        DataStore.jobs.removeIf(job -> job.clientId.equals(userId));
        
        // Remove user from all job applications
        for (Job job : DataStore.jobs) {
            job.removeApplicant(userId);
        }
        
        boolean removed = DataStore.users.removeIf(user -> user.id.equals(userId));
        if (removed) {
            // Also remove from email map
            userEmailMap.entrySet().removeIf(entry -> entry.getValue().id.equals(userId));
            DataStore.saveAll();
        }
        return removed;
    }

    // ADMIN USER MANAGEMENT
    public static boolean updateUser(String userId, String name, String email, String phone, String bio, String skills) {
        Optional<User> userOpt = DataStore.users.stream()
            .filter(user -> user.id.equals(userId))
            .findFirst();
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.name = name;
            user.email = email;
            user.phoneNumber = phone;
            user.setBio(bio);
            user.setSkills(skills);
            
            // Update email map
            userEmailMap.remove(user.email.toLowerCase());
            userEmailMap.put(email.toLowerCase(), user);
            
            DataStore.saveAll();
            return true;
        }
        return false;
    }

    public static boolean updateUserPassword(String userId, String newPassword) {
        Optional<User> userOpt = DataStore.users.stream()
            .filter(user -> user.id.equals(userId))
            .findFirst();
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(newPassword);
            DataStore.saveAll();
            return true;
        }
        return false;
    }

    // JOB COMPLETION METHODS
    public static boolean markJobCompletedByClient(Job job) {
        return markJobCompletedByClient(job.id);
    }

    public static boolean markJobCompletedByWorker(Job job) {
        return markJobCompletedByWorker(job.id);
    }

    // RATING SYSTEM - Integrated into Job class
     public static void addRating(String jobId, String fromUserId, String toUserId, int rating, String comment) {
    Job.RatingEntry ratingEntry = new Job.RatingEntry(fromUserId, toUserId, rating, comment);
    
    // Store rating globally so it persists even if job is deleted
    DataStore.addRating(ratingEntry);
    
    // Also store in job for backward compatibility (optional)
    Job job = getJobById(jobId);
    if (job != null) {
        job.addRating(fromUserId, toUserId, rating, comment);
    }
    
    System.out.println("Rating saved globally: " + rating + " stars from " + fromUserId + " to " + toUserId);
}

public static List<Job.RatingEntry> getRatingsForUser(String userId) {
    // Use global ratings storage instead of job-specific
    List<Job.RatingEntry> allRatings = DataStore.getRatingsForUser(userId);
    
    // Sort by timestamp descending (newest first)
    allRatings.sort((r1, r2) -> Long.compare(r2.timestamp, r1.timestamp));
    return allRatings;
}

public static double getUserAverageRating(String userId) {
    List<Job.RatingEntry> userRatings = getRatingsForUser(userId);
    if (userRatings.isEmpty()) {
        return 0.0;
    }
    
    double sum = userRatings.stream()
        .mapToInt(rating -> rating.rating)
        .sum();
    
    return sum / userRatings.size();
}

    // CHAT METHODS
    public static void sendMessage(String fromUserId, String toUserId, String content) {
        Message message = new Message(fromUserId, toUserId, content);
        DataStore.messages.add(message);
        DataStore.saveAll();
    }

    public static void sendSupportMessage(String fromUserId, String content) {
        User admin = getAdminUser();
        if (admin != null) {
            Message message = new Message(fromUserId, admin.id, content, Message.MessageType.SUPPORT_REQUEST);
            DataStore.messages.add(message);
            DataStore.saveAll();
        }
    }

    public static void sendSupportResponse(String toUserId, String content) {
        User admin = getAdminUser();
        if (admin != null) {
            Message message = new Message(admin.id, toUserId, content, Message.MessageType.SUPPORT_RESPONSE);
            DataStore.messages.add(message);
            DataStore.saveAll();
        }
    }

    public static List<Message> getMessagesBetweenUsers(String user1Id, String user2Id) {
        return DataStore.messages.stream()
            .filter(msg -> (msg.fromUserId.equals(user1Id) && msg.toUserId.equals(user2Id)) ||
                          (msg.fromUserId.equals(user2Id) && msg.toUserId.equals(user1Id)))
            .sorted((m1, m2) -> m1.sentAt.compareTo(m2.sentAt))
            .collect(Collectors.toList());
    }

    public static Map<String, List<Message>> getSupportConversations() {
        User admin = getAdminUser();
        if (admin == null) return new HashMap<>();
        
        Map<String, List<Message>> conversations = new HashMap<>();
        
        DataStore.messages.stream()
            .filter(msg -> msg.toUserId.equals(admin.id) || msg.fromUserId.equals(admin.id))
            .filter(msg -> msg.type == Message.MessageType.SUPPORT_REQUEST || msg.type == Message.MessageType.SUPPORT_RESPONSE)
            .forEach(msg -> {
                String otherUserId = msg.fromUserId.equals(admin.id) ? msg.toUserId : msg.fromUserId;
                conversations.computeIfAbsent(otherUserId, k -> new ArrayList<>()).add(msg);
            });
        
        conversations.values().forEach(messages -> 
            messages.sort((m1, m2) -> m1.sentAt.compareTo(m2.sentAt)));
        
        return conversations;
    }

    public static List<String> getUserConversations(String userId) {
        Set<String> conversationPartners = new HashSet<>();
        
        DataStore.messages.stream()
            .filter(msg -> msg.fromUserId.equals(userId) || msg.toUserId.equals(userId))
            .forEach(msg -> {
                if (msg.fromUserId.equals(userId)) {
                    conversationPartners.add(msg.toUserId);
                } else {
                    conversationPartners.add(msg.fromUserId);
                }
            });
        
        DataStore.jobs.stream()
            .filter(job -> job.hasApplicant(userId) || job.clientId.equals(userId))
            .forEach(job -> {
                if (job.hasApplicant(userId)) {
                    conversationPartners.add(job.clientId);
                } else if (job.clientId.equals(userId)) {
                    job.getApplicantIds().forEach(conversationPartners::add);
                }
            });
        
        conversationPartners.remove(userId);
        
        return new ArrayList<>(conversationPartners);
    }

    public static List<Message> getMessagesForUser(String userId) {
        return DataStore.messages.stream()
            .filter(msg -> msg.fromUserId.equals(userId) || msg.toUserId.equals(userId))
            .sorted((m1, m2) -> m1.sentAt.compareTo(m2.sentAt))
            .collect(Collectors.toList());
    }

    public static User getUserById(String userId) {
        return DataStore.users.stream()
            .filter(user -> user.id.equals(userId))
            .findFirst()
            .orElse(null);
    }

    public static boolean isJobPoster(Job job, User user) {
        return job.clientId.equals(user.id);
    }

    public static boolean canUsersChat(String user1Id, String user2Id) {
        return DataStore.jobs.stream()
            .anyMatch(job -> 
                (job.hasApplicant(user1Id) && job.clientId.equals(user2Id)) ||
                (job.hasApplicant(user2Id) && job.clientId.equals(user1Id))
            );
    }

    public static void updateJob(Job job) {
        DataStore.saveAll();
    }

    public static Job getJobById(String jobId) {
        return DataStore.jobs.stream()
            .filter(job -> job.id.equals(jobId))
            .findFirst()
            .orElse(null);
    }

    public static Map<String, ChatPartnerInfo> getChatPartnersWithInfo(String userId) {
        Map<String, ChatPartnerInfo> partners = new HashMap<>();
        
        Set<String> partnerIds = new HashSet<>();
        for (Message msg : DataStore.messages) {
            if (msg.fromUserId.equals(userId)) {
                partnerIds.add(msg.toUserId);
            } else if (msg.toUserId.equals(userId)) {
                partnerIds.add(msg.fromUserId);
            }
        }
        
        DataStore.jobs.stream()
            .filter(job -> job.hasApplicant(userId) || job.clientId.equals(userId))
            .forEach(job -> {
                if (job.hasApplicant(userId)) {
                    partnerIds.add(job.clientId);
                } else if (job.clientId.equals(userId)) {
                    job.getApplicantIds().forEach(partnerIds::add);
                }
            });
        
        for (String partnerId : partnerIds) {
            User partner = getUserById(partnerId);
            if (partner != null && !partner.id.equals(userId)) {
                Message lastMessage = DataStore.messages.stream()
                    .filter(msg -> (msg.fromUserId.equals(userId) && msg.toUserId.equals(partnerId)) ||
                                  (msg.fromUserId.equals(partnerId) && msg.toUserId.equals(userId)))
                    .max((m1, m2) -> m1.sentAt.compareTo(m2.sentAt))
                    .orElse(null);
                
                String lastMessageText = lastMessage != null ? lastMessage.content : "No messages yet";
                LocalDateTime lastMessageTime = lastMessage != null ? lastMessage.sentAt : LocalDateTime.now();
                
                long unreadCount = 0;
                
                ChatPartnerInfo info = new ChatPartnerInfo(partner, lastMessageText, unreadCount, lastMessageTime);
                partners.put(partnerId, info);
            }
        }
        
        return partners;
    }

    public static class ChatPartnerInfo {
        public final User user;
        public final String lastMessage;
        public final long unreadCount;
        public LocalDateTime lastMessageTime;
        
        public ChatPartnerInfo(User user, String lastMessage, long unreadCount, LocalDateTime lastMessageTime) {
            this.user = user;
            this.lastMessage = lastMessage;
            this.unreadCount = unreadCount;
            this.lastMessageTime = lastMessageTime;
        }
    }
}