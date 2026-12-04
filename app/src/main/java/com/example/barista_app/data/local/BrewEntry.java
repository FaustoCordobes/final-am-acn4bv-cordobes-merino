package com.example.barista_app.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "brew_history")
public class BrewEntry {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "owner_id")
    private String ownerId = "";

    @ColumnInfo(name = "method_name")
    private String methodName;

    @ColumnInfo(name = "water_ml")
    private int waterMl;

    @ColumnInfo(name = "coffee_grams")
    private int coffeeGrams;

    @ColumnInfo(name = "intensity")
    private String intensity;

    @ColumnInfo(name = "brew_seconds")
    private int brewSeconds;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(@NonNull String ownerId) {
        this.ownerId = ownerId;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public int getWaterMl() {
        return waterMl;
    }

    public void setWaterMl(int waterMl) {
        this.waterMl = waterMl;
    }

    public int getCoffeeGrams() {
        return coffeeGrams;
    }

    public void setCoffeeGrams(int coffeeGrams) {
        this.coffeeGrams = coffeeGrams;
    }

    public String getIntensity() {
        return intensity;
    }

    public void setIntensity(String intensity) {
        this.intensity = intensity;
    }

    public int getBrewSeconds() {
        return brewSeconds;
    }

    public void setBrewSeconds(int brewSeconds) {
        this.brewSeconds = brewSeconds;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
