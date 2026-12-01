package com.example.barista_app.data;

import com.example.barista_app.models.CoffeeTip;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TipRepository {

    public interface TipsCallback {
        void onSuccess(List<CoffeeTip> tips);
        void onError(Exception exception);
    }

    private static final String COLLECTION_TIPS = "coffee_tips";
    private static final Random RANDOM = new Random();
    private static List<CoffeeTip> cachedTips;

    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    public void loadTips(TipsCallback callback) {
        if (cachedTips != null) {
            callback.onSuccess(cachedTips);
            return;
        }
        database.collection(COLLECTION_TIPS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<CoffeeTip> tips = new ArrayList<>();
                    for (QueryDocumentSnapshot document : snapshot) {
                        tips.add(document.toObject(CoffeeTip.class));
                    }
                    cachedTips = tips;
                    callback.onSuccess(tips);
                })
                .addOnFailureListener(callback::onError);
    }

    public static CoffeeTip randomForMethod(List<CoffeeTip> tips, String methodId) {
        List<CoffeeTip> matching = new ArrayList<>();
        for (CoffeeTip tip : tips) {
            if (methodId != null && methodId.equals(tip.getMethodId())) {
                matching.add(tip);
            }
        }
        if (matching.isEmpty()) {
            return randomGeneral(tips);
        }
        return matching.get(RANDOM.nextInt(matching.size()));
    }

    public static CoffeeTip randomGeneral(List<CoffeeTip> tips) {
        List<CoffeeTip> general = new ArrayList<>();
        for (CoffeeTip tip : tips) {
            String methodId = tip.getMethodId();
            if (methodId == null || methodId.isEmpty()) {
                general.add(tip);
            }
        }
        if (general.isEmpty()) {
            return null;
        }
        return general.get(RANDOM.nextInt(general.size()));
    }
}