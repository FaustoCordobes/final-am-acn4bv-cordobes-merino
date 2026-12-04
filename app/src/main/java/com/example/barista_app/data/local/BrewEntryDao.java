package com.example.barista_app.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface BrewEntryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(BrewEntry entry);

    @Query("SELECT * FROM brew_history WHERE owner_id = :ownerId ORDER BY created_at DESC")
    List<BrewEntry> getByOwner(String ownerId);

    @Delete
    void delete(BrewEntry entry);

    @Query("DELETE FROM brew_history WHERE owner_id = :ownerId")
    void deleteByOwner(String ownerId);
}
