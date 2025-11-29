package Pro.WannaWork;
import java.io.*;
import java.util.*;

public class DataStore {
    private static final String FILE_PATH = "data.dat";
    private static final String BACKUP_FILE_PATH = "data_backup.dat"; // Permanent backup

    public static List<Job> jobs = new ArrayList<>();
    public static List<User> users = new ArrayList<>();
    public static List<Message> messages = new ArrayList<>();
    public static List<Job.RatingEntry> ratings = new ArrayList<>();

    public static void loadAll() {
        File file = new File(FILE_PATH);
        File backupFile = new File(BACKUP_FILE_PATH);
        
        // If main file doesn't exist but backup does, restore from backup
        if (!file.exists() && backupFile.exists()) {
            System.out.println("Main data file missing! Restoring from backup...");
            restoreFromBackup();
            return;
        }
        
        if (!file.exists()) {
            System.out.println("No existing data file found. Starting fresh.");
            initializeEmptyData();
            initializeAdminUser();
            createBackup(); // Create initial backup
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_PATH))) {
            jobs = safeCast(ois.readObject(), ArrayList.class, new ArrayList<Job>());
            users = safeCast(ois.readObject(), ArrayList.class, new ArrayList<User>());
            messages = safeCast(ois.readObject(), ArrayList.class, new ArrayList<Message>());
            ratings = safeCast(ois.readObject(), ArrayList.class, new ArrayList<Job.RatingEntry>());
            System.out.println("Data loaded successfully.");
            
            repopulateUserEmailMap();
            initializeAdminUser();
            
            // Update backup after successful load
            createBackup();
            
        } catch (Exception e) {
            System.err.println("Failed to load data: " + e.getMessage());
            e.printStackTrace();
            
            // Try to load from backup if main file is corrupted
            if (backupFile.exists()) {
                System.out.println("Trying to load from backup file...");
                loadFromBackup();
            } else {
                initializeEmptyData();
                initializeAdminUser();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> safeCast(Object obj, Class<?> type, List<T> defaultValue) {
        try {
            if (obj != null && type.isInstance(obj)) {
                return (List<T>) obj;
            }
        } catch (ClassCastException e) {
            System.err.println("Cast error: " + e.getMessage());
        }
        return defaultValue;
    }

    private static void initializeEmptyData() {
        jobs = new ArrayList<>();
        users = new ArrayList<>();
        messages = new ArrayList<>();
        ratings = new ArrayList<>();
    }

    public static void saveAll() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(jobs);
            oos.writeObject(users);
            oos.writeObject(messages);
            oos.writeObject(ratings);
            System.out.println("Data saved successfully.");
            
            // Always update backup when saving
            createBackup();
            
        } catch (Exception e) {
            System.err.println("Failed to save data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Creates/updates the backup file with current data
     */
    private static void createBackup() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(BACKUP_FILE_PATH))) {
            oos.writeObject(jobs);
            oos.writeObject(users);
            oos.writeObject(messages);
            oos.writeObject(ratings);
            System.out.println("Backup updated: " + BACKUP_FILE_PATH);
        } catch (Exception e) {
            System.err.println("Failed to create backup: " + e.getMessage());
        }
    }
    
    /**
     * Restores data from backup file to main file
     */
    private static void restoreFromBackup() {
        File backupFile = new File(BACKUP_FILE_PATH);
        if (!backupFile.exists()) {
            System.out.println("No backup file available for restoration.");
            return;
        }
        
        try {
            // Copy backup file to main file
            try (FileInputStream fis = new FileInputStream(backupFile);
                 FileOutputStream fos = new FileOutputStream(FILE_PATH)) {
                
                byte[] buffer = new byte[1024];
                int length;
                while ((length = fis.read(buffer)) > 0) {
                    fos.write(buffer, 0, length);
                }
            }
            System.out.println("Data restored from backup!");
            
            // Now load the restored data
            loadAll();
            
        } catch (Exception e) {
            System.err.println("Failed to restore from backup: " + e.getMessage());
            initializeEmptyData();
            initializeAdminUser();
        }
    }
    
    /**
     * Loads data directly from backup file (without restoring to main file)
     */
    private static void loadFromBackup() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(BACKUP_FILE_PATH))) {
            jobs = safeCast(ois.readObject(), ArrayList.class, new ArrayList<Job>());
            users = safeCast(ois.readObject(), ArrayList.class, new ArrayList<User>());
            messages = safeCast(ois.readObject(), ArrayList.class, new ArrayList<Message>());
            ratings = safeCast(ois.readObject(), ArrayList.class, new ArrayList<Job.RatingEntry>());
            System.out.println("Data loaded from backup successfully.");
            
            repopulateUserEmailMap();
            initializeAdminUser();
            
        } catch (Exception e) {
            System.err.println("Failed to load from backup: " + e.getMessage());
            initializeEmptyData();
            initializeAdminUser();
        }
    }
    
    /**
     * Manual method to restore from backup (can be called from anywhere)
     */
    public static boolean restoreBackup() {
        File backupFile = new File(BACKUP_FILE_PATH);
        if (!backupFile.exists()) {
            System.out.println("No backup file found.");
            return false;
        }
        
        restoreFromBackup();
        return true;
    }
    
    /**
     * Manual method to create backup (can be called from anywhere)
     */
    public static boolean createManualBackup() {
        createBackup();
        return true;
    }
    
    /**
     * Checks if backup file exists
     */
    public static boolean backupExists() {
        return new File(BACKUP_FILE_PATH).exists();
    }

    private static void repopulateUserEmailMap() {
        WannaWorkCore.clearUserEmailMap();
        for (User user : users) {
            WannaWorkCore.addUserToMap(user);
        }
        System.out.println("User email map repopulated with " + users.size() + " users.");
    }
    
    private static void initializeAdminUser() {
        boolean adminExists = users.stream()
            .anyMatch(user -> user.email.equals("admin@wannawork.com"));
        
        if (!adminExists) {
            User admin = new User("Admin", "admin@wannawork.com", "0000000000", "admin123", true);
            users.add(admin);
            WannaWorkCore.addUserToMap(admin);
            System.out.println("Admin user initialized.");
        }
    }

    // Add methods to manage global ratings
    public static void addRating(Job.RatingEntry rating) {
        ratings.add(rating);
        saveAll();
    }

    public static List<Job.RatingEntry> getRatingsForUser(String userId) {
        List<Job.RatingEntry> userRatings = new ArrayList<>();
        for (Job.RatingEntry rating : ratings) {
            if (rating.toUserId.equals(userId)) {
                userRatings.add(rating);
            }
        }
        return userRatings;
    }

    public static List<Job.RatingEntry> getAllRatings() {
        return new ArrayList<>(ratings);
    }
}