package com.futurafric.pointeuse.entity.enums;

public enum VerifyMode {
    PIN,
    FINGERPRINT,
    CARD,
    FACE,
    OTHER;

    /**
     * Mappe le code numérique ZKTeco SenseFace 3A (ADMS ATTLOG) vers un mode lisible.
     * Codes usuels ZKTeco : 0=PIN/Mot de passe, 1=Empreinte, 4=Carte, 15=Visage (et variantes combinées).
     */
    public static VerifyMode fromZktecoCode(int code) {
        return switch (code) {
            case 0, 3 -> PIN;
            case 1, 2, 6, 7, 8, 9, 10, 12, 13, 14 -> FINGERPRINT;
            case 4, 5, 11 -> CARD;
            case 15, 16, 17, 18, 25 -> FACE;
            default -> OTHER;
        };
    }
}

