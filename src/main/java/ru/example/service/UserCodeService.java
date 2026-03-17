package ru.example.service;

import org.springframework.stereotype.Service;
import ru.example.client.UserApiClient;
import ru.example.model.User;

@Service
public class UserCodeService {

    private static final Long TARGET_USER_ID = 3L;
    private static final Byte TARGET_USER_AGE = 30;

    private final UserApiClient userApiClient;

    public UserCodeService(UserApiClient userApiClient) {
        this.userApiClient = userApiClient;
    }

    public String executeScenario() {
        initializeSession();

        String createCodePart = createTargetUser();
        String updateCodePart = updateTargetUser();
        String deleteCodePart = deleteTargetUser();

        return buildFinalCode(createCodePart, updateCodePart, deleteCodePart);
    }

    private void initializeSession() {
        userApiClient.getAllUsersAndStoreSession();
    }

    private String createTargetUser() {
        User userToCreate = new User(
                TARGET_USER_ID,
                "James",
                "Brown",
                TARGET_USER_AGE
        );

        return requireCodePart(
                userApiClient.createUser(userToCreate),
                "create user"
        );
    }

    private String updateTargetUser() {
        User userToUpdate = new User(
                TARGET_USER_ID,
                "Thomas",
                "Shelby",
                TARGET_USER_AGE
        );

        return requireCodePart(
                userApiClient.updateUser(userToUpdate),
                "update user"
        );
    }

    private String deleteTargetUser() {
        return requireCodePart(
                userApiClient.deleteUser(TARGET_USER_ID),
                "delete user"
        );
    }

    private String buildFinalCode(String... codeParts) {
        StringBuilder result = new StringBuilder();

        for (String codePart : codeParts) {
            result.append(codePart);
        }

        return result.toString();
    }

    private String requireCodePart(String value, String operation) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Empty code part received after operation: " + operation);
        }
        return value;
    }
}