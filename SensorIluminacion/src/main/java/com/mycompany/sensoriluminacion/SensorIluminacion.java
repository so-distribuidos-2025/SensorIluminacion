/*
 * Clase SensorIluminacion
 * -----------------------
 * Punto de entrada para simular un sensor de iluminación.
 *
 * El programa establece una conexión con un servidor (por defecto en localhost, puerto 20000)
 * y envía periódicamente valores de iluminación generados por un hilo {@link HiloSensor}.
 */
package com.mycompany.sensoriluminacion;

import com.mycompany.sensoriluminacion.interfaces.ISensorRMI;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;


/**
 * Clase principal que inicia el cliente sensor de iluminación.
 * <p>
 * Funciona de la siguiente manera:
 * <ul>
 *   <li>Se conecta a un servidor en {@code localhost}, puerto {@code 20000}.</li>
 *   <li>Envía un mensaje inicial identificándose como {@code "iluminacion"}.</li>
 *   <li>Crea un hilo {@link HiloSensor} que genera lecturas de iluminación.</li>
 *   <li>El hilo envía periódicamente (cada 1 segundo) las lecturas al servidor.</li>
 * </ul>
 * 
 * <b>Uso:</b><br>
 * Ejecutar la clase y asegurarse de que el servidor esté en escucha en el puerto 20000.
 * 
 * @author Anita
 */
public class SensorIluminacion {

    /**
     * Método principal del programa.
     * 
     * @param args no se utilizan argumentos en esta implementación
     */
    public static void main(String[] args) throws IOException, RemoteException, MalformedURLException {
        InetAddress ipServidor;
        PrintWriter pw;

        try {
            ipServidor = InetAddress.getByName("localhost");
            Socket cliente = new Socket(ipServidor, 20000);
            System.out.println("Conectado al servidor: " + cliente);

            pw = new PrintWriter(cliente.getOutputStream(), true);
            pw.println("iluminacion");

            HiloSensor sensor = new HiloSensor(cliente, pw);
            sensor.start();

            // --- Lógica RMI ---
            int port = 22000;
            String name = "SensorRadiacionRMI"; // La consola busca "radiacion"
            HiloServerRMI hiloServerRMI = new HiloServerRMI(sensor);

            try {
                LocateRegistry.createRegistry(port);
                System.out.println("RMI registry created on port " + port);
            } catch (RemoteException e) {
                System.out.println("RMI registry already running on port " + port);
            }

            Naming.rebind("rmi://localhost:" + port + "/" + name, hiloServerRMI);
            System.out.println(name + " bound in registry");

        } catch (UnknownHostException e) {
            throw new RuntimeException("No se pudo resolver la dirección del servidor.", e);
        }
    }
}
