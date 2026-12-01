package com.hoshino.cti.recipe;

/**
 * 电解炉的炉侧类型:阴极 / 阳极
 */
public enum ElectrodeSide {
    CATHODE,
    ANODE;

    public boolean isCathode() {
        return this == CATHODE;
    }

    public boolean isAnode() {
        return this == ANODE;
    }
}
