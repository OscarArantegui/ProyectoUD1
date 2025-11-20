package Service;

import Objetos.Asignatura;
import Repository.AsignaturaRepository;

import java.io.IOException;
import java.util.List;

public class AsignaturaService {
    AsignaturaRepository asignaturaRepository;

    public AsignaturaService(AsignaturaRepository asignaturaRepository) {
        this.asignaturaRepository = asignaturaRepository;
    }

    public void crearNueva(Asignatura asignatura) throws IOException {
        System.out.println("Creando asignatura");
        asignaturaRepository.guardar(asignatura);
    }

    public List<Asignatura> mostrarTodas() throws IOException {
        System.out.println("Mostrando todas las asignaturas");
        return asignaturaRepository.findAll();
    }
}