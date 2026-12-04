/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modelo.Asociado;
import modelo.Sucursal;
import persistencia.GestorPersistencia;
import java.util.Iterator;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
/**
 *
 * Controlador principal de negocio para CoopeTica R.L.
 * Coordina las reglas de validacion en memoria y la sincronizacion con archivos
 * 
 * @author jerea
 */
public class CoopeticaControlador {
    
    private final List<Sucursal> sucursales;
    private final List<Asociado> asociados;
    private final GestorPersistencia persistencia;
    
    /**
     * Inicializa el controlador y carga los datos previamente almacenados en disco.
     *
     * @throws IOException si ocurre un error al leer los archivos iniciales.
     */
    
    public CoopeticaControlador() throws IOException {
        this.persistencia = GestorPersistencia.getInstancia();
        this.sucursales = new ArrayList<>(persistencia.cargarSucursales());
        this.asociados = new ArrayList<>(persistencia.cargarAsociados(this.sucursales));
    }
    
    public void registrarSucursal(String codigo, String nombre) throws IOException {
        Sucursal nueva = new Sucursal(codigo, nombre);
        if (sucursales.contains(nueva)) {
            throw new IllegalArgumentException("Ya existe una sucursal registrada con el código: " + nueva.getCodigo());
        }
        sucursales.add(nueva);
        persistencia.guardarSucursales(sucursales);
    }
    
    
    public void actualizarSucursal(String codigo, String nuevoNombre) throws IOException {
        Sucursal sucursal = buscarSucursal(codigo);
        if (sucursal == null) {
            throw new IllegalArgumentException("No se encontró ninguna sucursal con el código: " + codigo);
        }
        sucursal.setNombre(nuevoNombre);
        persistencia.guardarSucursales(sucursales);
    }
    
    public void eliminarSucursal(String codigo) throws IOException {
        Sucursal sucursal = buscarSucursal(codigo);
        if (sucursal == null) {
            throw new IllegalArgumentException("No se encontró ninguna sucursal con el código: " + codigo);
        }
        for (Asociado a : asociados) {
            if (a.getSucursal().equals(sucursal)) {
                throw new IllegalArgumentException("No se puede eliminar la sucursal porque tiene asociados asignados.");
            }
        }
        sucursales.remove(sucursal);
        persistencia.guardarSucursales(sucursales);
    }
    
    public Sucursal buscarSucursal(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        for (Sucursal s : sucursales) {
            if (s.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return s;
            }
        }
        return null;
    }
    
    public List<Sucursal> listarSucursales() {
        return Collections.unmodifiableList(sucursales);
    }
    
    
    // GESTION DE ASOCIADOS
    
    public void registrarAsociado(String cedula, String nombre, String numeroAsociado, String codigoSucursal) throws IOException {
        Sucursal sucursal = buscarSucursal(codigoSucursal);
        if (sucursal == null) {
            throw new IllegalArgumentException("Debe seleccionar una sucursal válida.");
        }

        Asociado nuevo = new Asociado(cedula, nombre, numeroAsociado, sucursal);
        if (asociados.contains(nuevo)) {
            throw new IllegalArgumentException("Ya existe un asociado con la cédula: " + nuevo.getCedula());
        }
        if (existeNumeroAsociado(nuevo.getNumeroAsociado())) {
            throw new IllegalArgumentException("Ya existe un asociado con el número: " + nuevo.getNumeroAsociado());
        }

        asociados.add(nuevo);
        persistencia.guardarAsociados(asociados);
    }
    
    public void actualizarAsociado(String cedula, String nuevoNombre, String nuevoCodigoSucursal) throws IOException {
        Asociado asociado = buscarAsociadoPorCedula(cedula);
        if (asociado == null) {
            throw new IllegalArgumentException("No se encontró ningún asociado con la cédula: " + cedula);
        }
        Sucursal nuevaSucursal = buscarSucursal(nuevoCodigoSucursal);
        if (nuevaSucursal == null) {
            throw new IllegalArgumentException("La sucursal seleccionada no existe.");
        }

        asociado.setNombre(nuevoNombre);
        asociado.setSucursal(nuevaSucursal);
        persistencia.guardarAsociados(asociados);
    }
    
    public Asociado buscarAsociadoPorCedula(String cedula) {
        if (cedula == null || cedula.isBlank()) {
            return null;
        }
        for (Asociado a : asociados) {
            if (a.getCedula().equalsIgnoreCase(cedula.trim())) {
                return a;
            }
        }
        return null;
    }
    
    public List<Asociado> listarAsociados() {
        return Collections.unmodifiableList(asociados);
    }

    private boolean existeNumeroAsociado(String numeroAsociado) {
        for (Asociado a : asociados) {
            if (a.getNumeroAsociado().equalsIgnoreCase(numeroAsociado)) {
                return true;
            }
        }
        return false;
    }
    
