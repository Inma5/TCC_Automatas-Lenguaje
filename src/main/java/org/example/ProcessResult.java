package org.example;

import java.util.List;

public class ProcessResult {
    private final Estado estadoFinal;
    private final List<Transicion> trace;

    public ProcessResult(Estado estadoFinal, List<Transicion> trace) {
        this.estadoFinal = estadoFinal;
        this.trace = trace;
    }

    public Estado getEstadoFinal() { return estadoFinal; }
    public List<Transicion> getTrace() { return trace; }
}