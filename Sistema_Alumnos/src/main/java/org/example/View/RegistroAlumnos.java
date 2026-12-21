package org.example.View;

import org.example.DTO.Alumnos;
import org.example.DTO.Cursos;
import org.example.DTO.Usuarios;
import org.example.Services.AlumnoService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

public class RegistroAlumnos extends javax.swing.JFrame {

    AlumnoService AS=new AlumnoService();
    DefaultTableModel ModeloAlumno=new DefaultTableModel();
    Alumnos alumno=new Alumnos();


    private JTextField IdTxt;
    private JTextField NombreTxt;
    private JTextField ApellidoTxt;
    private JTextField FechaNacimientoTxt;
    private JTextField CorreoTxt;
    private JTextField NuevoCorreoTxt;
    private JTextField AlumnoTxt;
    private JTextField IdAlumnoBuscarTxt;
    private JTable TablaAlumnos;

    public RegistroAlumnos(){
        setTitle("Registro Alumnos");
        setSize(1100,900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        MenuNavigation.instalarVolverAlMenu(this);
        ListarAlumnos();
    }
    private void initComponents(){
        setLayout(new BorderLayout());
        // Panel para registro de Alumnos
        JPanel PanelRegistroAlumnos=new JPanel();
        PanelRegistroAlumnos.setLayout(new GridLayout(0,2,10,10));
        PanelRegistroAlumnos.setBackground(Color.LIGHT_GRAY);

        // labels
        JLabel labelNombre=new JLabel("Nombre");
        labelNombre.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelApellido=new JLabel("Apellido");
        labelNombre.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelNacimiento=new JLabel("Fecha de Nacimiento");
        labelNacimiento.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelCorreo=new JLabel("Correo Electronico");
        labelCorreo.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelIdAlumno=new JLabel("ID del alumno");
        JLabel IdAlumnoaeditar=new JLabel("");


        JLabel labelNuevocorreo=new JLabel("Nuevo Correo electrónico");
        labelNuevocorreo.setFont(new Font("Arial", Font.BOLD, 14));



        JLabel labelAlumnoAEliminar=new JLabel("Alumno a eliminar");

        labelAlumnoAEliminar.setFont(new Font("Arial", Font.BOLD, 14));
        JLabel IdAlumnoaeliminar=new JLabel("");
        JLabel labelAlumnoABuscar=new JLabel("Alumno a buscar");
        labelAlumnoABuscar.setFont(new Font("Arial", Font.BOLD, 14));


        //botones
        JButton botonRegistroAlumnos=new JButton("Registrar alumno");
        botonRegistroAlumnos.setFont(new Font("Arial", Font.BOLD, 14));
        botonRegistroAlumnos.setBackground(new Color(51, 153, 255));
        botonRegistroAlumnos.setForeground(Color.WHITE);
        botonRegistroAlumnos.setFocusPainted(false);
        botonRegistroAlumnos.setBorderPainted(false);
        botonRegistroAlumnos.setPreferredSize(new Dimension(120,35));

        JButton botonEdicionAlumnos=new JButton("editar");
        botonEdicionAlumnos.setFont(new Font("Arial", Font.BOLD, 14));
        botonEdicionAlumnos.setBackground(new Color(51, 153, 255));
        botonEdicionAlumnos.setForeground(Color.WHITE);
        botonEdicionAlumnos.setFocusPainted(false);
        botonEdicionAlumnos.setBorderPainted(false);
        botonEdicionAlumnos.setPreferredSize(new Dimension(120,35));

        JButton botonEliminacionAlumnos=new JButton("eliminar Alumno");
        botonEliminacionAlumnos.setFont(new Font("Arial", Font.BOLD, 14));
        botonEliminacionAlumnos.setBackground(new Color(51, 153, 255));
        botonEliminacionAlumnos.setForeground(Color.WHITE);
        botonEliminacionAlumnos.setFocusPainted(false);
        botonEliminacionAlumnos.setBorderPainted(false);
        botonEliminacionAlumnos.setPreferredSize(new Dimension(120,35));

        JButton botonBusquedaAlumnos=new JButton("buscar Alumno");
        botonBusquedaAlumnos.setFont(new Font("Arial", Font.BOLD, 14));
        botonBusquedaAlumnos.setBackground(new Color(51, 153, 255));
        botonBusquedaAlumnos.setForeground(Color.WHITE);
        botonBusquedaAlumnos.setFocusPainted(false);
        botonBusquedaAlumnos.setBorderPainted(false);
        botonBusquedaAlumnos.setPreferredSize(new Dimension(120,35));

        IdTxt=new JTextField(10);
        NombreTxt=new JTextField(10);
        ApellidoTxt=new JTextField(10);
        FechaNacimientoTxt=new JTextField(10);
        CorreoTxt=new JTextField(10);
        NuevoCorreoTxt=new JTextField(10);
        AlumnoTxt=new JTextField(10);
        IdAlumnoBuscarTxt=new JTextField(10);
        labelNuevocorreo.setVisible(false);
        NuevoCorreoTxt.setVisible(false);



        //Agregar elementos al panel
        PanelRegistroAlumnos.add(labelNombre);
        PanelRegistroAlumnos.add(NombreTxt);

        PanelRegistroAlumnos.add(labelApellido);
        PanelRegistroAlumnos.add(ApellidoTxt);

        PanelRegistroAlumnos.add(labelNacimiento);
        PanelRegistroAlumnos.add(FechaNacimientoTxt);

        PanelRegistroAlumnos.add(labelCorreo);
        PanelRegistroAlumnos.add(CorreoTxt);


        PanelRegistroAlumnos.add(labelIdAlumno); // "ID del alumno" (Edición)
        PanelRegistroAlumnos.add(AlumnoTxt); // Campo de texto para ID de Edición
        PanelRegistroAlumnos.add(labelNuevocorreo);
        PanelRegistroAlumnos.add(NuevoCorreoTxt);
        PanelRegistroAlumnos.add(labelAlumnoABuscar);
        PanelRegistroAlumnos.add(IdAlumnoBuscarTxt);

        PanelRegistroAlumnos.add(botonEliminacionAlumnos);


        PanelRegistroAlumnos.add(botonEdicionAlumnos);
        PanelRegistroAlumnos.add(botonRegistroAlumnos);
        PanelRegistroAlumnos.add(botonBusquedaAlumnos);
        // Panel para la tabla
        JPanel PanelTablaAlumnos = new JPanel(new BorderLayout());
        PanelTablaAlumnos.setBorder(BorderFactory.createTitledBorder("Lista de Alumnos"));
        PanelTablaAlumnos.setBackground(Color.LIGHT_GRAY);

        ModeloAlumno = new DefaultTableModel(new String[]{"Id", "Nombre", "Apellido", "Fecha_Nacimiento", "Correo_electronico"}, 0);
        TablaAlumnos = new JTable(ModeloAlumno);
        JScrollPane scrollTabla = new JScrollPane(TablaAlumnos);
        PanelTablaAlumnos.add(scrollTabla, BorderLayout.CENTER);
        add(PanelRegistroAlumnos, BorderLayout.NORTH);
        add(PanelTablaAlumnos, BorderLayout.CENTER);

        // Estilos
        IdTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        NombreTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        ApellidoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        FechaNacimientoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        CorreoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        NuevoCorreoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        AlumnoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        IdAlumnoBuscarTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        // Lógica de los botones
        botonRegistroAlumnos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Alumnos alumno=new Alumnos();
                alumno.setNombre(NombreTxt.getText());
                alumno.setApellido(ApellidoTxt.getText());
                alumno.setCorreo_electronico(CorreoTxt.getText());
                try {
                    if (AS.registrarAlumno(alumno, FechaNacimientoTxt.getText().trim())) {
                        JOptionPane.showMessageDialog(RegistroAlumnos.this, "Alumno registrado con éxito");
                    } else {
                        JOptionPane.showMessageDialog(
                                RegistroAlumnos.this, "No se pudo registrar el alumno.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroAlumnos.this, ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroAlumnos.this,
                            "No se pudo registrar el alumno: " + ex.getMessage(),
                            "Error de base de datos",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroAlumnos.this,
                            "No se pudo registrar el alumno: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                ListarAlumnos();
                limpiarDatosAlumno();
            }
        });
        TablaAlumnos.getSelectionModel().addListSelectionListener(e ->{
            if (!e.getValueIsAdjusting()) {
                int filaSeleccionada = TablaAlumnos.getSelectedRow();
                boolean alumnoSeleccionado = filaSeleccionada != -1;
                if (alumnoSeleccionado) {
                    int filaModelo = TablaAlumnos.convertRowIndexToModel(filaSeleccionada);
                    Object idAlumno = ModeloAlumno.getValueAt(filaModelo, 0);
                    alumnoSeleccionado = idAlumno != null && !idAlumno.toString().isBlank();
                    AlumnoTxt.setText(alumnoSeleccionado ? idAlumno.toString() : "");
                } else {
                    AlumnoTxt.setText("");
                }
                labelIdAlumno.setVisible(alumnoSeleccionado);
                labelNuevocorreo.setVisible(alumnoSeleccionado);
                NuevoCorreoTxt.setVisible(alumnoSeleccionado);
                PanelRegistroAlumnos.revalidate();
                PanelRegistroAlumnos.repaint();
            }
        });
        botonEdicionAlumnos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                NombreTxt.setEnabled(false);
                ApellidoTxt.setEnabled(false);
                FechaNacimientoTxt.setEnabled(false);
                CorreoTxt.setEnabled(false);
                labelIdAlumno.setVisible(true);
                IdAlumnoaeditar.setVisible(true);
                int fila=TablaAlumnos.getSelectedRow();
                if (fila == -1){
                    JOptionPane.showMessageDialog(null, "seleccione un alumno");
                    return;
                }
                String nuevoCorreo= NuevoCorreoTxt.getText();

                try {
                    AS.editarCorreo(nuevoCorreo, AlumnoTxt.getText());
                    JOptionPane.showMessageDialog(null, "modificacion realizada con exito");
                    ListarAlumnos();
                    limpiarDatosAlumno();
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroAlumnos.this, ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroAlumnos.this,
                            "No se pudo actualizar el correo: " + ex.getMessage(),
                            "Error de base de datos",
                            JOptionPane.ERROR_MESSAGE);
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroAlumnos.this,
                            "No se pudo actualizar el correo: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        botonEliminacionAlumnos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                NombreTxt.setEnabled(false);
                ApellidoTxt.setEnabled(false);
                FechaNacimientoTxt.setEnabled(false);
                CorreoTxt.setEnabled(false);
                labelIdAlumno.setVisible(true);
                IdAlumnoaeliminar.setVisible(true);
                int fila=TablaAlumnos.getSelectedRow();
                if (fila == -1){
                    JOptionPane.showMessageDialog(null, "seleccione un alumno");
                    return;
                }
                String idSeleccionado = AlumnoTxt.getText().trim();
                try {
                    if (AS.eliminarAlumno(idSeleccionado)){
                         JOptionPane.showMessageDialog(null, "alumno eliminado con exito");
                     }
                     else{
                         JOptionPane.showMessageDialog(null, "error al eliminar el alumno");
                     }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroAlumnos.this,
                            "No se pudo eliminar el alumno: " + ex.getMessage(),
                            "Error de base de datos",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroAlumnos.this, ex.getMessage(), "No se pudo eliminar", JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroAlumnos.this,
                            "No se pudo eliminar el alumno: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                ListarAlumnos();
                limpiarDatosAlumno();

            }
        });

