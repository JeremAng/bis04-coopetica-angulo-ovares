package servicio;

import estrategia.PoliticaInteres;
import excepciones.NegocioException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.Cuenta;
import modelo.CuentaAhorro;
import modelo.CuentaCorriente;
import modelo.Prestamo;
import java.io.IOException;
import persistencia.PersistenciaFinanciera;

/**
 * Servicio que gestiona las operaciones financieras de CoopeTica R.L.:
 * apertura y movimientos de cuentas, otorgamiento y control de préstamos,
 * y generación de reportes financieros.
 *
 * @author abbyd
 */
public class ServicioFinanciero {

    private final Map<String, Cuenta> cuentas;
    private final List<Prestamo> prestamos;
    private final PersistenciaFinanciera persistencia;

    /**
     * Inicializa las estructuras en memoria para cuentas y préstamos.
     */
    public ServicioFinanciero() {
        this.cuentas = new HashMap<>();
        this.prestamos = new ArrayList<>();
        this.persistencia = new PersistenciaFinanciera();
    }

    /**
     * Abre una cuenta de ahorros verificando que el número de cuenta no esté duplicado.
     *
     * @param numeroCuenta Identificador único de la cuenta.
     * @param saldoInicial Monto de apertura.
     * @param cedulaAsociado Cédula del asociado titular.
     * @param tasaInteresAnual Tasa de interés anual (ej. 0.03).
     * @return La cuenta de ahorro creada.
     * @throws NegocioException Si el número de cuenta ya existe o el saldo es inválido.
     */
    public CuentaAhorro abrirCuentaAhorro(String numeroCuenta, double saldoInicial, String cedulaAsociado, double tasaInteresAnual) throws NegocioException {
        validarNumeroCuentaDisponible(numeroCuenta);
        CuentaAhorro nueva = new CuentaAhorro(numeroCuenta, saldoInicial, cedulaAsociado, tasaInteresAnual);
        cuentas.put(numeroCuenta, nueva);
        return nueva;
    }

    /**
     * Abre una cuenta corriente verificando que el número de cuenta no esté duplicado.
     *
     * @param numeroCuenta Identificador único de la cuenta.
     * @param saldoInicial Monto de apertura.
     * @param cedulaAsociado Cédula del asociado titular.
     * @param comisionRetiro Comisión fija por retiro.
     * @return La cuenta corriente creada.
     * @throws NegocioException Si el número de cuenta ya existe o el saldo es inválido.
     */
    public CuentaCorriente abrirCuentaCorriente(String numeroCuenta, double saldoInicial, String cedulaAsociado, double comisionRetiro) throws NegocioException {
        validarNumeroCuentaDisponible(numeroCuenta);
        CuentaCorriente nueva = new CuentaCorriente(numeroCuenta, saldoInicial, cedulaAsociado, comisionRetiro);
        cuentas.put(numeroCuenta, nueva);
        return nueva;
    }

