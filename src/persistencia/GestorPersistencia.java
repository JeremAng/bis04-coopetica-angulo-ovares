/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;


import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import modelo.Asociado;
import modelo.Sucursal;
/**
 *
 * @author jerea
 */


/**
 * Administra la lectura y escritura de sucursales y asociados en archivos de texto plano.
 * Implementa el patrón Singleton para centralizar el acceso a los archivos en datos/.
 */
public class GestorPersistencia {
    
    
    private static GestorPersistencia instancia;

    private static final String CARPETA_DATOS = "datos";
    private static final String ARCHIVO_SUCURSALES = CARPETA_DATOS + File.separator + "sucursales.txt";
    private static final String ARCHIVO_ASOCIADOS = CARPETA_DATOS + File.separator + "asociados.txt";
    private static final String SEPARADOR = "|";

    private GestorPersistencia() {
        File carpeta = new File(CARPETA_DATOS);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }
    
    /**
     * Devuelve la única instancia activa de GestorPersistencia.
     *
     * @return Instancia única del gestor.
     */
    
    public static synchronized GestorPersistencia getInstancia() {
        if (instancia == null) {
            instancia = new GestorPersistencia();
        }
        return instancia;
    }
    
    /**
     * Guarda la lista completa de sucursales en datos/sucursales.txt.
     *
     * @param sucursales Lista de sucursales a persistir.
     * @throws IOException si ocurre un error de escritura en disco.
     */
    
    public void guardarSucursales(List<Sucursal> sucursales) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_SUCURSALES))) {
            for (Sucursal s : sucursales) {
                writer.write(s.getCodigo() + SEPARADOR + s.getNombre());
                writer.newLine();
            }
        }
    }

    /**
     * Carga las sucursales almacenadas en datos/sucursales.txt.
     *
     * @return Lista de sucursales cargadas (vacía si el archivo aún no existe).
     * @throws IOException si ocurre un error de lectura.
     */
    public List<Sucursal> cargarSucursales() throws IOException {
        List<Sucursal> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_SUCURSALES);
        if (!archivo.exists()) {
            return lista;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split("\\|");
                if (partes.length == 2) {
                    lista.add(new Sucursal(partes[0], partes[1]));
                }
            }
        }
        return lista;
    }

    /**
     * Guarda la lista completa de asociados en datos/asociados.txt.
     *
     * @param asociados Lista de asociados a persistir.
     * @throws IOException si ocurre un error de escritura en disco.
     */
    public void guardarAsociados(List<Asociado> asociados) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_ASOCIADOS))) {
            for (Asociado a : asociados) {
                writer.write(
                        a.getCedula() + SEPARADOR
                        + a.getNombre() + SEPARADOR
                        + a.getNumeroAsociado() + SEPARADOR
                        + a.getSucursal().getCodigo() + SEPARADOR
                        + a.getSaldoAportes()
                );
                writer.newLine();
            }
        }
    }

    /**
     * Carga los asociados desde datos/asociados.txt enlazándolos con su sucursal correspondiente.
     *
     * @param sucursalesDisponibles Lista de sucursales previamente cargadas.
     * @return Lista de asociados reconstruidos.
     * @throws IOException si ocurre un error de lectura.
     */
    public List<Asociado> cargarAsociados(List<Sucursal> sucursalesDisponibles) throws IOException {
        List<Asociado> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_ASOCIADOS);
        if (!archivo.exists()) {
            return lista;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split("\\|");
                if (partes.length == 5) {
                    String cedula = partes[0];
                    String nombre = partes[1];
                    String numeroAsociado = partes[2];
                    String codigoSucursal = partes[3];
                    double saldo = Double.parseDouble(partes[4]);

                    Sucursal sucursal = buscarSucursalPorCodigo(sucursalesDisponibles, codigoSucursal);
                    if (sucursal != null) {
                        lista.add(new Asociado(cedula, nombre, numeroAsociado, sucursal, saldo));
                    }
                }
            }
        }
        return lista;
    }

    private Sucursal buscarSucursalPorCodigo(List<Sucursal> sucursales, String codigo) {
        for (Sucursal s : sucursales) {
            if (s.getCodigo().equalsIgnoreCase(codigo)) {
                return s;
            }
        }
        return null;
    }
}
