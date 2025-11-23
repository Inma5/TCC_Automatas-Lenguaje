package org.example;

import java.util.*;
import java.util.stream.Collectors;

public class AutomataMedico {

    private final Estado estadoInicial = Estado.INICIO;

    // Puntuaciones: qué tanto un síntoma apunta a un estado.
    private static final Map<Sintoma, Map<Estado, Integer>> PUNTUACIONES = new EnumMap<>(Sintoma.class);

    static {
        // Síntomas Leves
        PUNTUACIONES.put(Sintoma.CONGESTION, Map.of(Estado.VIRAL_LEVE, 2, Estado.GRIPA, 1));
        PUNTUACIONES.put(Sintoma.NAUSEAS, Map.of(Estado.VIRAL_LEVE, 2));
        PUNTUACIONES.put(Sintoma.DIARREA, Map.of(Estado.VIRAL_LEVE, 1));

        // Síntomas Moderados
        PUNTUACIONES.put(Sintoma.FIEBRE, Map.of(Estado.GRIPA, 3, Estado.VIRAL_LEVE, 1));
        PUNTUACIONES.put(Sintoma.DOLOR_CABEZA, Map.of(Estado.GRIPA, 2, Estado.VIRAL_LEVE, 1));
        PUNTUACIONES.put(Sintoma.DOLOR_MUSCULAR, Map.of(Estado.GRIPA, 3));
        PUNTUACIONES.put(Sintoma.TOS_SECA, Map.of(Estado.GRIPA, 3));

        // Síntomas Graves
        PUNTUACIONES.put(Sintoma.DOLOR_GARGANTA, Map.of(Estado.CRITICO, 4));
        PUNTUACIONES.put(Sintoma.VOMITO, Map.of(Estado.CRITICO, 5));
        PUNTUACIONES.put(Sintoma.DIFICULTAD_RESPIRAR, Map.of(Estado.CRITICO, 10, Estado.ALERTA_RESP, 5));
    }

    // Mapa para reconstruir la ruta más lógica hacia un diagnóstico
    private static final Map<Estado, Estado> RUTA_LOGICA = new EnumMap<>(Estado.class);

    static {
        RUTA_LOGICA.put(Estado.VIRAL_LEVE, Estado.INICIO);
        RUTA_LOGICA.put(Estado.GRIPA, Estado.VIRAL_LEVE);
        RUTA_LOGICA.put(Estado.ALERTA_RESP, Estado.GRIPA);
        RUTA_LOGICA.put(Estado.CRITICO, Estado.ALERTA_RESP);
    }

    public ProcessResult procesarSintomas(List<Sintoma> sintomas) {
        if (sintomas == null || sintomas.isEmpty()) {
            return new ProcessResult(estadoInicial, Collections.emptyList());
        }

        // 1. Calcular la puntuación para cada posible estado
        Map<Estado, Integer> score = new EnumMap<>(Estado.class);
        for (Sintoma s : sintomas) {
            PUNTUACIONES.getOrDefault(s, Collections.emptyMap()).forEach((estado, puntos) ->
                score.merge(estado, puntos, Integer::sum)
            );
        }

        // 2. Encontrar el estado con la puntuación más alta
        Estado diagnostico = score.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(estadoInicial); // Si no hay puntos, el estado es INICIO

        // 3. Reconstruir la traza lógica para llegar al diagnóstico
        List<Transicion> traza = reconstruirTraza(diagnostico, sintomas);

        return new ProcessResult(diagnostico, traza);
    }

    private List<Transicion> reconstruirTraza(Estado diagnostico, List<Sintoma> sintomas) {
        if (diagnostico == estadoInicial) {
            return Collections.emptyList();
        }

        LinkedList<Transicion> traza = new LinkedList<>();
        Estado actual = diagnostico;
        int sintomaIndex = sintomas.size() - 1;

        // Construir la ruta hacia atrás desde el diagnóstico
        while (actual != estadoInicial && RUTA_LOGICA.containsKey(actual)) {
            Estado previo = RUTA_LOGICA.get(actual);
            Sintoma sintomaCausante = (sintomaIndex >= 0) ? sintomas.get(sintomaIndex--) : sintomas.get(0);
            traza.addFirst(new Transicion(previo, sintomaCausante, actual));
            actual = previo;
        }

        return traza;
    }
    
    // Este método ahora solo sirve para que la UI dibuje el diagrama completo
    public List<Transicion> getTransicionesParaDiagrama() {
        return List.of(
            new Transicion(Estado.INICIO, Sintoma.FIEBRE, Estado.VIRAL_LEVE),
            new Transicion(Estado.VIRAL_LEVE, Sintoma.TOS_SECA, Estado.GRIPA),
            new Transicion(Estado.GRIPA, Sintoma.DIFICULTAD_RESPIRAR, Estado.ALERTA_RESP),
            new Transicion(Estado.ALERTA_RESP, Sintoma.VOMITO, Estado.CRITICO)
        );
    }

    public Estado getEstadoInicial() {
        return estadoInicial;
    }
}