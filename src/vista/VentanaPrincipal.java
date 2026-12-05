/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import controlador.CoopeticaControlador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import modelo.Asociado;
import modelo.Sucursal;
import javax.swing.JFileChooser;
import java.io.File;

/**
 * Ventana principal de escritorio para el sistema CoopeTica R.L.
 *
 * @author jerea
 */
public class VentanaPrincipal extends JFrame {

    private final CoopeticaControlador controlador;
    private final JTabbedPane pestanas;

    // Componentes de la pestaña Sucursales
    private JTextField txtCodigoSucursal;
    private JTextField txtNombreSucursal;
    private JTable tablaSucursales;
    private DefaultTableModel modeloTablaSucursales;

    // Componentes de la pestaña Asociados
    private JTextField txtCedulaAsociado;
    private JTextField txtNombreAsociado;
    private JTextField txtNumeroAsociado;
    private JComboBox<Sucursal> cmbSucursalAsociado;
    private JTextField txtBuscarCedula;
    private JTable tablaAsociados;
    private DefaultTableModel modeloTablaAsociados;

    // Componentes de la pestaña Aportes
    private JTextField txtCedulaAporte;
    private JLabel lblNombreAsociadoAporte;
    private JLabel lblSaldoActualAporte;
    private JTextField txtMontoAporte;

    public VentanaPrincipal() {
        try {
            this.controlador = new CoopeticaControlador();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Error crítico al cargar los archivos de datos:\n" + ex.getMessage(),
                    "Error de Persistencia",
                    JOptionPane.ERROR_MESSAGE);
            throw new RuntimeException(ex);
        }

        setTitle("CoopeTica R.L. - Sistema de Gestión");
        setSize(920, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnModuloFinanciero = new JButton("Módulo Cuentas y Préstamos");
        btnModuloFinanciero.addActionListener(e -> abrirVentanaModuloB());
        panelSuperior.add(btnModuloFinanciero);

        JButton btnCargarArchivo = new JButton("Cargar Datos desde Archivo...");
        btnCargarArchivo.addActionListener(e -> accionCargarDatosConFileChooser());
        panelSuperior.add(btnCargarArchivo);

        add(panelSuperior, BorderLayout.NORTH);
        
        

        pestanas = new JTabbedPane();
        pestanas.addTab("Sucursales", crearPanelSucursales());
        pestanas.addTab("Asociados", crearPanelAsociados());
        pestanas.addTab("Aportes", crearPanelAportes());
        pestanas.addTab("Reportes", crearPanelReportes());

        add(pestanas, BorderLayout.CENTER);

        refrescarTodo();
    }

    private void refrescarTodo() {
        cargarTablaSucursales();
        cargarComboSucursales();
        cargarTablaAsociados();
        cargarComboSucursalesReporte();
    }

    // ==================== PANEL DE SUCURSALES ====================

