package Repository;

import Objetos.Asignatura;

import java.io.IOException;
import java.util.List;

public interface AsignaturaRepository {
    void guardar(Asignatura asignatura) throws IOException;

    Asignatura findByID(int id);

    List<Asignatura> findAll() throws IOException;
}
