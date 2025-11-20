package com.taskflow.storage;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.taskflow.model.User;
import org.springframework.stereotype.Component;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

@Component
public class UserStorage {

    private static final String FILE_PATH = "src/main/resources/data/users.json";
    private final Gson gson;

    public UserStorage() {
        gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public void saveUsers(List<User> users) {
        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            gson.toJson(users, writer);
            System.out.println("Users saved successfully to " + FILE_PATH);
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public List<User> loadUsers() {
        File file = new File(FILE_PATH);

        try {
            if (!file.exists()) {
                throw new FileNotFoundException("File not found: " + FILE_PATH); // ✔ FileNotFoundException
            }

            FileReader reader = new FileReader(file);

            Type listType = new TypeToken<List<User>>() {}.getType();
            List<User> users = gson.fromJson(reader, listType);

            for (User u : users) {
                if (u.getId() < 0) {
                    throw new NumberFormatException("Negative ID for user: " + u.getEmail()); // ✔
                }
            }

            return users != null ? users : new ArrayList<>();
        }
        catch (FileNotFoundException e) {
            System.err.println("⚠ Users file missing → returning empty list.");
            return new ArrayList<>();
        }
        catch (NumberFormatException e) {
            System.err.println("⚠ Corrupted number in users file: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