    private JPanel crearPanelSucursales() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos de la Sucursal"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulario.add(new JLabel("Código:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtCodigoSucursal = new JTextField(15);
        panelFormulario.add(txtCodigoSucursal, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panelFormulario.add(new JLabel("Nombre:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1.0;
        txtNombreSucursal = new JTextField(20);
        panelFormulario.add(txtNombreSucursal, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnActualizar = new JButton("Actualizar Nombre");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4;
        panelFormulario.add(panelBotones, gbc);

        panelPrincipal.add(panelFormulario, BorderLayout.NORTH);

        modeloTablaSucursales = new DefaultTableModel(new Object[]{"Código", "Nombre de Sucursal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaSucursales = new JTable(modeloTablaSucursales);
        tablaSucursales.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabla = new JScrollPane(tablaSucursales);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Sucursales Registradas"));

        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);

        btnRegistrar.addActionListener(e -> accionRegistrarSucursal());
        btnActualizar.addActionListener(e -> accionActualizarSucursal());
        btnEliminar.addActionListener(e -> accionEliminarSucursal());
        btnLimpiar.addActionListener(e -> limpiarFormularioSucursal());

        tablaSucursales.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaSucursales.getSelectedRow() != -1) {
                int fila = tablaSucursales.getSelectedRow();
                txtCodigoSucursal.setText(modeloTablaSucursales.getValueAt(fila, 0).toString());
                txtNombreSucursal.setText(modeloTablaSucursales.getValueAt(fila, 1).toString());
                txtCodigoSucursal.setEditable(false);
            }
        });

        return panelPrincipal;
    }

    private void accionRegistrarSucursal() {
        try {
            controlador.registrarSucursal(txtCodigoSucursal.getText(), txtNombreSucursal.getText());
            refrescarTodo();
            limpiarFormularioSucursal();
            JOptionPane.showMessageDialog(this, "Sucursal registrada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar en archivo:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionActualizarSucursal() {
        try {
            controlador.actualizarSucursal(txtCodigoSucursal.getText(), txtNombreSucursal.getText());
            refrescarTodo();
            limpiarFormularioSucursal();
            JOptionPane.showMessageDialog(this, "Sucursal actualizada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar archivo:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionEliminarSucursal() {
        String codigo = txtCodigoSucursal.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione una sucursal de la tabla o ingrese su código.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar la sucursal " + codigo + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                controlador.eliminarSucursal(codigo);
                refrescarTodo();
                limpiarFormularioSucursal();
                JOptionPane.showMessageDialog(this, "Sucursal eliminada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "No se puede eliminar", JOptionPane.WARNING_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar en archivo:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormularioSucursal() {
        txtCodigoSucursal.setText("");
        txtNombreSucursal.setText("");
        txtCodigoSucursal.setEditable(true);
        tablaSucursales.clearSelection();
        txtCodigoSucursal.requestFocus();
    }

    private void cargarTablaSucursales() {
        modeloTablaSucursales.setRowCount(0);
        for (Sucursal s : controlador.listarSucursales()) {
            modeloTablaSucursales.addRow(new Object[]{s.getCodigo(), s.getNombre()});
        }
    }

    //  PANEL DE ASOCIADOS 

    private JPanel crearPanelAsociados() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Asociado"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 0: Cédula y Nombre
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulario.add(new JLabel("Cédula:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtCedulaAsociado = new JTextField(15);
        panelFormulario.add(txtCedulaAsociado, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panelFormulario.add(new JLabel("Nombre Completo:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1.0;
        txtNombreAsociado = new JTextField(20);
        panelFormulario.add(txtNombreAsociado, gbc);

        // Fila 1: Número de Asociado y Sucursal
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panelFormulario.add(new JLabel("N° Asociado:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtNumeroAsociado = new JTextField(15);
        panelFormulario.add(txtNumeroAsociado, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panelFormulario.add(new JLabel("Sucursal:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1.0;
        cmbSucursalAsociado = new JComboBox<>();
        panelFormulario.add(cmbSucursalAsociado, gbc);

        // Fila 2: Botones CRUD
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnRegistrar = new JButton("Registrar Asociado");
        JButton btnActualizar = new JButton("Actualizar Datos");
        JButton btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnLimpiar);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        panelFormulario.add(panelBotones, gbc);

        panelPrincipal.add(panelFormulario, BorderLayout.NORTH);

        // Panel central con buscador + tabla
        JPanel panelCentro = new JPanel(new BorderLayout(6, 6));
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelBusqueda.add(new JLabel("Buscar por Cédula:"));
        txtBuscarCedula = new JTextField(15);
        JButton btnBuscar = new JButton("Buscar");
        JButton btnVerTodos = new JButton("Ver Todos");
        panelBusqueda.add(txtBuscarCedula);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnVerTodos);

        panelCentro.add(panelBusqueda, BorderLayout.NORTH);

        modeloTablaAsociados = new DefaultTableModel(
                new Object[]{"Cédula", "Nombre", "N° Asociado", "Sucursal", "Saldo Aportes (₡)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaAsociados = new JTable(modeloTablaAsociados);
        tablaAsociados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabla = new JScrollPane(tablaAsociados);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Asociados Registrados"));

        panelCentro.add(scrollTabla, BorderLayout.CENTER);
        panelPrincipal.add(panelCentro, BorderLayout.CENTER);

        // Eventos
        btnRegistrar.addActionListener(e -> accionRegistrarAsociado());
        btnActualizar.addActionListener(e -> accionActualizarAsociado());
        btnLimpiar.addActionListener(e -> limpiarFormularioAsociado());
        btnBuscar.addActionListener(e -> accionBuscarAsociado());
        btnVerTodos.addActionListener(e -> {
            txtBuscarCedula.setText("");
            cargarTablaAsociados();
        });

        tablaAsociados.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaAsociados.getSelectedRow() != -1) {
                int fila = tablaAsociados.getSelectedRow();
                String cedula = modeloTablaAsociados.getValueAt(fila, 0).toString();
                Asociado seleccionado = controlador.buscarAsociadoPorCedula(cedula);
                if (seleccionado != null) {
                    txtCedulaAsociado.setText(seleccionado.getCedula());
                    txtNombreAsociado.setText(seleccionado.getNombre());
                    txtNumeroAsociado.setText(seleccionado.getNumeroAsociado());
                    seleccionarSucursalEnCombo(seleccionado.getSucursal());

                    // Cédula y N° de asociado son inmutables tras el registro
                    txtCedulaAsociado.setEditable(false);
                    txtNumeroAsociado.setEditable(false);
                }
            }
        });

        return panelPrincipal;
    }

    private void accionRegistrarAsociado() {
        Sucursal sucursalSeleccionada = (Sucursal) cmbSucursalAsociado.getSelectedItem();
        if (sucursalSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Debe registrar al menos una sucursal antes de crear asociados.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            controlador.registrarAsociado(
                    txtCedulaAsociado.getText(),
                    txtNombreAsociado.getText(),
                    txtNumeroAsociado.getText(),
                    sucursalSeleccionada.getCodigo()
            );
            cargarTablaAsociados();
            limpiarFormularioAsociado();
            JOptionPane.showMessageDialog(this, "Asociado registrado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar asociado:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionActualizarAsociado() {
        Sucursal sucursalSeleccionada = (Sucursal) cmbSucursalAsociado.getSelectedItem();
        if (sucursalSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una sucursal válida.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            controlador.actualizarAsociado(
                    txtCedulaAsociado.getText(),
                    txtNombreAsociado.getText(),
                    sucursalSeleccionada.getCodigo()
            );
            cargarTablaAsociados();
            limpiarFormularioAsociado();
            JOptionPane.showMessageDialog(this, "Datos del asociado actualizados.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar asociado:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionBuscarAsociado() {
        String cedula = txtBuscarCedula.getText().trim();
        if (cedula.isEmpty()) {
            cargarTablaAsociados();
            return;
        }

        Asociado encontrado = controlador.buscarAsociadoPorCedula(cedula);
        modeloTablaAsociados.setRowCount(0);
        if (encontrado != null) {
            modeloTablaAsociados.addRow(new Object[]{
                encontrado.getCedula(),
                encontrado.getNombre(),
                encontrado.getNumeroAsociado(),
                encontrado.getSucursal().getCodigo() + " - " + encontrado.getSucursal().getNombre(),
                String.format("%.2f", encontrado.getSaldoAportes())
            });
        } else {
            JOptionPane.showMessageDialog(this, "No se encontró ningún asociado con la cédula: " + cedula, "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void limpiarFormularioAsociado() {
        txtCedulaAsociado.setText("");
        txtNombreAsociado.setText("");
        txtNumeroAsociado.setText("");
        txtCedulaAsociado.setEditable(true);
        txtNumeroAsociado.setEditable(true);
        if (cmbSucursalAsociado.getItemCount() > 0) {
            cmbSucursalAsociado.setSelectedIndex(0);
        }
        tablaAsociados.clearSelection();
        txtCedulaAsociado.requestFocus();
    }

    private void cargarComboSucursales() {
        DefaultComboBoxModel<Sucursal> modeloCombo = new DefaultComboBoxModel<>();
        for (Sucursal s : controlador.listarSucursales()) {
            modeloCombo.addElement(s);
        }
        cmbSucursalAsociado.setModel(modeloCombo);
    }

    private void seleccionarSucursalEnCombo(Sucursal objetivo) {
        for (int i = 0; i < cmbSucursalAsociado.getItemCount(); i++) {
            if (cmbSucursalAsociado.getItemAt(i).equals(objetivo)) {
                cmbSucursalAsociado.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarTablaAsociados() {
        modeloTablaAsociados.setRowCount(0);
        for (Asociado a : controlador.listarAsociados()) {
            modeloTablaAsociados.addRow(new Object[]{
                a.getCedula(),
                a.getNombre(),
                a.getNumeroAsociado(),
                a.getSucursal().getCodigo() + " - " + a.getSucursal().getNombre(),
                String.format("%.2f", a.getSaldoAportes())
            });
        }
    }

    //  PANEL DE APORTES 

    private JPanel crearPanelAportes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel panelContenedor = new JPanel(new GridBagLayout());
        panelContenedor.setBorder(BorderFactory.createTitledBorder("Movimientos de Aportes de Capital"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 0: Búsqueda de asociado
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelContenedor.add(new JLabel("Cédula del Asociado:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtCedulaAporte = new JTextField(18);
        panelContenedor.add(txtCedulaAporte, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        JButton btnConsultar = new JButton("Consultar Asociado");
        panelContenedor.add(btnConsultar, gbc);

        // Fila 1: Nombre del asociado encontrado
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelContenedor.add(new JLabel("Asociado:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        lblNombreAsociadoAporte = new JLabel("---");
        lblNombreAsociadoAporte.setFont(lblNombreAsociadoAporte.getFont().deriveFont(Font.BOLD));
        panelContenedor.add(lblNombreAsociadoAporte, gbc);

        // Fila 2: Saldo actual
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        panelContenedor.add(new JLabel("Saldo Actual de Aportes:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        lblSaldoActualAporte = new JLabel("₡ 0.00");
        lblSaldoActualAporte.setFont(lblSaldoActualAporte.getFont().deriveFont(Font.BOLD, 16f));
        panelContenedor.add(lblSaldoActualAporte, gbc);

        // Fila 3: Monto de transacción
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panelContenedor.add(new JLabel("Monto (₡):"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        txtMontoAporte = new JTextField(18);
        panelContenedor.add(txtMontoAporte, gbc);

        // Fila 4: Botones de Depositar y Retirar
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        JButton btnDepositar = new JButton("Depositar Aporte");
        JButton btnRetirar = new JButton("Retirar Aporte");
        JButton btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnDepositar);
        panelBotones.add(btnRetirar);
        panelBotones.add(btnLimpiar);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        panelContenedor.add(panelBotones, gbc);

        panelPrincipal.add(panelContenedor, BorderLayout.NORTH);

        // Eventos
        btnConsultar.addActionListener(e -> consultarAsociadoParaAporte());
        btnDepositar.addActionListener(e -> procesarMovimientoAporte(true));
        btnRetirar.addActionListener(e -> procesarMovimientoAporte(false));
        btnLimpiar.addActionListener(e -> {
            txtCedulaAporte.setText("");
            txtMontoAporte.setText("");
            lblNombreAsociadoAporte.setText("---");
            lblSaldoActualAporte.setText("₡ 0.00");
            txtCedulaAporte.requestFocus();
        });

        return panelPrincipal;
    }

    private void consultarAsociadoParaAporte() {
        String cedula = txtCedulaAporte.getText().trim();
        if (cedula.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la cédula del asociado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Asociado asociado = controlador.buscarAsociadoPorCedula(cedula);
        if (asociado == null) {
            lblNombreAsociadoAporte.setText("---");
            lblSaldoActualAporte.setText("₡ 0.00");
            JOptionPane.showMessageDialog(this, "No se encontró ningún asociado con esa cédula.", "No encontrado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        lblNombreAsociadoAporte.setText(asociado.getNombre() + " (" + asociado.getNumeroAsociado() + ")");
        lblSaldoActualAporte.setText(String.format("₡ %.2f", asociado.getSaldoAportes()));
    }

    private void procesarMovimientoAporte(boolean esDeposito) {
        String cedula = txtCedulaAporte.getText().trim();
        if (cedula.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la cédula del asociado.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double monto;
        try {
            monto = Double.parseDouble(txtMontoAporte.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto numérico válido.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (esDeposito) {
                controlador.depositarAporte(cedula, monto);
            } else {
                controlador.retirarAporte(cedula, monto);
            }

            txtMontoAporte.setText("");
            consultarAsociadoParaAporte();
            cargarTablaAsociados();

            String mensaje = esDeposito ? "Depósito registrado correctamente." : "Retiro registrado correctamente.";
            JOptionPane.showMessageDialog(this, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar el movimiento:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // PUNTO DE ENTRADA 

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal().setVisible(true);
        });
    }
    
    // Componentes de la pestaña Reportes (Reporte 1: Asociados por sucursal)
    private JComboBox<Sucursal> cmbSucursalReporte;
    private JTable tablaReporteAsociados;
    private DefaultTableModel modeloTablaReporteAsociados;
    private JLabel lblTotalAportesSucursal;
    
 
    
    //  PANEL DE REPORTES (REPORTE 1) 

    private JPanel crearPanelReportes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelFiltro.setBorder(BorderFactory.createTitledBorder("Reporte 1: Asociados por Sucursal"));

        panelFiltro.add(new JLabel("Sucursal:"));
        cmbSucursalReporte = new JComboBox<>();
        panelFiltro.add(cmbSucursalReporte);

        JButton btnGenerarReporte = new JButton("Generar Reporte");
        JButton btnLimpiarReporte = new JButton("Limpiar");
        panelFiltro.add(btnGenerarReporte);
        panelFiltro.add(btnLimpiarReporte);

        panelPrincipal.add(panelFiltro, BorderLayout.NORTH);

        modeloTablaReporteAsociados = new DefaultTableModel(
                new Object[]{"Cédula", "Nombre", "N° Asociado", "Saldo Aportes (₡)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaReporteAsociados = new JTable(modeloTablaReporteAsociados);
        JScrollPane scrollTabla = new JScrollPane(tablaReporteAsociados);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Detalle de Asociados de la Sucursal"));
        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);

        JPanel panelResumen = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        lblTotalAportesSucursal = new JLabel("Total Aportes en Sucursal: ₡ 0.00");
        lblTotalAportesSucursal.setFont(lblTotalAportesSucursal.getFont().deriveFont(Font.BOLD, 14f));
        panelResumen.add(lblTotalAportesSucursal);
        panelPrincipal.add(panelResumen, BorderLayout.SOUTH);

        btnGenerarReporte.addActionListener(e -> accionGenerarReportePorSucursal());
        btnLimpiarReporte.addActionListener(e -> {
            modeloTablaReporteAsociados.setRowCount(0);
            lblTotalAportesSucursal.setText("Total Aportes en Sucursal: ₡ 0.00");
        });

        return panelPrincipal;
    }

    private void cargarComboSucursalesReporte() {
        DefaultComboBoxModel<Sucursal> modeloCombo = new DefaultComboBoxModel<>();
        for (Sucursal s : controlador.listarSucursales()) {
            modeloCombo.addElement(s);
        }
        cmbSucursalReporte.setModel(modeloCombo);
    }

    private void accionGenerarReportePorSucursal() {
        Sucursal seleccionada = (Sucursal) cmbSucursalReporte.getSelectedItem();
        if (seleccionada == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una sucursal para generar el reporte.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            modeloTablaReporteAsociados.setRowCount(0);
            double sumaAportes = 0.0;

            for (Asociado a : controlador.obtenerAsociadosPorSucursal(seleccionada.getCodigo())) {
                modeloTablaReporteAsociados.addRow(new Object[]{
                    a.getCedula(),
                    a.getNombre(),
                    a.getNumeroAsociado(),
                    String.format("%.2f", a.getSaldoAportes())
                });
                sumaAportes += a.getSaldoAportes();
            }

            lblTotalAportesSucursal.setText(String.format("Total Aportes en Sucursal: ₡ %.2f", sumaAportes));

            if (modeloTablaReporteAsociados.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "La sucursal seleccionada no tiene asociados registrados.",
                        "Sin datos",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void accionCargarDatosConFileChooser() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar archivo de datos");
        selector.setFileSelectionMode(JFileChooser.FILES_ONLY);

        int resultado = selector.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivoSeleccionado = selector.getSelectedFile();
            try {
                int cantidad = controlador.cargarDatosDesdeArchivo(archivoSeleccionado);
                refrescarTodo();
                JOptionPane.showMessageDialog(this,
                        "Proceso finalizado. Registros nuevos importados: " + cantidad,
                        "Carga de Datos",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación de Archivo", JOptionPane.WARNING_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al leer o guardar los datos:\n" + ex.getMessage(),
                        "Error de Archivo",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private VentanaModuloB ventanaModuloB;

private void abrirVentanaModuloB() {
    if (ventanaModuloB == null || !ventanaModuloB.isDisplayable()) {
        ventanaModuloB = new VentanaModuloB();
        ventanaModuloB.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ventanaModuloB.setLocationRelativeTo(this);
        ventanaModuloB.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refrescarTodo();
            }
        });
    }
    ventanaModuloB.setVisible(true);
    ventanaModuloB.toFront();
}
}
