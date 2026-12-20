package com.ultimatearcane.magic.magic;

public enum SpellType {
    FIREBOLT("Firebolt", 8, 7.0f, 18),
    FROST_NOVA("Frost Nova", 24, 4.0f, 100),
    VOID_LANCE("Void Lance", 18, 10.0f, 50);

    private final String displayName;
    private final int manaCost;
    private final float power;
    private final int cooldown;

    SpellType(String displayName, int manaCost, float power, int cooldown) {
        this.displayName = displayName;
        this.manaCost = manaCost;
        this.power = power;
        this.cooldown = cooldown;
    }

    public String displayName() { return displayName; }
    public int manaCost() { return manaCost; }
    public float power() { return power; }
    public int cooldown() { return cooldown; }
}
