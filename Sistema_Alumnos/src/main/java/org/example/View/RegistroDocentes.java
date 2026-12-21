package org.example.View;

import org.example.DTO.Docentes;
import org.example.Services.DocenteService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class RegistroDocentes extends javax.swing.JFrame {

    DocenteService DS = new DocenteService();
    DefaultTableModel ModeloDocente = new DefaultTableModel();
    Docentes docente = new Docentes();

    private JTextField IdTxt;
    private JTextField NombreTxt;
    private JTextField ApellidoTxt;
    private JTextField FechaNacimientoTxt;
    private JTextField FechaContratacionTxt;
    private JTextField CorreoTxt;
    private JCheckBox ActivoCheckBox;
    private JTextField NuevoCorreoTxt;
    private JLabel labelNuevoCorreo;
    private JTextField DocenteTxt;
    private JTable TablaDocentes;

    public RegistroDocentes() {
        setTitle("Registro Docentes");
        setSize(1100, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        MenuNavigation.instalarVolverAlMenu(this);
        ListarDocentes();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        // Panel para registro de Docentes
        JPanel PanelRegistroDocentes = new JPanel();
        PanelRegistroDocentes.setLayout(new GridLayout(12, 2, 10, 10));
        PanelRegistroDocentes.setBackground(Color.LIGHT_GRAY);

        // Labels
        JLabel labelNombre = new JLabel("Nombre");
        labelNombre.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelApellido = new JLabel("Apellido");
        labelApellido.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelNacimiento = new JLabel("Fecha de Nacimiento");
        labelNacimiento.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelContratacion = new JLabel("Fecha de Contratación");
        labelContratacion.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelCorreo = new JLabel("Correo Electrónico");
        labelCorreo.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelActivo = new JLabel("Activo");
        labelActivo.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelIdDocente = new JLabel("ID del docente");
        JLabel IdDocenteAEditar = new JLabel("");

        labelNuevoCorreo = new JLabel("Nuevo Correo Electrónico");
        labelNuevoCorreo.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelDocenteAEliminar = new JLabel("Docente a eliminar");
        labelDocenteAEliminar.setFont(new Font("Arial", Font.BOLD, 14));
        JLabel IdDocenteAEliminar = new JLabel("");

        JLabel labelDocenteABuscar = new JLabel("Docente a buscar");
        labelDocenteABuscar.setFont(new Font("Arial", Font.BOLD, 14));

        // Botones
        JButton botonRegistroDocentes = new JButton("Registrar docente");
        botonRegistroDocentes.setFont(new Font("Arial", Font.BOLD, 14));
        botonRegistroDocentes.setBackground(new Color(51, 153, 255));
        botonRegistroDocentes.setForeground(Color.WHITE);
        botonRegistroDocentes.setFocusPainted(false);
        botonRegistroDocentes.setBorderPainted(false);
        botonRegistroDocentes.setPreferredSize(new Dimension(120, 35));

        JButton botonEdicionDocentes = new JButton("Editar");
        botonEdicionDocentes.setFont(new Font("Arial", Font.BOLD, 14));
        botonEdicionDocentes.setBackground(new Color(51, 153, 255));
        botonEdicionDocentes.setForeground(Color.WHITE);
        botonEdicionDocentes.setFocusPainted(false);
        botonEdicionDocentes.setBorderPainted(false);
        botonEdicionDocentes.setPreferredSize(new Dimension(120, 35));

        JButton botonEliminacionDocentes = new JButton("Eliminar docente");
        botonEliminacionDocentes.setFont(new Font("Arial", Font.BOLD, 14));
        botonEliminacionDocentes.setBackground(new Color(51, 153, 255));
        botonEliminacionDocentes.setForeground(Color.WHITE);
        botonEliminacionDocentes.setFocusPainted(false);
        botonEliminacionDocentes.setBorderPainted(false);
        botonEliminacionDocentes.setPreferredSize(new Dimension(120, 35));

        JButton botonBusquedaDocentes = new JButton("Buscar docente");
        botonBusquedaDocentes.setFont(new Font("Arial", Font.BOLD, 14));
        botonBusquedaDocentes.setBackground(new Color(51, 153, 255));
        botonBusquedaDocentes.setForeground(Color.WHITE);
        botonBusquedaDocentes.setFocusPainted(false);
        botonBusquedaDocentes.setBorderPainted(false);
        botonBusquedaDocentes.setPreferredSize(new Dimension(120, 35));

        IdTxt = new JTextField(10);
        NombreTxt = new JTextField(10);
        ApellidoTxt = new JTextField(10);
        FechaNacimientoTxt = new JTextField(10);
        FechaContratacionTxt = new JTextField(10);
        CorreoTxt = new JTextField(10);
        ActivoCheckBox = new JCheckBox();
        NuevoCorreoTxt = new JTextField(10);
        DocenteTxt = new JTextField(10);
        labelNuevoCorreo.setVisible(false);
        NuevoCorreoTxt.setVisible(false);

        // Agregar elementos al panel
        PanelRegistroDocentes.add(labelNombre);
        PanelRegistroDocentes.add(NombreTxt);

        PanelRegistroDocentes.add(labelApellido);
        PanelRegistroDocentes.add(ApellidoTxt);

        PanelRegistroDocentes.add(labelNacimiento);
        PanelRegistroDocentes.add(FechaNacimientoTxt);

        PanelRegistroDocentes.add(labelContratacion);
        PanelRegistroDocentes.add(FechaContratacionTxt);

        PanelRegistroDocentes.add(labelCorreo);
        PanelRegistroDocentes.add(CorreoTxt);

        PanelRegistroDocentes.add(labelActivo);
        PanelRegistroDocentes.add(ActivoCheckBox);

        PanelRegistroDocentes.add(labelIdDocente);
        PanelRegistroDocentes.add(DocenteTxt);

        PanelRegistroDocentes.add(labelNuevoCorreo);
        PanelRegistroDocentes.add(NuevoCorreoTxt);

        PanelRegistroDocentes.add(botonEliminacionDocentes);
        PanelRegistroDocentes.add(botonEdicionDocentes);
        PanelRegistroDocentes.add(botonRegistroDocentes);
        PanelRegistroDocentes.add(botonBusquedaDocentes);

        // Panel para la tabla
        JPanel PanelTablaDocentes = new JPanel(new BorderLayout());
        PanelTablaDocentes.setBorder(BorderFactory.createTitledBorder("Lista de Docentes"));
        PanelTablaDocentes.setBackground(Color.LIGHT_GRAY);

        ModeloDocente = new DefaultTableModel(new String[]{"Id", "Nombre", "Apellido", "Fecha_Nacimiento", "Fecha_Contratacion", "Correo_electronico", "Activo"}, 0);
        TablaDocentes = new JTable(ModeloDocente);
        TablaDocentes.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                boolean docenteSeleccionado = TablaDocentes.getSelectedRow() != -1;
                labelNuevoCorreo.setVisible(docenteSeleccionado);
                NuevoCorreoTxt.setVisible(docenteSeleccionado);
                if (!docenteSeleccionado) {
                    NuevoCorreoTxt.setText("");
                }
                PanelRegistroDocentes.revalidate();
                PanelRegistroDocentes.repaint();
            }
        });
        JScrollPane scrollTabla = new JScrollPane(TablaDocentes);
        PanelTablaDocentes.add(scrollTabla, BorderLayout.CENTER);
        add(PanelRegistroDocentes, BorderLayout.NORTH);
        add(PanelTablaDocentes, BorderLayout.CENTER);

        // Estilos
        IdTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        NombreTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        ApellidoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        FechaNacimientoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        FechaContratacionTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        CorreoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        NuevoCorreoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        DocenteTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));

    // Lógica de los botones