    private void validarNumeroCuentaDisponible(String numeroCuenta) throws NegocioException {
        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            throw new NegocioException("El número de cuenta no puede estar vacío.");
        }
        if (cuentas.containsKey(numeroCuenta)) {
            throw new NegocioException("Ya existe una cuenta registrada con el número: " + numeroCuenta);
        }
    }

    /**
     * Busca una cuenta por su número.
     *
     * @param numeroCuenta Número de cuenta a consultar.
     * @return La instancia de Cuenta encontrada.
     * @throws NegocioException Si la cuenta no existe.
     */
    public Cuenta buscarCuenta(String numeroCuenta) throws NegocioException {
        Cuenta cuenta = cuentas.get(numeroCuenta);
        if (cuenta == null) {
            throw new NegocioException("No se encontró ninguna cuenta con el número: " + numeroCuenta);
        }
        return cuenta;
    }

    /**
     * Realiza un depósito en una cuenta existente.
     *
     * @param numeroCuenta Número de cuenta destino.
     * @param monto Monto a depositar.
     * @throws NegocioException Si la cuenta no existe o el monto es inválido.
     */
    public void depositar(String numeroCuenta, double monto) throws NegocioException {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        cuenta.depositar(monto);
    }

    /**
     * Realiza un retiro de una cuenta existente aplicando polimorfismo según su tipo.
     *
     * @param numeroCuenta Número de cuenta origen.
     * @param monto Monto a retirar.
     * @throws NegocioException Si la cuenta no existe, el monto es inválido o no hay fondos suficientes.
     */
    public void retirar(String numeroCuenta, double monto) throws NegocioException {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        cuenta.retirar(monto);
    }

    /**
     * Otorga un nuevo préstamo a un asociado, validando que no tenga otro préstamo activo
     * ni un ID duplicado.
     *
     * @param idPrestamo Identificador único del préstamo.
     * @param cedulaAsociado Cédula del asociado solicitante.
     * @param montoPrincipal Monto solicitado.
     * @param plazoMeses Plazo en meses.
     * @param politica Estrategia de interés seleccionada.
     * @return El préstamo creado con sus cuotas generadas.
     * @throws NegocioException Si el asociado ya tiene un préstamo activo o los datos son inválidos.
     */
    public Prestamo solicitarPrestamo(String idPrestamo, String cedulaAsociado, double montoPrincipal, int plazoMeses, PoliticaInteres politica) throws NegocioException {
        if (idPrestamo == null || idPrestamo.trim().isEmpty()) {
            throw new NegocioException("El identificador del préstamo no puede estar vacío.");
        }
        for (Prestamo p : prestamos) {
            if (p.getIdPrestamo().equalsIgnoreCase(idPrestamo)) {
                throw new NegocioException("Ya existe un préstamo con el ID: " + idPrestamo);
            }
            if (p.getCedulaAsociado().equalsIgnoreCase(cedulaAsociado) && p.isActivo()) {
                throw new NegocioException("El asociado con cédula " + cedulaAsociado + " ya posee un préstamo activo.");
            }
        }
        Prestamo nuevo = new Prestamo(idPrestamo, cedulaAsociado, montoPrincipal, plazoMeses, politica);
        prestamos.add(nuevo);
        return nuevo;
    }

    /**
     * Busca un préstamo por su identificador.
     *
     * @param idPrestamo ID del préstamo.
     * @return El préstamo encontrado.
     * @throws NegocioException Si el préstamo no existe.
     */
    public Prestamo buscarPrestamo(String idPrestamo) throws NegocioException {
        for (Prestamo p : prestamos) {
            if (p.getIdPrestamo().equalsIgnoreCase(idPrestamo)) {
                return p;
            }
        }
        throw new NegocioException("No se encontró el préstamo con ID: " + idPrestamo);
    }

    /**
     * Registra el pago de una cuota específica de un préstamo.
     *
     * @param idPrestamo ID del préstamo.
     * @param numeroCuota Número de cuota a pagar.
     * @throws NegocioException Si el préstamo no existe, está anulado o la cuota no es pagable.
     */
    public void pagarCuotaPrestamo(String idPrestamo, int numeroCuota) throws NegocioException {
        Prestamo prestamo = buscarPrestamo(idPrestamo);
        prestamo.pagarCuota(numeroCuota);
    }

    /**
     * Anula un préstamo activo y todas sus cuotas pendientes en cascada.
     *
     * @param idPrestamo ID del préstamo a anular.
     * @throws NegocioException Si el préstamo no existe o ya estaba inactivo.
     */
    public void anularPrestamo(String idPrestamo) throws NegocioException {
        Prestamo prestamo = buscarPrestamo(idPrestamo);
        prestamo.anular();
    }

    /**
     * Genera el Reporte 2: listado formateado de todos los préstamos activos en el sistema.
     *
     * @return Cadena con el detalle de los préstamos activos y el total colocado.
     */
    public String generarReportePrestamosActivos() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE PRÉSTAMOS ACTIVOS - COOPETICA R.L. ===\n\n");
        int contador = 0;
        double totalMontoPrincipal = 0.0;

        for (Prestamo p : prestamos) {
            if (p.isActivo()) {
                contador++;
                totalMontoPrincipal += p.getMontoPrincipal();
                sb.append(String.format("%d. %s\n", contador, p.toString()));
            }
        }

        if (contador == 0) {
            sb.append("No hay préstamos activos registrados actualmente.\n");
        } else {
            sb.append(String.format("\nTotal de préstamos activos: %d\n", contador));
            sb.append(String.format("Monto principal total colocado: ₡%.2f\n", totalMontoPrincipal));
        }
        return sb.toString();
    }
    /**
     * Guarda el estado actual de cuentas, préstamos y cuotas en los archivos de texto.
     *
     * @throws IOException si ocurre un error al escribir los archivos en disco.
     */
    public void guardarEnArchivos() throws IOException {
        persistencia.guardarCuentas(getListaCuentas());
        persistencia.guardarPrestamos(prestamos);
    }
    
    /**
     * Carga las cuentas, préstamos y cuotas almacenados en disco mediante PersistenciaFinanciera.
     *
     * @throws IOException si ocurre un error al leer los archivos de datos.
     */
    public void cargarDesdeArchivos() throws IOException {
        cuentas.clear();
        prestamos.clear();

        for (Cuenta c : persistencia.cargarCuentas()) {
            cuentas.put(c.getNumeroCuenta(), c);
        }

        prestamos.addAll(persistencia.cargarPrestamos());
    }

    public void guardarCambiosCuentas() throws IOException {
        persistencia.guardarCuentas(getListaCuentas());
    }

    public void guardarCambiosPrestamos() throws IOException {
        persistencia.guardarPrestamos(prestamos);
    }

    public List<Cuenta> getListaCuentas() {
        return new ArrayList<>(cuentas.values());
    }

    public List<Prestamo> getListaPrestamos() {
        return prestamos;
    }

    public void registrarCuentaExistente(Cuenta cuenta) {
        cuentas.put(cuenta.getNumeroCuenta(), cuenta);
    }

    public void registrarPrestamoExistente(Prestamo prestamo) {
        prestamos.add(prestamo);
    }
}