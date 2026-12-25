package modelo;

public class Estudiante extends Persona {
    private String curso;

    public Estudiante(){}

    public Estudiante (int id, String nombre, String rut, String curso, String correo) {
        super(id, nombre, rut, correo);
        this.curso = curso;
    }

    @Override
    public String getDescripcion() {
        return "Estudiante: " + nombre + " - " + curso;
    }

    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
}

