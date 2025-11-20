package Objetos;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Matricula implements Serializable {
    private int id;
    private Alumno alumno;
    private LocalDate fecha;
    private List<Asignatura> asignaturas;

    public Matricula(int id, Alumno alumno, LocalDate fecha) {
        this.id = id;
        this.alumno = alumno;
        this.fecha = fecha;
        this.asignaturas = new ArrayList<>();
    }

    public Matricula() {
        this.asignaturas = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public void setAlumno(Alumno alumno) {
        this.alumno = alumno;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public List<Asignatura> getAsignaturas() {
        return asignaturas;
    }

    public void addAsignatura(Asignatura asignatura) {
        if (!asignaturas.contains(asignatura)) {
            asignaturas.add(asignatura);
        }
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("Matricula: id=" + id + ", alumno=" + alumno.getNombre() + ", fecha=" + fecha + ", asignaturas={");

        for (Asignatura asig : asignaturas) {
            result.append(asig.getNombre()).append("; ");
        }

        result.append("}");
        return result.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Matricula)) return false;
        Matricula that = (Matricula) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
