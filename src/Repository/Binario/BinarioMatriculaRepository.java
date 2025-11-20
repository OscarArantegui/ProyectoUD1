package Repository.Binario;

import Objetos.Matricula;
import Repository.MatriculaRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BinarioMatriculaRepository implements MatriculaRepository {
    private static final String FILE_PATH = "datos/matriculas.dat";

    public BinarioMatriculaRepository() {
        try {
            Files.createDirectories(Paths.get(FILE_PATH).getParent());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void guardar(Matricula matricula) throws IOException {
        List<Matricula> matriculas = findAll();

        Iterator<Matricula> iterador = matriculas.iterator();
        while (iterador.hasNext()) {
            if (iterador.next().equals(matricula)) {
                iterador.remove();
                break;
            }
        }

        matriculas.add(matricula);
        saveList(matriculas);
    }

    @Override
    public Matricula findByID(int id) {
        try {
            List<Matricula> matriculas = findAll();

            for (Matricula m : matriculas) {
                if (m.getId() == id) {
                    return m;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Matricula> findAll() throws IOException {
        File file = new File(FILE_PATH);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {

            return (List<Matricula>) ois.readObject();

        } catch (EOFException | FileNotFoundException e) { //No hay matriculas
            return new ArrayList<>();
        } catch (ClassNotFoundException e) {
            throw new IOException("Error: Definición de clase no encontrada.", e);
        }
    }

    private void saveList(List<Matricula> matriculas) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(FILE_PATH)))) {
            oos.writeObject(matriculas);
        }
    }
}