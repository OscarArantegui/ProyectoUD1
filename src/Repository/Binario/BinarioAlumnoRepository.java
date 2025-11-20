package Repository.Binario;

import Objetos.Alumno;
import Repository.AlumnoRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BinarioAlumnoRepository implements AlumnoRepository {
    private static final String FILE_PATH = "datos/alumnos.dat";

    public BinarioAlumnoRepository() {
        try {
            Files.createDirectories(Paths.get(FILE_PATH).getParent());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void guardar(Alumno alumno) throws IOException {
        List<Alumno> alumnos = findAll();

        Iterator<Alumno> iterador = alumnos.iterator();
        while (iterador.hasNext()) {
            if (iterador.next().equals(alumno)) {
                iterador.remove();
                break;
            }
        }

        alumnos.add(alumno);

        // Guardar la lista completa
        saveList(alumnos);
    }

    @Override
    public Alumno findByID(int id) throws IOException {
        List<Alumno> alumnos = findAll();

        for (Alumno a : alumnos) {
            if (a.getId() == id) {
                return a;
            }
        }
        return null; // No encontrado
    }

    @Override
    public List<Alumno> findAll() throws IOException {
        File file = new File(FILE_PATH);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {

            return (List<Alumno>) ois.readObject();

        } catch (EOFException | FileNotFoundException e) {//No hay alumnos
            // El fichero está vacío o no existe
            return new ArrayList<>();
        } catch (ClassNotFoundException e) {
            throw new IOException("Error: Definición de clase no encontrada.", e);
        }
    }

    /**
     * Helper privado para escribir la lista entera al fichero binario.
     */
    private void saveList(List<Alumno> alumnos) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(
                        new FileOutputStream(FILE_PATH)))) {
            // Escribimos la lista completa de una sola vez
            oos.writeObject(alumnos);
        }
    }
}