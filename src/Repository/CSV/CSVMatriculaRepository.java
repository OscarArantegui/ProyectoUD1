package Repository.CSV;

import Objetos.Alumno;
import Objetos.Asignatura;
import Objetos.Matricula;
import Repository.AlumnoRepository;
import Repository.AsignaturaRepository;
import Repository.MatriculaRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CSVMatriculaRepository implements MatriculaRepository {
    private static final String FILE_PATH = "datos/matriculas.csv";
    private static final String DELIMITER = ",";
    private static final String LIST_DELIMITER = ";";

    // Dependencias para buscar Alumnos y Asignaturas por ID
    private AlumnoRepository alumnoRepo;
    private AsignaturaRepository asignaturaRepo;

    public CSVMatriculaRepository(AlumnoRepository alumnoRepo, AsignaturaRepository asignaturaRepo) {
        this.alumnoRepo = alumnoRepo;
        this.asignaturaRepo = asignaturaRepo;
        try {
            Files.createDirectories(Paths.get(FILE_PATH).getParent());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void guardar(Matricula matricula) throws IOException {
        List<Matricula> matriculas = findAll();
        matriculas.removeIf(m -> m.equals(matricula));
        matriculas.add(matricula);

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_PATH), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Matricula m : matriculas) {
                // Convierte la lista de Asignaturas a un string de IDs separados por ";"
                String asignaturaIds = m.getAsignaturas().stream().map(a -> String.valueOf(a.getId())).collect(Collectors.joining(LIST_DELIMITER));

                writer.write(m.getId() + DELIMITER +
                        m.getAlumno().getId() + DELIMITER +
                        m.getFecha().toString() + DELIMITER +
                        asignaturaIds);
                writer.newLine();
            }
        }
    }

    @Override
    public Matricula findByID(int id) {
        // Interfaz no permite IOException
        try {
            return findAll().stream()
                    .filter(m -> m.getId() == id)
                    .findFirst()
                    .orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Matricula> findAll() throws IOException {
        List<Matricula> matriculas = new ArrayList<>();
        if (!Files.exists(Paths.get(FILE_PATH))) {
            return matriculas;
        }

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(DELIMITER);
                // Mínimo 3 partes (id, id_alumno, fecha). La 4ª (asignaturas) es opcional.
                if (parts.length >= 3) {
                    try {
                        int id = Integer.parseInt(parts[0]);
                        int idAlumno = Integer.parseInt(parts[1]);
                        LocalDate fecha = LocalDate.parse(parts[2]);

                        // 1. Buscar el Alumno
                        Alumno alumno = alumnoRepo.findByID(idAlumno);
                        if (alumno == null) {
                            System.err.println("Error: No se encontró Alumno con ID " + idAlumno + " para Matrícula " + id);
                            continue;
                        }

                        Matricula matricula = new Matricula(id, alumno, fecha);

                        // 2. Buscar Asignaturas (si existen)
                        if (parts.length == 4 && !parts[3].isEmpty()) {
                            String[] asignaturaIds = parts[3].split(LIST_DELIMITER);
                            for (String asigIdStr : asignaturaIds) {
                                int asigId = Integer.parseInt(asigIdStr);
                                Asignatura asignatura = asignaturaRepo.findByID(asigId);
                                if (asignatura != null) {
                                    matricula.addAsignatura(asignatura);
                                } else {
                                    System.err.println("Error: No se encontró Asignatura con ID " + asigId + " para Matrícula " + id);
                                }
                            }
                        }
                        matriculas.add(matricula);

                    } catch (Exception e) {
                        System.err.println("Error al parsear línea CSV (Matricula): " + line);
                        e.printStackTrace();
                    }
                }
            }
        }
        return matriculas;
    }
}