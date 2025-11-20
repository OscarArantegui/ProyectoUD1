package Repository.Binario;

import Objetos.Asignatura;
import Repository.AsignaturaRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BinarioAsignaturaRepository implements AsignaturaRepository {
    private static final String FILE_PATH = "datos/asignaturas.dat";

    public BinarioAsignaturaRepository() {
        try {
            Files.createDirectories(Paths.get(FILE_PATH).getParent());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void guardar(Asignatura asignatura) throws IOException {
        List<Asignatura> asignaturas = findAll();

        Iterator<Asignatura> iterador = asignaturas.iterator();
        while (iterador.hasNext()) {
            if (iterador.next().equals(asignatura)) {
                iterador.remove();
                break;
            }
        }

        asignaturas.add(asignatura);
        saveList(asignaturas);
    }

    @Override
    public Asignatura findByID(int id) {
        try {
            List<Asignatura> asignaturas = findAll();

            for (Asignatura a : asignaturas) {
                if (a.getId() == id) {
                    return a;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Asignatura> findAll() throws IOException {
        File file = new File(FILE_PATH);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {

            return (List<Asignatura>) ois.readObject();

        } catch (EOFException | FileNotFoundException e) {//No hay asignaturas
            return new ArrayList<>();
        } catch (ClassNotFoundException e) {
            throw new IOException("Error: Definición de clase no encontrada.", e);
        }
    }

    private void saveList(List<Asignatura> asignaturas) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(
                        new FileOutputStream(FILE_PATH)))) {
            oos.writeObject(asignaturas);
        }
    }
}