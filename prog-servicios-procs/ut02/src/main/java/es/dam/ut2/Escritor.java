package es.dam.ut2;

import java.io.IOException;

public class Escritor extends Thread {
    private final BaseDatos bd;
    private final String pais;
    private final String capital;

    public Escritor(BaseDatos baseDatos, String pais, String capital) {
        this.bd = baseDatos;
        this.pais = pais;
        this.capital = capital;
    }

    @Override
    public void run() {
        try {
            System.out.println(getName() + " comienza a escribir.");
            bd.agregarPais(pais, capital);
            System.out.println(getName() + " termina de escribir.");
        } catch (IOException e) {
            System.err.println(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
