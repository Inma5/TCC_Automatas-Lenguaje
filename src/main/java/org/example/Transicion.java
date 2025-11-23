package org.example;

public record Transicion(Estado desde, Sintoma simbolo, Estado hacia) {
    @Override
    public String toString() {
        return String.format("δ(%s, %s) → %s", desde, simbolo, hacia);
    }
}