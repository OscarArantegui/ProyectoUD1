package Repository.XML;

import Objetos.Alumno;
import Objetos.Asignatura;
import Objetos.Matricula;
import Repository.MatriculaRepository;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class XMLMatriculaRepository implements MatriculaRepository {
    private static final String FILE_PATH = "datos/matriculas.xml";
    private static final String ROOT_TAG = "Matriculas";
    private static final String ITEM_TAG = "Matricula";

    public XMLMatriculaRepository() {
        try {
            Files.createDirectories(Paths.get(FILE_PATH).getParent());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- Helpers (getDocument, saveDocument, createSimpleElement, getElementValue) ---
    // (Estos métodos son idénticos a los de XMLAlumnoRepository)

    private Document getDocument() throws Exception {
        File file = new File(FILE_PATH);
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();

        if (file.exists() && file.length() > 0) {
            return db.parse(file);
        } else {
            Document doc = db.newDocument();
            doc.appendChild(doc.createElement(ROOT_TAG));
            return doc;
        }
    }

    private void saveDocument(Document doc) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(new File(FILE_PATH));
        t.transform(source, result);
    }

    private void createSimpleElement(Document doc, Element parent, String tagName, String value) {
        Element element = doc.createElement(tagName);
        element.setTextContent(value);
        parent.appendChild(element);
    }

    private String getElementValue(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return null;
    }

    // --- Métodos de la Interfaz ---

    @Override
    public void guardar(Matricula matricula) throws IOException {
        try {
            Document doc = getDocument();
            Element root = doc.getDocumentElement();

            // 1. Buscar si la matrícula ya existe
            NodeList nodes = root.getElementsByTagName(ITEM_TAG);
            Node oldNode = null;
            for (int i = 0; i < nodes.getLength(); i++) {
                Element elem = (Element) nodes.item(i);
                int id = Integer.parseInt(getElementValue(elem, "id"));
                if (id == matricula.getId()) {
                    oldNode = nodes.item(i);
                    break;
                }
            }

            // 2. Crear el nuevo elemento Matricula
            Element elemMatricula = doc.createElement(ITEM_TAG);
            createSimpleElement(doc, elemMatricula, "id", String.valueOf(matricula.getId()));
            createSimpleElement(doc, elemMatricula, "fecha", matricula.getFecha().toString());

            // 3. Añadir el Alumno (anidado)
            Element elemAlumno = doc.createElement("Alumno");
            createSimpleElement(doc, elemAlumno, "id", String.valueOf(matricula.getAlumno().getId()));
            createSimpleElement(doc, elemAlumno, "nombre", matricula.getAlumno().getNombre());
            createSimpleElement(doc, elemAlumno, "email", matricula.getAlumno().getEmail());
            elemMatricula.appendChild(elemAlumno);

            // 4. Añadir la Lista de Asignaturas (anidada)
            Element elemAsignaturas = doc.createElement("Asignaturas");
            for (Asignatura asig : matricula.getAsignaturas()) {
                Element elemAsig = doc.createElement("Asignatura");
                createSimpleElement(doc, elemAsig, "id", String.valueOf(asig.getId()));
                createSimpleElement(doc, elemAsig, "nombre", asig.getNombre());
                createSimpleElement(doc, elemAsig, "creditos", String.valueOf(asig.getCreditos()));
                elemAsignaturas.appendChild(elemAsig);
            }
            elemMatricula.appendChild(elemAsignaturas);

            // 5. Reemplazar o añadir
            if (oldNode != null) {
                root.replaceChild(elemMatricula, oldNode);
            } else {
                root.appendChild(elemMatricula);
            }

            // 6. Guardar
            saveDocument(doc);

        } catch (Exception e) {
            throw new IOException("Error al guardar la matrícula en XML", e);
        }
    }

    @Override
    public Matricula findByID(int id) {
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
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName(ITEM_TAG); // Lista de <Matricula>

            for (int i = 0; i < nodes.getLength(); i++) {
                Node node = nodes.item(i);
                if (node.getNodeType() != Node.ELEMENT_NODE) continue;

                Element elemMatricula = (Element) node;

                // 1. Leer datos simples de Matricula
                int id = Integer.parseInt(getElementValue(elemMatricula, "id"));
                LocalDate fecha = LocalDate.parse(getElementValue(elemMatricula, "fecha"));

                // 2. Leer el Alumno anidado
                Element elemAlumno = (Element) elemMatricula.getElementsByTagName("Alumno").item(0);
                int idAlumno = Integer.parseInt(getElementValue(elemAlumno, "id"));
                String nombreAlumno = getElementValue(elemAlumno, "nombre");
                String emailAlumno = getElementValue(elemAlumno, "email");
                Alumno alumno = new Alumno(idAlumno, nombreAlumno, emailAlumno);

                Matricula matricula = new Matricula(id, alumno, fecha);

                // 3. Leer la lista de Asignaturas anidadas
                Element elemAsignaturas = (Element) elemMatricula.getElementsByTagName("Asignaturas").item(0);
                NodeList listaAsig = elemAsignaturas.getElementsByTagName("Asignatura");

                for (int j = 0; j < listaAsig.getLength(); j++) {
                    Element elemAsig = (Element) listaAsig.item(j);

                    int idAsig = Integer.parseInt(getElementValue(elemAsig, "id"));
                    String nombreAsig = getElementValue(elemAsig, "nombre");
                    int creditosAsig = Integer.parseInt(getElementValue(elemAsig, "creditos"));

                    matricula.addAsignatura(new Asignatura(idAsig, nombreAsig, creditosAsig));
                }

                matriculas.add(matricula);
            }
        } catch (Exception e) {
            if (e instanceof org.xml.sax.SAXParseException && e.getMessage().contains("Premature end of file")) {
                return matriculas; // Fichero vacío, devuelve lista vacía
            }
            throw new IOException("Error al leer todas las matrículas de XML", e);
        }
        return matriculas;
    }
}