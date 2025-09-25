package com.kyotourbandata.events_api.utils;

public final class PhoneNormalizer {
    private PhoneNormalizer(){}

    /** Devuelve E.164 para Argentina si es posible; si no, devuelve el original (trim). */
    public static String normalizeAR(String raw) {
        if (raw == null) return null;
        String s = raw.replaceAll("[^0-9+]", "").trim();

        if (s.isEmpty()) return null;

        // ya viene en E.164
        if (s.startsWith("+")) return s;

        // quitar 00 (internacional)
        if (s.startsWith("00")) s = s.substring(2);

        // quitar 0 inicial (prefijo trunk)
        if (s.startsWith("0")) s = s.substring(1);

        // móvil con 15 al inicio: quitar 15
        if (s.startsWith("15") && s.length() >= 10) {
            s = s.substring(2);
            // asumimos móvil: +549 + número (área+línea)
            return "+549" + s;
        }

        // si quedó con 10 dígitos (área+línea), asumimos Argentina fija
        if (s.length() == 10) {
            return "+54" + s;
        }

        // si ya parece 11 dígitos móvil sin 15 (ej. 11xxxxxxx...), asumimos +549
        if (s.length() == 11) {
            return "+549" + s;
        }

        // fallback: devolver con +54 si solo dígitos y longitud razonable (8-12)
        if (s.matches("\\d{8,12}")) {
            return "+54" + s;
        }

        // no se pudo normalizar con confianza; devolvemos crudo con "+"
        //return "+" + s;
        return s;
    }
}
