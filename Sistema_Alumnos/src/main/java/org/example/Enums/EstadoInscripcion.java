package org.example.Enums;

public enum EstadoInscripcion {
    PENDIENTE("Pendiente", true),
    ACTIVA("Activa", true),
    CANCELADA("Cancelada", false);

    private final String valor;
    private final boolean ocupaCupo;

    EstadoInscripcion(String valor, boolean ocupaCupo) {
        this.valor = valor;
        this.ocupaCupo = ocupaCupo;
    }

    public String getValor() {
        return valor;
    }

    public boolean ocupaCupo() {
        return ocupaCupo;
    }

    public static EstadoInscripcion desdeValor(String valor) {
        if (valor == null) {
            return null;
        }
        for (EstadoInscripcion estado : values()) {
            if (estado.valor.equalsIgnoreCase(valor.trim())) {
                return estado;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return valor;
    }
}
