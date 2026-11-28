package es.dam.ut2;

import java.io.File;
import java.io.IOException;

public class Main {

    static void main() throws IOException {

        String archivo = cargarArchivo();
        if (archivo == null) return;

        BaseDatos bd = new BaseDatos(archivo);

        Lector lector1 = new Lector(bd, "Italia");
        lector1.setName("Lector 1");
        Lector lector2 = new Lector(bd, "Francia");
        lector2.setName("Lector 2");
        Lector lector3 = new Lector(bd, "Portugal");
        lector3.setName("Lector 3");
        Lector lector4 = new Lector(bd, "Inglaterra");
        lector4.setName("Lector 4");
        Escritor escritor1 = new Escritor(bd, "Noruega", "Oslo");
        escritor1.setName("Escritor 1");
        Escritor escritor2 = new Escritor(bd, "Alemania", "Berlin");
        escritor2.setName("Escritor 2");
        Escritor escritor3 = new Escritor(bd, "Inglaterra", "Londres");
        escritor3.setName("Escritor 3");

        lector1.start();
        lector2.start();
        lector3.start();
        lector4.start();
        escritor1.start();
        escritor2.start();
        escritor3.start();
    }

    private static String cargarArchivo() {
        String archivo = "prog-servicios-procs/ut02/src/main/resources/paises.txt";
        File fichero = new File(archivo);
        if (!fichero.isFile()) {
            System.err.println("No se encuentra el fichero.");
            return null;
        }
        return archivo;
    }
}
