package org.example.Enums;

public enum EstadoAsistencia {
    PRESENTE("Presente"),
    AUSENTE("Ausente"),
    JUSTIFICADA("Justificada");

    private final String valor;

    EstadoAsistencia(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static EstadoAsistencia desdeValor(String valor) {
        if (valor == null) {
            return null;
        }
        for (EstadoAsistencia estado : values()) {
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