     botonBusquedaAlumnos.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
         String idBusqueda = IdAlumnoBuscarTxt.getText().trim();

            Alumnos alumnoEncontrado;
            try {
                alumnoEncontrado = AS.ObtenerAlumnosPorId(idBusqueda);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error al buscar el alumno: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        RegistroAlumnos.this, ex.getMessage(), "No se pudo buscar", JOptionPane.ERROR_MESSAGE);
                return;
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        RegistroAlumnos.this,
                        "No se pudo buscar el alumno: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            ModeloAlumno.setRowCount(0);
            ModeloAlumno.addRow(new Object[]{
                    alumnoEncontrado.getId(),
                    alumnoEncontrado.getNombre(),
                    alumnoEncontrado.getApellido(),
                    alumnoEncontrado.getFecha_Nacimiento(),
                    alumnoEncontrado.getCorreo_electronico()
            });
            TablaAlumnos.setRowSelectionInterval(0, 0);
        }
    }
        );
}
        private void ListarAlumnos(){
            List<Alumnos>ListaAlumnos=null;
            try {
                ListaAlumnos = AS.listarAlumnos();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "No se pudieron cargar los alumnos: " + ex.getMessage(),
                        "Error de base de datos",
                        JOptionPane.ERROR_MESSAGE);
                return;
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "No se pudieron cargar los alumnos: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            ModeloAlumno.setRowCount(0);
            ModeloAlumno= (DefaultTableModel) TablaAlumnos.getModel();
            Object[] Objeto =new Object[6];
            for (int i=0; i<ListaAlumnos.size();i++){
                Objeto[0]=ListaAlumnos.get(i).getId();
                Objeto[1]=ListaAlumnos.get(i).getNombre();
                Objeto[2]=ListaAlumnos.get(i).getApellido();
                Objeto[3]=ListaAlumnos.get(i).getFecha_Nacimiento();
                Objeto[4]=ListaAlumnos.get(i).getCorreo_electronico();
                ModeloAlumno.addRow(Objeto);
            }
            TablaAlumnos.setModel(ModeloAlumno);
        }
        public void limpiarDatosAlumno(){
            NombreTxt.setText("");
            ApellidoTxt.setText("");
            FechaNacimientoTxt.setText("");
            CorreoTxt.setText("");
            NuevoCorreoTxt.setText("");


            NombreTxt.setEnabled(true);
            ApellidoTxt.setEnabled(true);
            FechaNacimientoTxt.setEnabled(true);
            CorreoTxt.setEnabled(true);

        }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new RegistroAlumnos().setVisible(true));
    }
        }
