package com.example.system_leveling.data;

import com.example.system_leveling.logic.LevelingEngine;
import com.google.gson.annotations.SerializedName;

public class PlayerStats {
    @SerializedName("level")
    private int level;
    
    @SerializedName("current_exp")
    private float currentExp;
    
    @SerializedName("required_exp")
    private float requiredExp;
    
    @SerializedName("rank")
    private String rank;

    @SerializedName("strength")
    private int strength;
    
    @SerializedName("agility")
    private int agility;
    
    @SerializedName("intelligence")
    private int intelligence;
    
    @SerializedName("sense")
    private int sense;
    
    @SerializedName("vitality")
    private int vitality;

    public PlayerStats() {
        this.level = 1;
        this.currentExp = 0;
        this.requiredExp = LevelingEngine.calculateRequiredExp(1);
        this.rank = LevelingEngine.getRankName(1);
        this.strength = 10;
        this.agility = 10;
        this.intelligence = 10;
        this.sense = 10;
        this.vitality = 10;
    }

    // Getters y Setters con protecciones contra nulos
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    
    public float getCurrentExp() { return currentExp; }
    public void setCurrentExp(float currentExp) { this.currentExp = currentExp; }
    
    public float getRequiredExp() { 
        return requiredExp <= 0 ? LevelingEngine.calculateRequiredExp(level) : requiredExp; 
    }
    public void setRequiredExp(float requiredExp) { this.requiredExp = requiredExp; }
    
    public String getRank() { 
        return rank == null ? LevelingEngine.getRankName(level) : rank; 
    }
    public void setRank(String rank) { this.rank = rank; }

    public int getStrength() { return strength; }
    public void setStrength(int strength) { this.strength = strength; }
    
    public int getAgility() { return agility; }
    public void setAgility(int agility) { this.agility = agility; }
    
    public int getIntelligence() { return intelligence; }
    public void setIntelligence(int intelligence) { this.intelligence = intelligence; }
    
    public int getSense() { return sense; }
    public void setSense(int sense) { this.sense = sense; }
    
    public int getVitality() { return vitality; }
    public void setVitality(int vitality) { this.vitality = vitality; }
}
