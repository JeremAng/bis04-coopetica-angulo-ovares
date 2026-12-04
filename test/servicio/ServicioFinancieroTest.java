package servicio;

import estrategia.InteresEstandar;
import estrategia.InteresPreferencial;
import excepciones.NegocioException;
import modelo.Cuenta;
import modelo.Cuota;
import modelo.Prestamo;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias para validar las reglas de negocio del Módulo B en ServicioFinanciero.
 *
 * @author abbyd
 */
public class ServicioFinancieroTest {

    private ServicioFinanciero servicio;

    @Before
    public void setUp() {
        servicio = new ServicioFinanciero();
    }

    @Test
    public void testPolimorfismoRetiroCuentas() throws NegocioException {
        servicio.abrirCuentaAhorro("AH-001", 50000.0, "101110111", 0.03);
        servicio.abrirCuentaCorriente("CC-001", 50000.0, "101110111", 1500.0);

        servicio.retirar("AH-001", 10000.0);
        servicio.retirar("CC-001", 10000.0);

        Cuenta ahorro = servicio.buscarCuenta("AH-001");
        Cuenta corriente = servicio.buscarCuenta("CC-001");

        assertEquals("La cuenta de ahorro no debe cobrar comisión", 40000.0, ahorro.getSaldo(), 0.01);
        assertEquals("La cuenta corriente debe descontar la comisión de ₡1500", 38500.0, corriente.getSaldo(), 0.01);
    }

    @Test
    public void testReglaUnSoloPrestamoActivoPorAsociado() throws NegocioException {
        servicio.solicitarPrestamo("PR-001", "202220222", 100000.0, 6, new InteresEstandar());

        try {
            servicio.solicitarPrestamo("PR-002", "202220222", 50000.0, 3, new InteresPreferencial());
            fail("Debió lanzar NegocioException porque el asociado ya tiene un préstamo activo");
        } catch (NegocioException ex) {
            assertTrue(ex.getMessage().contains("ya posee un préstamo activo"));
        }
    }

    @Test
    public void testPagoCuotaYAnulacionEnCascada() throws NegocioException {
        Prestamo prestamo = servicio.solicitarPrestamo("PR-003", "303330333", 120000.0, 4, new InteresPreferencial());
        assertEquals(4, prestamo.getCuotas().size());

        servicio.pagarCuotaPrestamo("PR-003", 1);
        assertEquals("PAGADA", prestamo.getCuotas().get(0).getEstado());

        servicio.anularPrestamo("PR-003");
        assertFalse(prestamo.isActivo());
        assertEquals("PAGADA", prestamo.getCuotas().get(0).getEstado());

        for (int i = 1; i < prestamo.getCuotas().size(); i++) {
            Cuota c = prestamo.getCuotas().get(i);
            assertEquals("Las cuotas pendientes deben anularse en cascada", "ANULADA", c.getEstado());
        }
    }
}