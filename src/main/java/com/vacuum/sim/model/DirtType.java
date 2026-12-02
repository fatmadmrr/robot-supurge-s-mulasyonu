package com.vacuum.sim.model;

public enum DirtType {
    NONE(0, 0),
    DUST(1.0, 2),
    LIQUID(2.5, 5),
    STAIN(4.0, 8);

    private final double cleaningTime;
    private final double extraBatteryCost;

    DirtType(double cleaningTime, double extraBatteryCost) { //enumların constructurı public olmaz dısarıdan yeni nesneler üretilmez elimizdekileri kullanırız
        this.cleaningTime = cleaningTime;
        this.extraBatteryCost = extraBatteryCost;
    }

    public double getCleaningTime() {
        return cleaningTime;
    }
    public double getExtraBatteryCost() {
        return extraBatteryCost;
    }
}
