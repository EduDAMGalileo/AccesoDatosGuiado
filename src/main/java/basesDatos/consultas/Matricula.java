package basesDatos.consultas;


public class Matricula {

    private String codigoModulo;
    private String nombreModulo;
    private String curso;

    public Matricula() {
    }

    public String getCodigoModulo() {
        return codigoModulo;
    }

    public void setCodigoModulo(String codigoModulo) {
        this.codigoModulo = codigoModulo;
    }

    public String getNombreModulo() {
        return nombreModulo;
    }

    public void setNombreModulo(String nombreModulo) {
        this.nombreModulo = nombreModulo;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    @Override
    public String toString() {
        return codigoModulo + " - " + nombreModulo + " (" + curso + ")";
    }
}