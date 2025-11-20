package Repository.CSV;

import Objetos.Alumno;
import Repository.AlumnoRepository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CSVAlumnoRepository implements AlumnoRepository {
    final String archivo = "datos/alumnos.csv";

    @Override
    public void guardar(Alumno alumno) throws IOException {
        // Abrimos el archivo en modo append
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, true))) {
            // Formato CSV: id,nombre,email
            bw.write(alumno.getId() + "," + alumno.getNombre() + "," + alumno.getEmail());
            bw.newLine();
        }
    }

    @Override
    public Alumno findByID(int id) throws IOException {
        List<Alumno> alumnos = findAll();
        for (Alumno a : alumnos) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    @Override
    public List<Alumno> findAll() throws IOException {
        List<Alumno> alumnos = new ArrayList<>();
        File file = new File(archivo);
        if (!file.exists()) {
            return alumnos;
        }

        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String linea = sc.nextLine();
                String[] partes = linea.split(",");
                if (partes.length == 3) {
                    int id = Integer.parseInt(partes[0]);
                    String nombre = partes[1];
                    String email = partes[2];
                    alumnos.add(new Alumno(id, nombre, email));
                }
            }
        }

        return alumnos;
    }
}
