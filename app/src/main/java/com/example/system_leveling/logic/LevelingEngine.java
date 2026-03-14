package com.example.system_leveling.logic;

import com.example.system_leveling.data.PlayerStats;

public class LevelingEngine {

    /**
     * Calcula la EXP necesaria para el siguiente nivel.
     * Fórmula exponencial: 100 * (1.15 ^ (nivel-1))
     */
    public static float calculateRequiredExp(int level) {
        return (float) (100 * Math.pow(1.15, level - 1));
    }

    /**
     * Retorna el Rango basado en el nivel actual.
     * Coincide con los valores en la base de datos de Supabase.
     */
    public static String getRankName(int level) {
        if (level < 10) return "E-Rank";
        if (level < 20) return "D-Rank";
        if (level < 30) return "C-Rank";
        if (level < 40) return "B-Rank";
        if (level < 50) return "A-Rank";
        return "S-Rank";
    }

    /**
     * Procesa la ganancia de experiencia.
     * Si la EXP actual supera la requerida, sube de nivel y mejora los stats.
     * @return true si el jugador subió de nivel, false de lo contrario.
     */
    public static boolean addExperience(PlayerStats stats, float amount) {
        boolean leveledUp = false;
        stats.setCurrentExp(stats.getCurrentExp() + amount);

        // Bucle por si gana tanta EXP que sube varios niveles de golpe
        while (stats.getCurrentExp() >= stats.getRequiredExp()) {
            stats.setCurrentExp(stats.getCurrentExp() - stats.getRequiredExp());
            performLevelUp(stats);
            leveledUp = true;
        }
        return leveledUp;
    }

    /**
     * Aplica las mejoras de nivel: incrementa nivel, escala atributos y actualiza el rango.
     */
    private static void performLevelUp(PlayerStats stats) {
        // Incrementar nivel
        stats.setLevel(stats.getLevel() + 1);

        // Actualizar la EXP necesaria para el siguiente nivel
        stats.setRequiredExp(calculateRequiredExp(stats.getLevel()));

        // Actualizar el rango según el nuevo nivel
        stats.setRank(getRankName(stats.getLevel()));

        // Mejora automática de Atributos (Sistema de crecimiento)
        stats.setStrength(stats.getStrength() + 3);
        stats.setAgility(stats.getAgility() + 2);
        stats.setIntelligence(stats.getIntelligence() + 1);
        stats.setSense(stats.getSense() + 1);
        stats.setVitality(stats.getVitality() + 2); // Añadido Vitality
    }
}