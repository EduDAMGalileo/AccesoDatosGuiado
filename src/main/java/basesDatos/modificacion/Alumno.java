package basesDatos.modificacion;

import java.time.LocalDate;

public class Alumno {

    private int id;
    private String nia;
    private String nombre;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String correo;

    // 1. Constructor vacío (estándar en POJOs / JavaBeans)
    public Alumno() {
    }

    // 2. Constructor sin id: útil antes de hacer INSERT (el id lo genera la BD)
    public Alumno(String nia, String nombre, String apellidos, LocalDate fechaNacimiento, String correo) {
        this.nia = nia;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.correo = correo;
    }

    // 3. Constructor completo: útil al leer filas desde un ResultSet (SELECT)
    public Alumno(int id, String nia, String nombre, String apellidos, LocalDate fechaNacimiento, String correo) {
        this(nia, nombre, apellidos, fechaNacimiento, correo);
        this.id = id;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNia() {
        return nia;
    }

    public void setNia(String nia) {
        this.nia = nia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return String.format("Alumno [id=%d, nia=%s, nombre=%s %s, nacimiento=%s, correo=%s]",
                id, nia, nombre, apellidos, fechaNacimiento, correo);
    }
}