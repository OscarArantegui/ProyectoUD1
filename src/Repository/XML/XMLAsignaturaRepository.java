package Repository.XML;

import Objetos.Asignatura;
import Repository.AsignaturaRepository;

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

public class XMLAsignaturaRepository implements AsignaturaRepository {
    private static final String FILE_PATH = "datos/asignaturas.xml";
    private static final String ROOT_TAG = "Asignaturas";
    private static final String ITEM_TAG = "Asignatura";

    public XMLAsignaturaRepository() {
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
    public void guardar(Asignatura asignatura) throws IOException {
        try {
            Document doc = getDocument();
            Element root = doc.getDocumentElement();

            NodeList nodes = root.getElementsByTagName(ITEM_TAG);
            Node oldNode = null;
            for (int i = 0; i < nodes.getLength(); i++) {
                Element elem = (Element) nodes.item(i);
                int id = Integer.parseInt(getElementValue(elem, "id"));
                if (id == asignatura.getId()) {
                    oldNode = nodes.item(i);
                    break;
                }
            }

            Element elemAsig = doc.createElement(ITEM_TAG);
            createSimpleElement(doc, elemAsig, "id", String.valueOf(asignatura.getId()));
            createSimpleElement(doc, elemAsig, "nombre", asignatura.getNombre());
            createSimpleElement(doc, elemAsig, "creditos", String.valueOf(asignatura.getCreditos()));

            if (oldNode != null) {
                root.replaceChild(elemAsig, oldNode);
            } else {
                root.appendChild(elemAsig);
            }

            saveDocument(doc);

        } catch (Exception e) {
            throw new IOException("Error al guardar la asignatura en XML", e);
        }
    }

    @Override
    public Asignatura findByID(int id) {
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
        try {
            Document doc = getDocument();
            NodeList nodes = doc.getElementsByTagName(ITEM_TAG);

            for (int i = 0; i < nodes.getLength(); i++) {
                Node node = nodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) node;

                    int id = Integer.parseInt(getElementValue(elem, "id"));
                    String nombre = getElementValue(elem, "nombre");
                    int creditos = Integer.parseInt(getElementValue(elem, "creditos"));

                    asignaturas.add(new Asignatura(id, nombre, creditos));
                }
            }
        } catch (Exception e) {
            if (e instanceof org.xml.sax.SAXParseException && e.getMessage().contains("Premature end of file")) {
                return asignaturas;
            }
            throw new IOException("Error al leer todas las asignaturas de XML", e);
        }
        return asignaturas;
    }
}