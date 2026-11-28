package es.dam.ut2;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class BaseDatos {

    private final String archivo;
    // Control de acceso al fichero.
    private final Semaphore semaforo = new Semaphore(4, true);
    // Control de acceso a la lista de espera.
    private final Semaphore mutexEspera = new Semaphore(1);
    // Lista de lectores pendientes de una actualización.
    private final List<Semaphore> lectoresEsperando = new ArrayList<>();

    public BaseDatos(String archivo) {
        this.archivo = archivo;
    }


    public String buscarCapital(String pais)
            throws IOException, InterruptedException {

        while (true) {
            Semaphore aviso = new Semaphore(0);
            semaforo.acquire();
            try {
                System.out.println(Thread.currentThread().getName() + " comienza a buscar " + pais);
                String capital = leerFichero(pais);
                if (capital != null) {
                    return capital;
                }

                mutexEspera.acquire();
                try {
                    lectoresEsperando.add(aviso);
                } finally {
                    mutexEspera.release();
                }
                System.out.println(Thread.currentThread().getName() + " no encuentra " + pais);
            } finally {
                semaforo.release();
            }
            System.out.println(Thread.currentThread().getName() + " esperando una actualización...");

            try {
                aviso.acquire();

            } catch (InterruptedException e) {
                mutexEspera.acquireUninterruptibly();
                try {
                    lectoresEsperando.remove(aviso);
                } finally {
                    mutexEspera.release();
                }
                throw e;
            }
            System.out.println(Thread.currentThread().getName() + " vuelve a realizar la búsqueda.");
        }
    }


    public void agregarPais(String pais, String capital) throws IOException, InterruptedException {
        semaforo.acquire(4);

        try {
            System.out.println(Thread.currentThread().getName() + " accede al fichero para escribir.");

            if (leerFichero(pais) != null) {
                System.out.println("El país " + pais + " ya existe.");
                return;
            }

            boolean necesitaSalto = chequearSaltoLinea();
            try (BufferedWriter bw =
                         new BufferedWriter(new FileWriter(archivo, true))) {
                if (necesitaSalto) {
                    bw.newLine();
                }
                bw.write(pais + ":" + capital);
                bw.newLine();
            }
            System.out.println("País añadido: " + pais);
            notificarLectores();
        } finally {
            semaforo.release(4);
        }
    }

    private boolean chequearSaltoLinea() throws IOException {
        boolean necesitaSalto = false;
        try (RandomAccessFile raf =
                     new RandomAccessFile(archivo, "r")) {
            if (raf.length() > 0) {
                raf.seek(raf.length() - 1);
                necesitaSalto = raf.read() != '\n';
            }
        }
        return necesitaSalto;
    }

    private String leerFichero(String pais) throws IOException {
        try (BufferedReader br =
                     new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split(":", 2);
                if (datos.length == 2
                        && datos[0].equalsIgnoreCase(pais)) {
                    return datos[1];
                }
            }
        }

        return null;
    }


    private void notificarLectores() {
        mutexEspera.acquireUninterruptibly();
        try {
            lectoresEsperando.forEach(Semaphore::release);
            lectoresEsperando.clear();
        } finally {
            mutexEspera.release();
        }
    }

}
