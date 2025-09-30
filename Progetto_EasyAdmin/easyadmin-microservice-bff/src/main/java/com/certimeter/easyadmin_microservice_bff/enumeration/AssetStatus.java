package com.certimeter.easyadmin_microservice_bff.enumeration;

public enum AssetStatus {
    ATTIVO,             // Asset in buono stato
    GUASTO,             // Asset non funzionante
    DISMESSO,           // Asset non più utilizzabile
    IN_MANUTENZIONE     // Asset in riparazione
}