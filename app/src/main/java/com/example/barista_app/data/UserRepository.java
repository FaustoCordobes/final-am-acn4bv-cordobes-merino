package com.example.barista_app.data;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

public class UserRepository {

    public interface UpdateCallback {
        void onSuccess();

        void onUsernameTaken();

        void onError(Exception exception);
    }

    private static final String COLLECTION_USERS = "users";
    private static final String COLLECTION_RECIPES = "recipes";
    private static final String FIELD_USERNAME = "username";
    private static final String FIELD_OWNER_ID = "ownerId";
    private static final String FIELD_USER_NAME = "userName";

    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    public void updateUsername(String userId, String newUsername, UpdateCallback callback) {
        database.collection(COLLECTION_USERS)
                .whereEqualTo(FIELD_USERNAME, newUsername)
                .get()
                .addOnSuccessListener(query -> {
                    for (QueryDocumentSnapshot document : query) {
                        if (!document.getId().equals(userId)) {
                            callback.onUsernameTaken();
                            return;
                        }
                    }
                    database.collection(COLLECTION_USERS)
                            .document(userId)
                            .update(FIELD_USERNAME, newUsername)
                            .addOnSuccessListener(unused -> updateRecipesAuthor(userId, newUsername, callback))
                            .addOnFailureListener(callback::onError);
                })
                .addOnFailureListener(callback::onError);
    }

    private void updateRecipesAuthor(String userId, String newUsername, UpdateCallback callback) {
        database.collection(COLLECTION_RECIPES)
                .whereEqualTo(FIELD_OWNER_ID, userId)
                .get()
                .addOnSuccessListener(query -> {
                    WriteBatch batch = database.batch();
                    for (QueryDocumentSnapshot document : query) {
                        batch.update(document.getReference(), FIELD_USER_NAME, newUsername);
                    }
                    batch.commit()
                            .addOnSuccessListener(unused -> callback.onSuccess())
                            .addOnFailureListener(callback::onError);
                })
                .addOnFailureListener(callback::onError);
    }
}
