package org.example;

public enum Estado {

    INICIO(false),
    VIRAL_LEVE(false),
    GRIPA(true),
    ALERTA_RESP(false),
    CRITICO(true),
    ERROR(false);

    private final boolean esFinal;

    Estado(boolean esFinal) {
        this.esFinal = esFinal;
    }

    public boolean esFinal() {
        return esFinal;
    }

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
