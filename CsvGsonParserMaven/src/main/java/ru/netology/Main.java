package ru.netology;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException, ParserConfigurationException, TransformerException, SAXException {
        String[] employee1 = "1, John, Smith, USA, 25".split(",");
        String[] employee2 = "2, Inav,Petrov, RU, 23".split(",");
        //Создание CSV
        List<String[]> employees1 = new ArrayList<>();
        employees1.add(employee1);
        employees1.add(employee2);
        try (CSVWriter writer = new CSVWriter(new FileWriter("data.csv"))) {
            employees1.forEach(writer::writeNext);
        } catch (IOException e) {
            e.printStackTrace();
        }
        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};
        String fileName = "data.csv";
        List<Employee> list1 = parseCSV(columnMapping, fileName);
        String json1 = listToJson(list1);
        String jsonFilename1 = "data.json";
        writeString(json1, jsonFilename1);

        //Создание XML
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.newDocument();
        Element root = document.createElement("root");
        document.appendChild(root);

        Element employeeXml1 = document.createElement("employee1");
        root.appendChild(employeeXml1);
        employeeXml1.setAttribute("id", "1");
        employeeXml1.setAttribute("firstName", "John");
        employeeXml1.setAttribute("lastName", "Smith");
        employeeXml1.setAttribute("country", "USA");
        employeeXml1.setAttribute("age", "25");

        Element employeeXml2 = document.createElement("employee2");
        root.appendChild(employeeXml2);
        employeeXml2.setAttribute("id", "2");
        employeeXml2.setAttribute("firstName", "Ivan");
        employeeXml2.setAttribute("lastName", "Petrov");
        employeeXml2.setAttribute("country", "RU");
        employeeXml2.setAttribute("age", "23");

        DOMSource domSource = new DOMSource(document);
        StreamResult streamResult = new StreamResult(new File("data.xml"));
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.transform(domSource, streamResult);

        String xmlFileName = "data.xml";
        List<Employee> list2 = parseXML(xmlFileName);
        String json2 = listToJson(list2);
        String jsonFileName2 = "data2.json";
        writeString(json2, jsonFileName2);
    }

    public static List<Employee> parseXML(String xmlFileName) throws ParserConfigurationException, IOException, SAXException {
        List<Employee> xmlEmployee = new ArrayList<>();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new File(xmlFileName));
        NodeList nodeList = document.getElementsByTagName("Employee");
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (Node.ELEMENT_NODE == node.getNodeType()) {
                Element element = (Element) node;
                xmlEmployee.add(new Employee(
                        Integer.parseInt(element.getElementsByTagName("id").item(0).getTextContent()),
                        element.getElementsByTagName("firstName").item(1).getTextContent(),
                        element.getElementsByTagName("lastName").item(2).getTextContent(),
                        element.getElementsByTagName("country").item(3).getTextContent(),
                        Integer.parseInt(element.getElementsByTagName("age").item(4).getTextContent())));
            }
        }
        return xmlEmployee;
    }

    public static void writeString(String json, String jsonFilename) {
        try (FileWriter file = new FileWriter(jsonFilename)) {
            file.write(json);
            file.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String listToJson(List<Employee> list) {
        GsonBuilder builder = new GsonBuilder();
        Gson gson = builder.setPrettyPrinting().create();
        Type listType = new TypeToken<List<Employee>>() {
        }.getType();
        return gson.toJson(list, listType);
    }

    public static List<Employee> parseCSV(String[] columnMapping, String fileName) {

        try (CSVReader csvReader = new CSVReader(new FileReader(fileName))) {
            ColumnPositionMappingStrategy<Employee> strategy = new ColumnPositionMappingStrategy<>();
            strategy.setType(Employee.class);
            strategy.setColumnMapping(columnMapping);
            CsvToBean<Employee> csv = new CsvToBeanBuilder<Employee>(csvReader)
                    .withMappingStrategy(strategy)
                    .build();
            return csv.parse();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
