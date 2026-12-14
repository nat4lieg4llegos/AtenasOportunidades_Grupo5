package cl.duoc.atenas.usuarios.model;

public enum Rol {
    ADMINISTRADOR("Administrador"),
    SUPERVISOR("Supervisor comercial"),
    EJECUTIVO("Ejecutivo comercial"),
    MARKETING("Equipo de marketing");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
