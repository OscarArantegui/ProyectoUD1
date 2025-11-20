package Repository;

import Objetos.Matricula;

import java.io.IOException;
import java.util.List;

public interface MatriculaRepository {
    void guardar(Matricula matricula) throws IOException;

    Matricula findByID(int id);

    List<Matricula> findAll() throws IOException;
}
