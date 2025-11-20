package Repository.CSV;

import Objetos.Asignatura;
import Repository.AsignaturaRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class CSVAsignaturaRepository implements AsignaturaRepository {
    private static final String FILE_PATH = "datos/asignaturas.csv";
    private static final String DELIMITER = ",";

    public CSVAsignaturaRepository() {
        try {
            Files.createDirectories(Paths.get(FILE_PATH).getParent());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void guardar(Asignatura asignatura) throws IOException {
        List<Asignatura> asignaturas = findAll();
        asignaturas.removeIf(a -> a.equals(asignatura));
        asignaturas.add(asignatura);

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_PATH), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Asignatura a : asignaturas) {
                writer.write(a.getId() + DELIMITER + a.getNombre() + DELIMITER + a.getCreditos());
                writer.newLine();
            }
        }
    }

    @Override
    public Asignatura findByID(int id) {
        // Interfaz no permite IOException
        try {
            return findAll().stream()
                    .filter(a -> a.getId() == id)
                    .findFirst()
                    .orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Asignatura> findAll() throws IOException {
        List<Asignatura> asignaturas = new ArrayList<>();
        if (!Files.exists(Paths.get(FILE_PATH))) {
            return asignaturas;
        }

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(DELIMITER);
                if (parts.length == 3) {
                    try {
                        int id = Integer.parseInt(parts[0]);
                        String nombre = parts[1];
                        int creditos = Integer.parseInt(parts[2]);
                        asignaturas.add(new Asignatura(id, nombre, creditos));
                    } catch (NumberFormatException e) {
                        System.err.println("Error al parsear línea CSV (Asignatura): " + line);
                    }
                }
            }
        }
        return asignaturas;
    }
}