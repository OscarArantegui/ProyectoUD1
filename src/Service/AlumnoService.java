package Service;

import Objetos.Alumno;
import Repository.AlumnoRepository;

import java.io.IOException;
import java.util.List;

public class AlumnoService {
    AlumnoRepository alumnoRepository;
    // Categoria Repository
    //CategoriaRepository .....

    public AlumnoService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    public void crearNuevo(Alumno alumno) throws IOException {
        System.out.println("Creando alumno");
        alumnoRepository.guardar(alumno);
    }

    public List<Alumno> mostrarTodos() throws IOException {
        System.out.println("Mostrando todos los alumnos");
        return alumnoRepository.findAll();
    }
}
