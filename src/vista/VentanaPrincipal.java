/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import controlador.CoopeticaControlador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import modelo.Sucursal;
/**
 *
 * ventana principal de escritorio para el sistema de Coopetica R.L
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
        setSize(850, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centra la ventana en pantalla

        pestanas = new JTabbedPane();
        pestanas.addTab("Sucursales", crearPanelSucursales());

        add(pestanas, BorderLayout.CENTER);

        cargarTablaSucursales();
    }
    
    // Panel de Sucursales
    
    private JPanel crearPanelSucursales() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Formulario superior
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

        // Panel de botones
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

        // Tabla central
        modeloTablaSucursales = new DefaultTableModel(new Object[]{"Código", "Nombre de Sucursal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Evita edición directa dentro de la celda
            }
        };

        tablaSucursales = new JTable(modeloTablaSucursales);
        tablaSucursales.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabla = new JScrollPane(tablaSucursales);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Sucursales Registradas"));

        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);

        // Eventos
        btnRegistrar.addActionListener(e -> accionRegistrarSucursal());
        btnActualizar.addActionListener(e -> accionActualizarSucursal());
        btnEliminar.addActionListener(e -> accionEliminarSucursal());
        btnLimpiar.addActionListener(e -> limpiarFormularioSucursal());

        tablaSucursales.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaSucursales.getSelectedRow() != -1) {
                int fila = tablaSucursales.getSelectedRow();
                txtCodigoSucursal.setText(modeloTablaSucursales.getValueAt(fila, 0).toString());
                txtNombreSucursal.setText(modeloTablaSucursales.getValueAt(fila, 1).toString());
                txtCodigoSucursal.setEditable(false); // El código no se edita al seleccionar
            }
        });

        return panelPrincipal;
    }

    private void accionRegistrarSucursal() {
        try {
            controlador.registrarSucursal(txtCodigoSucursal.getText(), txtNombreSucursal.getText());
            cargarTablaSucursales();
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
            cargarTablaSucursales();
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
                cargarTablaSucursales();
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

    // ==================== PUNTO DE ENTRADA ====================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal().setVisible(true);
        });
    }
}
