package Consola;

import Config.ConfigLoader;
import Objetos.*;
import Repository.*;
import Repository.Binario.*;
import Repository.CSV.*;
import Repository.XML.*;
import Service.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.InputMismatchException; // Importar para manejo de errores
import java.util.List;
import java.util.Scanner;

public class Menu {
    private Scanner scanner;

    // Repositorios
    private AlumnoRepository alumnoRepository;
    private AsignaturaRepository asignaturaRepository;
    private MatriculaRepository matriculaRepository;

    // Servicios
    private AlumnoService alumnoService;
    private AsignaturaService asignaturaService;
    private MatriculaService matriculaService;

    public Menu() {
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        Menu menu = new Menu();
        menu.run();
    }

    public void run() {
        //Persistencia
        String metodo = ConfigLoader.getMetodoPersistencia();
        System.out.println("Cargando persistencia usando: " + metodo);

        switch (metodo) {
            case "CSV":
                alumnoRepository = new CSVAlumnoRepository();
                asignaturaRepository = new CSVAsignaturaRepository();
                matriculaRepository = new CSVMatriculaRepository(alumnoRepository, asignaturaRepository);
                break;
            case "XML":
                alumnoRepository = new XMLAlumnoRepository();
                asignaturaRepository = new XMLAsignaturaRepository();
                matriculaRepository = new XMLMatriculaRepository();
                break;
            case "BINARIO":
            default:
                alumnoRepository = new BinarioAlumnoRepository();
                asignaturaRepository = new BinarioAsignaturaRepository();
                matriculaRepository = new BinarioMatriculaRepository();
                break;
        }

        alumnoService = new AlumnoService(alumnoRepository);
        asignaturaService = new AsignaturaService(asignaturaRepository);
        matriculaService = new MatriculaService(matriculaRepository);

        int opcion = -1;
        do {
            try {
                System.out.println("\n--- MENÚ PRINCIPAL ---");
                System.out.println("1. Gestionar Alumnos");
                System.out.println("2. Gestionar Asignaturas");
                System.out.println("3. Gestionar Matrículas");
                System.out.println("0. Salir");
                System.out.print("Seleccione una opción: ");

                opcion = scanner.nextInt();
                scanner.nextLine();

                switch (opcion) {
                    case 1:
                        gestionarAlumnos();
                        break;
                    case 2:
                        gestionarAsignaturas();
                        break;
                    case 3:
                        gestionarMatriculas();
                        break;
                    case 0:
                        System.out.println("Saliendo del programa. ¡Adiós!");
                        break;
                    default:
                        System.out.println("Opción no válida. Inténtelo de nuevo.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Error: Debe introducir un número.");
                scanner.nextLine();
                opcion = -1;
            }
        } while (opcion != 0);

        scanner.close();
    }

    // --- Gestión de Alumnos ---

    private void gestionarAlumnos() {
        int opcion = -1;
        do {
            try {
                System.out.println("\n--- ALUMNOS ---");
                System.out.println("1. Crear Alumno");
                System.out.println("2. Mostrar Todos los Alumnos");
                System.out.println("0. Volver al Menú Principal");
                System.out.print("Opción: ");

                opcion = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer

                switch (opcion) {
                    case 1:
                        crearAlumno();
                        break;
                    case 2:
                        mostrarAlumnos();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Error: Debe introducir un número.");
                scanner.nextLine();
                opcion = -1;
            }
        } while (opcion != 0);
    }

    private void crearAlumno() {
        try {
            System.out.println("--- Crear Nuevo Alumno ---");
            System.out.print("ID: ");
            int id = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Nombre: ");
            String nombre = scanner.nextLine();

            System.out.print("Email: ");
            String email = scanner.nextLine();

            Alumno alumno = new Alumno(id, nombre, email);
            alumnoService.crearNuevo(alumno);
            System.out.println("¡Alumno guardado con éxito!");

        } catch (InputMismatchException e) {
            System.err.println("Error: El ID debe ser un número.");
            scanner.nextLine();
        } catch (IOException e) {
            System.err.println("Error al guardar el alumno: " + e.getMessage());
        }
    }

    private void mostrarAlumnos() {
        try {
            System.out.println("--- Lista de Alumnos ---");
            List<Alumno> alumnos = alumnoService.mostrarTodos();
            if (alumnos.isEmpty()) {
                System.out.println("No hay alumnos registrados.");
            } else {
                for (Alumno alu : alumnos) {
                    System.out.println(alu);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer los alumnos: " + e.getMessage());
        }
    }

    // --- Gestión de Asignaturas ---

    private void gestionarAsignaturas() {
        int opcion = -1;
        do {
            try {
                System.out.println("\n--- ASIGNATURAS ---");
                System.out.println("1. Crear Asignatura");
                System.out.println("2. Mostrar Todas las Asignaturas");
                System.out.println("0. Volver al Menú Principal");
                System.out.print("Opción: ");

                opcion = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer

                switch (opcion) {
                    case 1:
                        crearAsignatura();
                        break;
                    case 2:
                        mostrarAsignaturas();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Error: Debe introducir un número.");
                scanner.nextLine();
                opcion = -1;
            }
        } while (opcion != 0);
    }

    private void crearAsignatura() {
        try {
            System.out.println("--- Crear Nueva Asignatura ---");
            System.out.print("ID: ");
            int id = scanner.nextInt();
            scanner.nextLine(); // Limpiar buffer

            System.out.print("Nombre: ");
            String nombre = scanner.nextLine();

            System.out.print("Créditos: ");
            int creditos = scanner.nextInt();
            scanner.nextLine(); // Limpiar buffer

            Asignatura asignatura = new Asignatura(id, nombre, creditos);
            asignaturaService.crearNueva(asignatura);
            System.out.println("¡Asignatura guardada con éxito!");

        } catch (InputMismatchException e) {
            System.err.println("Error: El ID y los Créditos deben ser números.");
            scanner.nextLine();
        } catch (IOException e) {
            System.err.println("Error al guardar la asignatura: " + e.getMessage());
        }
    }

    private void mostrarAsignaturas() {
        try {
            System.out.println("--- Lista de Asignaturas ---");
            List<Asignatura> asignaturas = asignaturaService.mostrarTodas();
            if (asignaturas.isEmpty()) {
                System.out.println("No hay asignaturas registradas.");
            } else {
                for (Asignatura asig : asignaturas) {
                    System.out.println(asig);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer las asignaturas: " + e.getMessage());
        }
    }

    // --- Gestión de Matrículas ---

    private void gestionarMatriculas() {
        int opcion = -1;
        do {
            try {
                System.out.println("\n--- MATRÍCULAS ---");
                System.out.println("1. Crear Matrícula");
                System.out.println("2. Mostrar Todas las Matrículas");
                System.out.println("0. Volver al Menú Principal");
                System.out.print("Opción: ");

                opcion = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer

                switch (opcion) {
                    case 1:
                        crearMatricula();
                        break;
                    case 2:
                        mostrarMatriculas();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Error: Debe introducir un número.");
                scanner.nextLine();
                opcion = -1;
            }
        } while (opcion != 0);
    }

    private void crearMatricula() {
        try {
            System.out.println("--- Crear Nueva Matrícula ---");
            System.out.print("ID Matrícula: ");
            int idMatricula = scanner.nextInt();
            scanner.nextLine(); // Limpiar buffer

            System.out.print("ID del Alumno: ");
            int idAlumno = scanner.nextInt();
            scanner.nextLine(); // Limpiar buffer

            // 1. Buscar Alumno
            Alumno alumno = alumnoRepository.findByID(idAlumno);
            if (alumno == null) {
                System.err.println("Error: No se encontró ningún alumno con ID " + idAlumno);
                return;
            }

            LocalDate fecha = LocalDate.now();
            Matricula matricula = new Matricula(idMatricula, alumno, fecha);
            System.out.println("Alumno " + alumno.getNombre() + " seleccionado.");
            System.out.println("Fecha de matrícula: " + fecha);

            // 2. Añadir Asignaturas
            System.out.println("Añada asignaturas (introduzca 0 para terminar):");
            int idAsignatura;
            while (true) {
                System.out.print("ID Asignatura: ");
                idAsignatura = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer

                if (idAsignatura == 0) {
                    break;
                }

                Asignatura asignatura = asignaturaRepository.findByID(idAsignatura);
                if (asignatura == null) {
                    System.err.println("Advertencia: No se encontró asignatura con ID " + idAsignatura);
                } else {
                    matricula.addAsignatura(asignatura);
                    System.out.println(" -> " + asignatura.getNombre() + " añadida.");
                }
            }

            // 3. Guardar Matrícula
            matriculaService.crearNueva(matricula);
            System.out.println("¡Matrícula guardada con éxito!");

        } catch (InputMismatchException e) {
            System.err.println("Error: Los IDs deben ser numéricos.");
            scanner.nextLine();
        } catch (IOException e) {
            System.err.println("Error de E/S al crear la matrícula: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarMatriculas() {
        try {
            System.out.println("--- Lista de Matrículas ---");
            List<Matricula> matriculas = matriculaService.mostrarTodas();
            if (matriculas.isEmpty()) {
                System.out.println("No hay matrículas registradas.");
            } else {
                for (Matricula mat : matriculas) {
                    System.out.println(mat);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer las matrículas: " + e.getMessage());
        }
    }
}