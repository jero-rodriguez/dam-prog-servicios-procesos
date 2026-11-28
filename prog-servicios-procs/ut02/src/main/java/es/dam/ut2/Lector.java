package es.dam.ut2;

import java.io.IOException;

public class Lector extends Thread {

    private final BaseDatos bd;
    private final String pais;

    public Lector(BaseDatos bd, String pais) {
        this.bd = bd;
        this.pais = pais;
    }

    @Override
    public void run() {
        try {
            String capital = bd.buscarCapital(pais);
            System.out.println(getName() + ": La capital de " + pais + " es " + capital);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
