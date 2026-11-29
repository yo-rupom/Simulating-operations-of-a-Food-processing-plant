package com.group47.foodplant.auth;

import com.group47.foodplant.model.UserAccount;
import com.group47.foodplant.model.UserSession;
import com.group47.foodplant.util.FileHelper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * AuthenticationService matching UML diagram:
 * + login(userId: String, password: String): UserSession
 * + signOut(session: UserSession, discardChanges: boolean): void
 */
public class AuthenticationService {

    /**
     * Validates credentials against users.bin and returns a UserSession if successful.
     */
    public UserSession login(String userId, String password) {
        ArrayList<UserAccount> userList = FileHelper.readList("users.bin");

        for (int i = 0; i < userList.size(); i++) {
            UserAccount account = userList.get(i);
            if (account.getUserId().equals(userId) && account.getPasswordHash().equals(password)) {
                if (!account.isActive()) {
                    return null; // Account inactive
                }
                String token = "SES-" + userId + "-" + System.currentTimeMillis();
                String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
                UserSession session = new UserSession(token, time, "Active", userId, account.getRole());
                SessionData.setCurrentSession(session);
                return session;
            }
        }
        return null; // Not found or incorrect password
    }

    /**
     * Signs out the user and clears session state.
     */
    public void signOut(UserSession session, boolean discardChanges) {
        if (session != null) {
            session.setStatus("Terminated");
        }
        SessionData.clearSession();
    }
}
