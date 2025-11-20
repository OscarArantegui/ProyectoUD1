package Service;

import Objetos.Matricula;
import Repository.MatriculaRepository;

import java.io.IOException;
import java.util.List;

public class MatriculaService {
    MatriculaRepository matriculaRepository;

    public MatriculaService(MatriculaRepository matriculaRepository) {
        this.matriculaRepository = matriculaRepository;
    }

    public void crearNueva(Matricula matricula) throws IOException {
        System.out.println("Creando matrícula");
        matriculaRepository.guardar(matricula);
    }

    public List<Matricula> mostrarTodas() throws IOException {
        System.out.println("Mostrando todas las matrículas");
        return matriculaRepository.findAll();
    }
}