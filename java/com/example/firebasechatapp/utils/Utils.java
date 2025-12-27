package com.example.firebasechatapp.utils;

import android.content.Context;
import android.text.format.DateUtils;
import android.widget.Toast;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class Utils {

    // Validate username
    public static boolean isValidUsername(String username) {
        return username != null && username.trim().length() >= 3;
    }

    // Validate phone number (Tunisian format)
    public static boolean isValidTunisianPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }

        // Remove spaces and special characters
        String cleanNumber = phoneNumber.replaceAll("[\\s+\\-()]", "");

        // Check if starts with country code
        if (cleanNumber.startsWith("216")) {
            return cleanNumber.length() == 11; // 216 + 8 digits
        } else if (cleanNumber.startsWith("+216")) {
            return cleanNumber.length() == 12; // +216 + 8 digits
        } else if (cleanNumber.startsWith("0")) {
            return cleanNumber.length() == 9; // 0 + 8 digits
        } else if (cleanNumber.length() == 8) {
            return true; // 8 digits without prefix
        }

        return false;
    }

    // Format phone number to standard format (+216XXXXXXXX)
    public static String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return phoneNumber;
        }

        // Remove all non-digit characters except +
        String cleanNumber = phoneNumber.replaceAll("[^+\\d]", "");

        if (cleanNumber.startsWith("+216")) {
            return cleanNumber;
        } else if (cleanNumber.startsWith("216")) {
            return "+" + cleanNumber;
        } else if (cleanNumber.startsWith("0")) {
            return "+216" + cleanNumber.substring(1);
        } else if (cleanNumber.length() == 8) {
            return "+216" + cleanNumber;
        }

        return phoneNumber;
    }

    // Show a toast message
    public static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    // Show a long toast message
    public static void showLongToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    // Generate consistent chat ID from two user IDs
    public static String getChatId(String userId1, String userId2) {
        if (userId1 == null || userId2 == null) {
            return null;
        }

        String[] ids = {userId1, userId2};
        Arrays.sort(ids);
        return ids[0] + "_" + ids[1];
    }

    // Get relative time (e.g., "2 hours ago")
    public static String getRelativeTime(long timestamp) {
        long now = System.currentTimeMillis();

        if (timestamp > now || timestamp <= 0) {
            return "just now";
        }

        long diff = now - timestamp;

        // Convert to appropriate unit
        if (diff < 60000) { // Less than 1 minute
            return "just now";
        } else if (diff < 3600000) { // Less than 1 hour
            long minutes = diff / 60000;
            return minutes + " min ago";
        } else if (diff < 86400000) { // Less than 1 day
            long hours = diff / 3600000;
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (diff < 604800000) { // Less than 1 week
            long days = diff / 86400000;
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        } else {
            return DateUtils.getRelativeTimeSpanString(
                    timestamp,
                    now,
                    DateUtils.DAY_IN_MILLIS,
                    DateUtils.FORMAT_ABBREV_RELATIVE
            ).toString();
        }
    }

    // Format timestamp to readable date/time
    public static String formatTimestamp(long timestamp) {
        return DateUtils.formatDateTime(
                null,
                timestamp,
                DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_ABBREV_ALL
        );
    }

    // Format message timestamp (for chat bubbles)
    public static String formatMessageTime(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;

        if (diff < 86400000) { // Today
            return DateUtils.formatDateTime(
                    null,
                    timestamp,
                    DateUtils.FORMAT_SHOW_TIME
            );
        } else if (diff < 172800000) { // Yesterday
            return "Yesterday " + DateUtils.formatDateTime(
                    null,
                    timestamp,
                    DateUtils.FORMAT_SHOW_TIME
            );
        } else {
            return DateUtils.formatDateTime(
                    null,
                    timestamp,
                    DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_ABBREV_ALL
            );
        }
    }

    // Check if two users are the same
    public static boolean isSameUser(String userId1, String userId2) {
        return userId1 != null && userId1.equals(userId2);
    }

    // Extract initials from username (for avatar placeholder)
    public static String getInitials(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "?";
        }

        String trimmed = username.trim();
        String[] parts = trimmed.split("\\s+");

        if (parts.length >= 2) {
            // First and last name initials
            return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
        } else if (trimmed.length() >= 2) {
            // First two characters
            return trimmed.substring(0, Math.min(2, trimmed.length())).toUpperCase();
        } else {
            // Single character
            return trimmed.toUpperCase();
        }
    }

    // Validate email format (if you add email auth later)
    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        String emailPattern = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailPattern);
    }

    // Check if string is empty or null
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    // Capitalize first letter of each word
    public static String capitalizeWords(String str) {
        if (str == null || str.trim().isEmpty()) {
            return str;
        }

        String[] words = str.trim().split("\\s+");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        return result.toString().trim();
    }

    // Get status text based on last seen timestamp
    public static String getStatusText(long lastSeen) {
        long now = System.currentTimeMillis();
        long diff = now - lastSeen;

        if (lastSeen == 0) {
            return "Offline";
        } else if (diff < 30000) { // 30 seconds
            return "Online";
        } else if (diff < 300000) { // 5 minutes
            return "Recently";
        } else {
            return "Last seen " + getRelativeTime(lastSeen);
        }
    }

    // Truncate long text with ellipsis
    public static String truncateText(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "...";
    }

    // Generate a unique key for Firebase
    public static String generateKey() {
        return System.currentTimeMillis() + "_" + Math.random();
    }

    // Create default user map for new registration
    public static Map<String, Object> createDefaultUser(String userId, String phoneNumber, String username) {
        Map<String, Object> user = new HashMap<>();
        user.put("userId", userId);
        user.put("phoneNumber", phoneNumber);
        user.put("username", username);
        user.put("profileImage", "");
        user.put("status", "Hey there! I'm using ChatApp");
        user.put("lastSeen", System.currentTimeMillis());
        user.put("createdAt", System.currentTimeMillis());
        user.put("isOnline", true);
        return user;
    }

    // Parse phone number for display (remove country code for local numbers)
    public static String parsePhoneForDisplay(String phoneNumber) {
        if (phoneNumber == null) return "";

        if (phoneNumber.startsWith("+216")) {
            return "0" + phoneNumber.substring(4);
        } else if (phoneNumber.startsWith("216")) {
            return "0" + phoneNumber.substring(3);
        }

        return phoneNumber;
    }

    // Check if a list contains a specific user
    public static boolean containsUser(List<Map<String, Object>> users, String userId) {
        if (users == null || userId == null) return false;

        for (Map<String, Object> user : users) {
            String id = (String) user.get("userId");
            if (userId.equals(id)) {
                return true;
            }
        }

        return false;
    }

    // Filter users by search query
    public static List<Map<String, Object>> filterUsers(
            List<Map<String, Object>> users,
            String query,
            String currentUserId) {

        List<Map<String, Object>> filtered = new ArrayList<>();

        if (users == null || query == null || query.trim().isEmpty()) {
            return filtered;
        }

        String searchQuery = query.toLowerCase().trim();

        for (Map<String, Object> user : users) {
            String userId = (String) user.get("userId");

            // Skip current user
            if (userId != null && userId.equals(currentUserId)) {
                continue;
            }

            String username = (String) user.get("username");
            String phoneNumber = (String) user.get("phoneNumber");

            if (username != null && username.toLowerCase().contains(searchQuery)) {
                filtered.add(user);
            } else if (phoneNumber != null && phoneNumber.contains(searchQuery)) {
                filtered.add(user);
            }
        }

        return filtered;
    }

    // Sort users by online status and name
    public static List<Map<String, Object>> sortUsers(List<Map<String, Object>> users) {
        if (users == null) return new ArrayList<>();

        // Create a copy to avoid modifying original list
        List<Map<String, Object>> sorted = new ArrayList<>(users);

        sorted.sort((user1, user2) -> {
            // First by online status
            boolean isOnline1 = Boolean.TRUE.equals(user1.get("isOnline"));
            boolean isOnline2 = Boolean.TRUE.equals(user2.get("isOnline"));

            if (isOnline1 && !isOnline2) return -1;
            if (!isOnline1 && isOnline2) return 1;

            // Then by username
            String name1 = (String) user1.get("username");
            String name2 = (String) user2.get("username");

            if (name1 == null) return 1;
            if (name2 == null) return -1;

            return name1.compareToIgnoreCase(name2);
        });

        return sorted;
    }
}