botonRegistroDocentes.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            Docentes docente = new Docentes();
            docente.setNombre(NombreTxt.getText());
            docente.setApellido(ApellidoTxt.getText());
            docente.setCorreo_electronico(CorreoTxt.getText());
            docente.setActivo(ActivoCheckBox.isSelected());
            try {
                if (DS.CrearDocente(docente,
                        FechaNacimientoTxt.getText().trim(),
                        FechaContratacionTxt.getText().trim())) {
                    JOptionPane.showMessageDialog(null, "Docente registrado con éxito");
                } else {
                    JOptionPane.showMessageDialog(null, "No se pudo registrar el docente, intente nuevamente");
                }
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        RegistroDocentes.this, ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        RegistroDocentes.this,
                        "No se pudo registrar el docente: " + ex.getMessage(),
                        "Error de base de datos",
                        JOptionPane.ERROR_MESSAGE);
                return;
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        RegistroDocentes.this,
                        "No se pudo registrar el docente: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            ListarDocentes();
            limpiarDatosDocente();
        }
    });
botonEdicionDocentes.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            NombreTxt.setEnabled(false);
            ApellidoTxt.setEnabled(false);
            FechaNacimientoTxt.setEnabled(false);
            FechaContratacionTxt.setEnabled(false);
            CorreoTxt.setEnabled(false);
            int fila = TablaDocentes.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(null, "Seleccione un docente");
                return;
            }
            String nuevoCorreo = NuevoCorreoTxt.getText();
            int filaModelo = TablaDocentes.convertRowIndexToModel(fila);
            String idSeleccionado = ModeloDocente.getValueAt(filaModelo, 0).toString();
            boolean exito;
            try {
                exito = DS.editarCorreo(nuevoCorreo, idSeleccionado);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        RegistroDocentes.this, ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
                return;
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        RegistroDocentes.this,
                        "No se pudo modificar el docente: " + ex.getMessage(),
                        "Error de base de datos",
                        JOptionPane.ERROR_MESSAGE);
                return;
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        RegistroDocentes.this,
                        "No se pudo modificar el docente: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (exito) {
                JOptionPane.showMessageDialog(null, "Modificación realizada con éxito");
            } else {
                JOptionPane.showMessageDialog(null, "Error al realizar modificación");
            }
            ListarDocentes();
            limpiarDatosDocente();
        }
    });
