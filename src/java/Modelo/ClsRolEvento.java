package Modelo;

public class ClsRolEvento {
    private int idRe;
    private int idEvento;
    private int rolEvento; // 2 = Organizador
    private int idUsuario;

    // Constructor vacío
    public ClsRolEvento() {
    }

    // Constructor con parámetros
    public ClsRolEvento(int idRe, int idEvento, int rolEvento, int idUsuario) {
        this.idRe = idRe;
        this.idEvento = idEvento;
        this.rolEvento = rolEvento;
        this.idUsuario = idUsuario;
    }

    // Getters y Setters
    public int getIdRe() {
        return idRe;
    }

    public void setIdRe(int idRe) {
        this.idRe = idRe;
    }

    public int getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(int idEvento) {
        this.idEvento = idEvento;
    }

    public int getRolEvento() {
        return rolEvento;
    }

    public void setRolEvento(int rolEvento) {
        this.rolEvento = rolEvento;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    @Override
    public String toString() {
        return "ClsRolEvento{" +
                "idRe=" + idRe +
                ", idEvento=" + idEvento +
                ", rolEvento=" + rolEvento +
                ", idUsuario=" + idUsuario +
                '}';
    }
}