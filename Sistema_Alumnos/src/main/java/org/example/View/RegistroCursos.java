package org.example.View;

import org.example.DTO.Cursos;
import org.example.DTO.Usuarios;
import org.example.Services.CursoService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

public class RegistroCursos extends javax.swing.JFrame {

    Usuarios usuario=new Usuarios();
    CursoService CS=new CursoService();
    org.example.DTO.Cursos curso=new org.example.DTO.Cursos();
    DefaultTableModel ModeloCurso=new DefaultTableModel();
    private boolean modificandoCupo;

    private JTextField IdTxt;
    private JTextField NombreTxt;
    private JTextField NivelTxt;
    private JTextField CupoTxt;
    private JTextField CursoAEliminarTxt;
    private JTextField NuevoCupoTxt;
    private JTextField CursoABuscarTxt;
    private JTable TablaCursos;




    public RegistroCursos() {
        setTitle("Registro Cursos");
        setSize(600,500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        MenuNavigation.instalarVolverAlMenu(this);
        ListarCursos();
    }
    private void initComponents(){
        setLayout(new BorderLayout());
        // Panel para registro de curso
        JPanel PanelRegistro = new JPanel();
        PanelRegistro.setLayout(new GridLayout(4,2,10,10)); // 4 filas, 2 columnas
        PanelRegistro.setBackground(Color.LIGHT_GRAY);

        // labels


        JLabel labelNombre = new JLabel("nombre");
        labelNombre.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelNivel = new JLabel("nivel");
        labelNivel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelCupo = new JLabel("Cupo");
        labelCupo.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelIdCurso = new JLabel("ID del Curso: ");
        JLabel idCursoSeleccionado = new JLabel(""); // Curso seleccionado para modificar

        JLabel labelnuevoCupo=new JLabel("Nuevo cupo");
        labelnuevoCupo.setFont(new Font("Arial", Font.BOLD, 14));
        labelnuevoCupo.setVisible(false);
        JLabel labelCursoAEliminar=new JLabel("Curso a eliminar");
        labelCursoAEliminar.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelCursoABuscar=new JLabel("Id a buscar");
        labelCursoABuscar.setFont(new Font("Arial", Font.BOLD, 14));




        IdTxt=new JTextField(10);
        NombreTxt = new JTextField(10);
        NivelTxt = new JTextField(10);
        CupoTxt = new JTextField(10);
        NuevoCupoTxt=new JTextField(10);
        CursoAEliminarTxt=new JTextField(10);
        CursoABuscarTxt=new JTextField(10);

        NuevoCupoTxt.setVisible(false);




        // botones
        JButton botonRegistroCurso=new JButton("Registrar Curso");
        botonRegistroCurso.setFont(new Font("Arial", Font.BOLD, 14));
        botonRegistroCurso.setBackground(new Color(51, 153, 255));
        botonRegistroCurso.setForeground(Color.WHITE);
        botonRegistroCurso.setFocusPainted(false);
        botonRegistroCurso.setBorderPainted(false);
        botonRegistroCurso.setPreferredSize(new Dimension(120,35));

        JButton botonModificarCurso=new JButton("Modificar Curso");
        botonModificarCurso.setFont(new Font("Arial", Font.BOLD, 14));
        botonModificarCurso.setBackground(new Color(51, 153, 255));
        botonModificarCurso.setForeground(Color.WHITE);
        botonModificarCurso.setFocusPainted(false);
        botonModificarCurso.setBorderPainted(false);
        botonModificarCurso.setPreferredSize(new Dimension(120,35));

        JButton botonEliminarCurso=new JButton("Eliminar Curso");
        botonEliminarCurso.setFont(new Font("Arial", Font.BOLD, 14));
        botonEliminarCurso.setBackground(new Color(51, 153, 255));
        botonEliminarCurso.setForeground(Color.WHITE);
        botonEliminarCurso.setFocusPainted(false);
        botonEliminarCurso.setBorderPainted(false);
        botonEliminarCurso.setPreferredSize(new Dimension(120,35));

        JButton botonBuscarCurso=new JButton("Buscar Curso");
        botonBuscarCurso.setFont(new Font("Arial", Font.BOLD, 14));
        botonBuscarCurso.setBackground(new Color(51, 153, 255));
        botonBuscarCurso.setForeground(Color.WHITE);
        botonBuscarCurso.setFocusPainted(false);
        botonBuscarCurso.setBorderPainted(false);
        botonBuscarCurso.setPreferredSize(new Dimension(120,35));


        PanelRegistro.add(labelNombre);
        PanelRegistro.add(NombreTxt);
        PanelRegistro.add(labelNivel);
        PanelRegistro.add(NivelTxt);
        PanelRegistro.add(labelCupo);
        PanelRegistro.add(CupoTxt);
        PanelRegistro.add(labelIdCurso);
        PanelRegistro.add(idCursoSeleccionado);
        PanelRegistro.add(labelnuevoCupo);
        PanelRegistro.add(NuevoCupoTxt);
        PanelRegistro.add(labelCursoABuscar);
        PanelRegistro.add(CursoABuscarTxt);
        PanelRegistro.add(botonRegistroCurso);
        PanelRegistro.add(botonModificarCurso);
        PanelRegistro.add(botonEliminarCurso);
        PanelRegistro.add(botonBuscarCurso);

        // Panel para la tabla
        JPanel PanelTabla = new JPanel(new BorderLayout());
        PanelTabla.setBorder(BorderFactory.createTitledBorder("Lista de Cursos"));
        PanelTabla.setBackground(Color.LIGHT_GRAY);


        ModeloCurso = new DefaultTableModel(new String[]{"id", "nombre_curso", "nivel", "cupo_maximo"}, 0);
        TablaCursos = new JTable(ModeloCurso);
        JScrollPane scrollTabla = new JScrollPane(TablaCursos);
        PanelTabla.add(scrollTabla, BorderLayout.CENTER);

        add(PanelRegistro, BorderLayout.NORTH);
        add(PanelTabla, BorderLayout.CENTER);

        // Estilos de texto
        IdTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        NombreTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        NivelTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        CupoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        NuevoCupoTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        CursoAEliminarTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        //Logica de los botones
        botonRegistroCurso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    CS.registrarCurso(NombreTxt.getText(), NivelTxt.getText(), CupoTxt.getText());
                    JOptionPane.showMessageDialog(RegistroCursos.this, "Curso registrado con éxito");
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroCursos.this, ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroCursos.this,
                            "No se pudo registrar el curso: " + ex.getMessage(),
                            "Error de base de datos",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroCursos.this,
                            "No se pudo registrar el curso: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                ListarCursos();
                limpiarDatosCurso();

            }});
        TablaCursos.getSelectionModel().addListSelectionListener(e ->{
            if (!e.getValueIsAdjusting()) {
                int FilaSeleccionada=TablaCursos.getSelectedRow();
                if (FilaSeleccionada != -1 ){
                    int filaModelo = TablaCursos.convertRowIndexToModel(FilaSeleccionada);
                    String idSeleccionado = String.valueOf(ModeloCurso.getValueAt(filaModelo, 0));
                    try {
                        if (Integer.parseInt(idSeleccionado) > 0) {
                            curso.setId(idSeleccionado);
                            idCursoSeleccionado.setText(idSeleccionado);
                            CursoAEliminarTxt.setText(idSeleccionado);
                        } else {
                            throw new NumberFormatException();
                        }
                    } catch (NumberFormatException ex) {
                        curso.setId("");
                        idCursoSeleccionado.setText("");
                        CursoAEliminarTxt.setText("");
                        JOptionPane.showMessageDialog(
                                RegistroCursos.this, "No se pudo obtener un ID válido para el curso.",
                                "Selección inválida", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (!modificandoCupo) {
                        idCursoSeleccionado.setVisible(true);
                        labelIdCurso.setVisible(true);
                    }
                }
            }
        });
        botonModificarCurso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int fila=TablaCursos.getSelectedRow();
                if (fila==-1 ){
                    JOptionPane.showMessageDialog(
                            RegistroCursos.this, "Seleccione un curso.", "Dato requerido",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!modificandoCupo) {
                    modificandoCupo = true;
                    NuevoCupoTxt.setText("");
                    labelnuevoCupo.setVisible(true);
                    NuevoCupoTxt.setVisible(true);
                    botonModificarCurso.setText("Guardar cupo");
                    NuevoCupoTxt.requestFocusInWindow();
                    PanelRegistro.revalidate();
                    PanelRegistro.repaint();
                    return;
                }
                try {
                    CS.editarCupo(curso.getId(), NuevoCupoTxt.getText().trim());
                    JOptionPane.showMessageDialog(RegistroCursos.this, "Curso modificado con éxito");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroCursos.this,
                            "No se pudo modificar el curso: " + ex.getMessage(),
                            "Error de base de datos",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroCursos.this, ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroCursos.this,
                            "No se pudo modificar el curso: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                ListarCursos();
                limpiarDatosCurso();

                labelIdCurso.setVisible(false);
                idCursoSeleccionado.setVisible(false);
                finalizarEdicionCupo(botonModificarCurso, labelnuevoCupo);

            }
        });
        botonEliminarCurso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    curso.setId(CursoAEliminarTxt.getText());
                    CS.eliminarCurso(curso);
                    JOptionPane.showMessageDialog(RegistroCursos.this, "Curso eliminado con éxito");
                    labelIdCurso.setVisible(false);
                    idCursoSeleccionado.setVisible(false);
                    ListarCursos();
                } catch (SQLException | IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroCursos.this, ex.getMessage(), "No se pudo eliminar", JOptionPane.ERROR_MESSAGE);
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroCursos.this,
                            "No se pudo eliminar el curso: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }

        });
        botonBuscarCurso.addActionListener(new ActionListener() {
                                               @Override
                                               public void actionPerformed(ActionEvent e) {
                                                   CursoABuscarTxt.setVisible(true);
                                                   try {
                                                       curso.setId(CursoABuscarTxt.getText());
                                                       labelCursoABuscar.setVisible(true);
                                                       idCursoSeleccionado.setText(curso.getId());
                                                       Cursos encontrado = CS.BuscarCurso(curso);
                                                       NombreTxt.setText(encontrado.getNombre_curso());
                                                       NivelTxt.setText(encontrado.getNivel());
                                                       CupoTxt.setText(String.valueOf(encontrado.getCupo_Maximo()));
                                                       ModeloCurso.setRowCount(0);
                                                       ModeloCurso.addRow(new Object[]{
                                                               encontrado.getId(),
                                                               encontrado.getNombre_curso(),
                                                               encontrado.getNivel(),
                                                               encontrado.getCupo_Maximo()
                                                       });
                                                       TablaCursos.setRowSelectionInterval(0, 0);
                                                       JOptionPane.showMessageDialog(
                                                               RegistroCursos.this, "Curso encontrado correctamente");
                                                   } catch (SQLException | IllegalArgumentException ex) {
                                                       JOptionPane.showMessageDialog(
                                                               RegistroCursos.this,
                                                               ex.getMessage(),
                                                               "No se pudo buscar el curso",
                                                               JOptionPane.ERROR_MESSAGE);
                                                   } catch (RuntimeException ex) {
                                                       JOptionPane.showMessageDialog(
                                                               RegistroCursos.this,
                                                               "No se pudo buscar el curso: " + ex.getMessage(),
                                                               "Error",
                                                               JOptionPane.ERROR_MESSAGE);
                                                   }
                                               }
                                           }
        );
    }
    private void ListarCursos()  {
        List<Cursos>ListaCursos= null;
        try {
            ListaCursos = CS.listarCursos();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar los cursos: " + ex.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, "No se pudieron cargar los cursos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        ModeloCurso.setRowCount(0);
        ModeloCurso= (DefaultTableModel) TablaCursos.getModel();
        Object[] Objeto =new Object[4];
        for (int i=0; i<ListaCursos.size();i++){
            Objeto[0]=ListaCursos.get(i).getId();
            Objeto[1]=ListaCursos.get(i).getNombre_curso();
            Objeto[2]=ListaCursos.get(i).getNivel();
            Objeto[3]=ListaCursos.get(i).getCupo_Maximo();
            ModeloCurso.addRow(Objeto);
        }
        TablaCursos.setModel(ModeloCurso);
    }

    void limpiarDatosCurso(){
        NombreTxt.setText("");
        NivelTxt.setText("");
        CupoTxt.setText("");

        NombreTxt.setEnabled(true);
        NivelTxt.setEnabled(true);
        CupoTxt.setEnabled(true);

        NuevoCupoTxt.setVisible(false);
    }

    private void finalizarEdicionCupo(JButton botonModificarCurso, JLabel labelNuevoCupo) {
        modificandoCupo = false;
        NuevoCupoTxt.setText("");
        NuevoCupoTxt.setVisible(false);
        labelNuevoCupo.setVisible(false);
        botonModificarCurso.setText("Modificar Curso");
    }




    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new RegistroCursos().setVisible(true));
    }



}
