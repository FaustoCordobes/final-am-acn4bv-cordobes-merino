package com.example.barista_app.data.local;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BrewHistoryRepository {

    public interface ListCallback {
        void onLoaded(List<BrewEntry> entries);
    }

    public interface DoneCallback {
        void onDone();
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private final BrewEntryDao dao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public BrewHistoryRepository(Context context) {
        dao = AppDatabase.getInstance(context).brewEntryDao();
    }

    public void save(BrewEntry entry, DoneCallback callback) {
        EXECUTOR.execute(() -> {
            dao.insert(entry);
            mainHandler.post(callback::onDone);
        });
    }

    public void load(String ownerId, ListCallback callback) {
        EXECUTOR.execute(() -> {
            List<BrewEntry> entries = dao.getByOwner(ownerId);
            mainHandler.post(() -> callback.onLoaded(entries));
        });
    }

    public void delete(BrewEntry entry, DoneCallback callback) {
        EXECUTOR.execute(() -> {
            dao.delete(entry);
            mainHandler.post(callback::onDone);
        });
    }

    public void clear(String ownerId, DoneCallback callback) {
        EXECUTOR.execute(() -> {
            dao.deleteByOwner(ownerId);
            mainHandler.post(callback::onDone);
        });
    }
}
