package Repository.XML;

import Objetos.Alumno;
import Repository.AlumnoRepository;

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
import java.util.ArrayList;
import java.util.List;

public class XMLAlumnoRepository implements AlumnoRepository {
    private static final String FILE_PATH = "datos/alumnos.xml";
    private static final String ROOT_TAG = "Alumnos";
    private static final String ITEM_TAG = "Alumno";

    public XMLAlumnoRepository() {
        try {
            Files.createDirectories(Paths.get(FILE_PATH).getParent());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Carga el documento XML del disco o crea uno nuevo si no existe.
     */
    private Document getDocument() throws Exception {
        File file = new File(FILE_PATH);
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();

        if (file.exists() && file.length() > 0) {
            return db.parse(file); // Parsear el fichero existente
        } else {
            Document doc = db.newDocument();
            doc.appendChild(doc.createElement(ROOT_TAG)); // Crear el nodo raíz
            return doc;
        }
    }

    /**
     * Guarda el documento XML en el disco.
     */
    private void saveDocument(Document doc) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes"); // Para que el XML se vea bonito (indentado)
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(new File(FILE_PATH));
        t.transform(source, result);
    }

    /**
     * Crear un nodo de texto (ej: <nombre>Juan</nombre>)
     */
    private void createSimpleElement(Document doc, Element parent, String tagName, String value) {
        Element element = doc.createElement(tagName);
        element.setTextContent(value);
        parent.appendChild(element);
    }

    /**
     * Leer el texto de un nodo
     */
    private String getElementValue(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return null;
    }

    @Override
    public void guardar(Alumno alumno) throws IOException {
        try {
            Document doc = getDocument();
            Element root = doc.getDocumentElement();

            // 1. Buscar si el alumno ya existe para actualizarlo
            NodeList nodes = root.getElementsByTagName(ITEM_TAG);
            Node oldNode = null;
            for (int i = 0; i < nodes.getLength(); i++) {
                Element elem = (Element) nodes.item(i);
                int id = Integer.parseInt(getElementValue(elem, "id"));
                if (id == alumno.getId()) {
                    oldNode = nodes.item(i);
                    break;
                }
            }

            // 2. Crear el nuevo elemento Alumno
            Element elemAlumno = doc.createElement(ITEM_TAG);
            createSimpleElement(doc, elemAlumno, "id", String.valueOf(alumno.getId()));
            createSimpleElement(doc, elemAlumno, "nombre", alumno.getNombre());
            createSimpleElement(doc, elemAlumno, "email", alumno.getEmail());

            // 3. Reemplazar el viejo o añadir el nuevo
            if (oldNode != null) {
                root.replaceChild(elemAlumno, oldNode);
            } else {
                root.appendChild(elemAlumno);
            }

            // 4. Guardar el XML
            saveDocument(doc);

        } catch (Exception e) {
            throw new IOException("Error al guardar el alumno en XML", e);
        }
    }

    @Override
    public Alumno findByID(int id) throws IOException {
        return findAll().stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Alumno> findAll() throws IOException {
        List<Alumno> alumnos = new ArrayList<>();
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName(ITEM_TAG);

            for (int i = 0; i < nodes.getLength(); i++) {
                Node node = nodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) node;

                    int id = Integer.parseInt(getElementValue(elem, "id"));
                    String nombre = getElementValue(elem, "nombre");
                    String email = getElementValue(elem, "email");

                    alumnos.add(new Alumno(id, nombre, email));
                }
            }
        } catch (Exception e) {
            // Si el fichero está vacío o corrupto, simplemente devolvemos una lista vacía
            if (e instanceof org.xml.sax.SAXParseException && e.getMessage().contains("Premature end of file")) {
                return alumnos;
            }
            throw new IOException("Error al leer todos los alumnos de XML", e);
        }
        return alumnos;
    }
}