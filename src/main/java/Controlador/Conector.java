/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import com.mongodb.MongoWriteException;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Sorts;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import org.bson.Document;
import org.bson.types.ObjectId;

/**
 *
 * @author anago
 */
public class Conector {

    private final String db = "Gomez_Jurado_Ana_ADUD05"; //Nombre de la bd
    private final String url = "mongodb://localhost:27017"; //URL de conexión local con MongoDB
    private final String urlatlas = "urlatlas"; 

    
    MongoDatabase mdb; // Objeto base de datos

    public Conector() {
    }

    
    /* Método para conectar la base de datos y da true si es correcta */
    public boolean conectar() {
        boolean b = false;

        MongoClient mongo = MongoClients.create(url);
        if (mongo != null) { //Si el cliente es nulo, obtengo la bd
            mdb = mongo.getDatabase(db);
            b = true;
        } else {
            JOptionPane.showMessageDialog(null, "Error de conexion con MongoDB", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return b;
    }

    /* Método para insertar un nuevo continente en la coleccion */
    public boolean altaContinentes(String nombreC) {
        boolean b = false;
        if (nombreC != null) { // Valido que el nombre no es nulo
            //Obtengo la colección
            MongoCollection<Document> coleccion = mdb.getCollection("continentes");
            try {
                //Creo el documento
                Document continente = new Document("nombre", nombreC);
                coleccion.insertOne(continente); //Insero el documento
                b = true;
            } catch (MongoWriteException e) {
                if (e.getCode() == 11000) { //Error por duplicado
                    System.err.println("Error: Duplicidad en al clave");
                } else {
                    System.err.println("Error de escritura en Mongo");
                }
            }

        } else {
            System.err.println("Continente sin valor");
        }

        return b;
    }

    /* Inserto un país relacionándolo con un continente mediante un ObkectId */
    public boolean altaPaises(String nombreP, long numHabitantes, String nombreC) {
        boolean b = false;
        if (nombreP != null) {
            //Creo las colecciones
            MongoCollection<Document> paises = mdb.getCollection("paises");
            MongoCollection<Document> continentes = mdb.getCollection("continentes");

            //Busco el continente por nombre
            Document continente = continentes.find(new Document("nombre", nombreC)).first();

            //Obtengo el _id que es la clave primaria de Mongo
            ObjectId continenteid = continente.getObjectId("_id");

            try {
                //Creo el documento país con referencia al continente
                Document pais = new Document("nombrePais", nombreP)
                        .append("numHabitantes", numHabitantes)
                        .append("nombreContinente", continenteid);
                paises.insertOne(pais);
                b = true;
            } catch (MongoWriteException e) {
                if (e.getCode() == 11000) {
                    System.err.println("Error: Duplicidad en al clave");
                } else {
                    System.err.println("Error de escritura en Mongo");
                }
            }

        } else {
            System.err.println("Pais sin valor");
        }

        return b;
    }

    //Compruebo que existe un continente por su nombre
    public boolean existeContinente(String nombreC) {

        MongoCollection<Document> coleccion = mdb.getCollection("continentes");

        Document filtro = new Document("nombre", nombreC);
        //Usando .find y .first para buscar los documentos con el msimo filtro
        // y first para qeudarme solo con el primero
        Document resultado = coleccion.find(filtro).first();

        return resultado != null;
    }
    
    //Compruebo que existe un pais  por su nombre
    public boolean existePais(String nombreP) {

        MongoCollection<Document> coleccion = mdb.getCollection("paises");

        Document filtro = new Document("nombrePais", nombreP);
        Document resultado = coleccion.find(filtro).first();

        return resultado != null;
    }

    // Devuelvo una listar con todos los continentes
    public ArrayList<Document> listarContinentes() {
        ArrayList<Document> lista = new ArrayList<>();

        MongoCollection<Document> coleccion = mdb.getCollection("continentes");

        FindIterable<Document> documentos = coleccion.find();

        for (Document doc : documentos) {
            lista.add(doc);
        }

        return lista;
    }
    
    // Devuelvo una listar con todos los paises
    public ArrayList<Document> listarPaises() {
        ArrayList<Document> lista = new ArrayList<>();

        MongoCollection<Document> coleccion = mdb.getCollection("paises");

        FindIterable<Document> documentos = coleccion.find();

        for (Document doc : documentos) {
            lista.add(doc);
        }

        return lista;
    }

    // Elimino un país por el nombre
    public boolean EliminarPais(String nombrePais) {
        boolean b = false;

        MongoCollection<Document> col = mdb.getCollection("paises");

        Document doc = new Document("nombrePais", nombrePais);

        //Compruebo que el filtro no es null
        if (doc != null) {
            col.findOneAndDelete(doc);
            b = true;
        }
        return b;
    }

    // Listo los países de un continente y ordeno alfabéticamente por el nombre
    public ArrayList<Document> listarPaisesPorContinente(String nombreContinente) {
        ArrayList<Document> lista = new ArrayList<>();

        //Si no hay conexión, devuelvo la lista
        if (mdb == null) {
            return lista;
        }

        MongoCollection<Document> coleccion = mdb.getCollection("paises");

        // Filtrar por continente y ordenar por nombrePais ascendente
        FindIterable<Document> documentos = coleccion.find(new Document("nombreContinente", nombreContinente))
                .sort(Sorts.ascending("nombrePais"));

        for (Document doc : documentos) {
            lista.add(doc);
        }

        return lista;
    }

}