botonEliminacionDocentes.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            int fila = TablaDocentes.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(null, "Seleccione un docente");
                return;
            }
            int filaModelo = TablaDocentes.convertRowIndexToModel(fila);
            Object valorId = ModeloDocente.getValueAt(filaModelo, 0);
            if (valorId == null || valorId.toString().isBlank()) {
                JOptionPane.showMessageDialog(null, "No se pudo obtener el ID del docente");
                return;
            }
            try {
                if (DS.eliminarDocente(valorId.toString())) {
                    JOptionPane.showMessageDialog(null, "Docente eliminado con éxito");
                } else {
                    JOptionPane.showMessageDialog(null, "Error al eliminar el docente");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        RegistroDocentes.this,
                        "No se pudo eliminar el docente: " + ex.getMessage(),
                        "Error de base de datos",
                        JOptionPane.ERROR_MESSAGE);
                return;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        RegistroDocentes.this, ex.getMessage(), "No se pudo eliminar", JOptionPane.ERROR_MESSAGE);
                return;
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        RegistroDocentes.this,
                        "No se pudo eliminar el docente: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            ListarDocentes();
            limpiarDatosDocente();
        }
});
        botonBusquedaDocentes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String idBusqueda = DocenteTxt.getText().trim();

                try {
                    Docentes docenteEncontrado = DS.ObtenerDocentePorId(idBusqueda);
                    ModeloDocente.setRowCount(0);
                    ModeloDocente.addRow(new Object[]{
                            docenteEncontrado.getId(),
                            docenteEncontrado.getNombre(),
                            docenteEncontrado.getApellido(),
                            docenteEncontrado.getFecha_nacimiento(),
                            docenteEncontrado.getFecha_contratacion(),
                            docenteEncontrado.getCorreo_electronico(),
                            docenteEncontrado.isActivo()
                    });
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error al buscar el docente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroDocentes.this,
                            "No se pudo buscar el docente: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

        private void ListarDocentes(){
            List<Docentes> ListaDocentes=null;
            try {
                ListaDocentes= DS.listarDocentes();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "No se pudieron cargar los docentes: " + ex.getMessage(),
                        "Error de base de datos",
                        JOptionPane.ERROR_MESSAGE);
                return;
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "No se pudieron cargar los docentes: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            ModeloDocente.setRowCount(0);
            ModeloDocente= (DefaultTableModel) TablaDocentes.getModel();
            Object[] Objeto =new Object[7];
            for (Docentes listaDocente : ListaDocentes) {
                Objeto[0] = listaDocente.getId();
                Objeto[1] = listaDocente.getNombre();
                Objeto[2] = listaDocente.getApellido();
                Objeto[3] = listaDocente.getFecha_nacimiento();
                Objeto[4] = listaDocente.getFecha_contratacion();
                Objeto[5] = listaDocente.getCorreo_electronico();
                Objeto[6] = listaDocente.isActivo();
                ModeloDocente.addRow(Objeto);
            }
            TablaDocentes.setModel(ModeloDocente);
        }
        public void limpiarDatosDocente(){
            NombreTxt.setText("");
            ApellidoTxt.setText("");
            CorreoTxt.setText("");
            NuevoCorreoTxt.setText("");
            FechaNacimientoTxt.setText("");
            FechaContratacionTxt.setText("");
            ActivoCheckBox.setSelected(false);

            NombreTxt.setEnabled(true);
            ApellidoTxt.setEnabled(true);
            CorreoTxt.setEnabled(true);
            FechaNacimientoTxt.setEnabled(true);
            FechaContratacionTxt.setEnabled(true);
            ActivoCheckBox.setEnabled(true);


        }

    }