    // GESTION DE APORTES  
    
    public void depositarAporte(String cedula, double monto) throws IOException {
        Asociado asociado = buscarAsociadoPorCedula(cedula);
        if (asociado == null) {
            throw new IllegalArgumentException("No se encontró ningún asociado con la cédula: " + cedula);
        }
        asociado.depositarAporte(monto);
        persistencia.guardarAsociados(asociados);
    }

    public void retirarAporte(String cedula, double monto) throws IOException {
        Asociado asociado = buscarAsociadoPorCedula(cedula);
        if (asociado == null) {
            throw new IllegalArgumentException("No se encontró ningún asociado con la cédula: " + cedula);
        }
        asociado.retirarAporte(monto);
        persistencia.guardarAsociados(asociados);
    }
    
    /**
     * Obtiene la lista de asociados que pertenecen a una sucursal específica,
     * recorriendo la colección de asociados mediante un Iterator.
     *
     * @param codigoSucursal código identificador de la sucursal
     * @return lista de asociados pertenecientes a la sucursal indicada
     * @throws IllegalArgumentException si el código está vacío o la sucursal no existe
     */
    public List<Asociado> obtenerAsociadosPorSucursal(String codigoSucursal) {
        if (codigoSucursal == null || codigoSucursal.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar o indicar una sucursal.");
        }

        String codigoLimpio = codigoSucursal.trim();
        Sucursal sucursalBuscada = null;
        for (Sucursal s : sucursales) {
            if (s.getCodigo().equalsIgnoreCase(codigoLimpio)) {
                sucursalBuscada = s;
                break;
            }
        }

        if (sucursalBuscada == null) {
            throw new IllegalArgumentException("No existe una sucursal con el código: " + codigoLimpio);
        }

        List<Asociado> filtrados = new ArrayList<>();
        Iterator<Asociado> iterador = asociados.iterator();
        while (iterador.hasNext()) {
            Asociado actual = iterador.next();
            if (actual.getSucursal() != null && actual.getSucursal().equals(sucursalBuscada)) {
                filtrados.add(actual);
            }
        }
        return filtrados;
    }
    
    /**
     * Carga sucursales y/o asociados desde un archivo de texto seleccionado por el usuario.
     * Soporta líneas con formato de sucursal (codigo|nombre) o de asociado
     * (cedula|nombre|numeroAsociado|codigoSucursal|saldoAportes), evitando duplicados.
     *
     * @param archivo archivo seleccionado mediante JFileChooser
     * @return cantidad de registros nuevos importados exitosamente
     * @throws IllegalArgumentException si el archivo es nulo o no existe
     * @throws IOException si ocurre un error de lectura o guardado
     */
    public int cargarDatosDesdeArchivo(File archivo) throws IOException {
        if (archivo == null || !archivo.exists() || !archivo.isFile()) {
            throw new IllegalArgumentException("Debe seleccionar un archivo de texto válido.");
        }

        int importados = 0;
        boolean huboSucursalesNuevas = false;
        boolean huboAsociadosNuevos = false;

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }

                String[] partes = linea.split("\\|");
                if (partes.length == 2) {
                    String codigo = partes[0].trim();
                    String nombre = partes[1].trim();
                    Sucursal candidata = new Sucursal(codigo, nombre);
                    if (!codigo.isEmpty() && !nombre.isEmpty() && !sucursales.contains(candidata)) {
                        sucursales.add(candidata);
                        importados++;
                        huboSucursalesNuevas = true;
                    }
                } else if (partes.length == 5) {
                    String cedula = partes[0].trim();
                    String nombre = partes[1].trim();
                    String numAsociado = partes[2].trim();
                    String codSucursal = partes[3].trim();
                    double saldo = Double.parseDouble(partes[4].trim());

                    Sucursal sucursalEncontrada = buscarSucursal(codSucursal);
                    Asociado candidato = new Asociado(cedula, nombre, numAsociado, sucursalEncontrada, saldo);

                    if (sucursalEncontrada != null
                            && !cedula.isEmpty()
                            && !nombre.isEmpty()
                            && !numAsociado.isEmpty()
                            && saldo >= 0
                            && !asociados.contains(candidato)
                            && !existeNumeroAsociado(numAsociado)) {
                        asociados.add(candidato);
                        importados++;
                        huboAsociadosNuevos = true;
                    }
                }
            }
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El archivo contiene un saldo numérico inválido.");
        }

        if (huboSucursalesNuevas) {
           persistencia.guardarSucursales(sucursales);
        }
        if (huboAsociadosNuevos) {
            persistencia.guardarAsociados(asociados);
        }

        return importados;
    }
}
