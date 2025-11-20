package Repository;

import Objetos.Alumno;

import java.io.IOException;
import java.util.List;

public interface AlumnoRepository {
    void guardar(Alumno alumno) throws IOException;

    Alumno findByID(int id) throws IOException;

    List<Alumno> findAll() throws IOException;
}
