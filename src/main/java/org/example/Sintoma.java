package org.example;

import java.util.*;
import java.util.stream.Collectors;

public enum Sintoma {

    FIEBRE("fiebre"),
    TOS_SECA("tos_seca"),
    DOLOR_MUSCULAR("dolor_muscular"),
    DIFICULTAD_RESPIRAR("dificultad_respirar"),
    NAUSEAS("nauseas"),
    VOMITO("vomito"),
    DIARREA("diarrea"),
    CONGESTION("congestion"),
    DOLOR_GARGANTA("dolor_garganta"),
    DOLOR_CABEZA("dolor_cabeza");

    private final String etiqueta;
    private static final Map<String, Sintoma> LOOKUP = new HashMap<>();

    static {
        for (Sintoma s : values()) {
            LOOKUP.put(s.etiqueta.toLowerCase(), s);
        }
    }

    Sintoma(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static Sintoma desdeTexto(String texto) {
        if (texto == null) return null;
        return LOOKUP.get(texto.trim().toLowerCase());
    }

    public static String listarEtiquetas() {
        return Arrays.stream(values()).map(Sintoma::toString).collect(Collectors.joining(", "));
    }
}