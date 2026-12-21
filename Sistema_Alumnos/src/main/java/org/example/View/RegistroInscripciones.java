package org.example.View;

import org.example.DTO.Alumnos;
import org.example.DTO.Cursos;
import org.example.DTO.Inscripciones;
import org.example.DTO.ResultadoAcademico;
import org.example.DTO.Usuarios;
import org.example.Enums.EstadoInscripcion;
import org.example.Services.AlumnoService;
import org.example.Services.CursoService;
import org.example.Services.InscripcionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class RegistroInscripciones extends JFrame {

    Usuarios usuario=new Usuarios();
    CursoService CS=new CursoService();
    InscripcionService IS=new InscripcionService();
    AlumnoService AS=new AlumnoService();
    Inscripciones inscripcion=new Inscripciones();
    DefaultTableModel ModeloInscripcion=new DefaultTableModel();

    private JTextField IdTxt;
    private JComboBox<Alumnos> IdAlumnoTxt;
    private JComboBox<Cursos> IdCursoTxt;
    private JTextField FechaInscripcionTxt;
    private JTextField NotaExamenTxt;
    private JLabel labelNotaExamen;
    private JComboBox<EstadoInscripcion> EstadoCombo;
    private JTextField InscripcionAEliminarTxt;
    private JComboBox<EstadoInscripcion> NuevoEstadoCombo;
    private JComboBox<Cursos> CursoABuscarCombo;
    private JComboBox<Alumnos> AlumnoABuscarCombo;
    private JTable TablaInscripciones;
    private final List<Alumnos> alumnosDisponibles = new ArrayList<>();
    private final List<Cursos> cursosDisponibles = new ArrayList<>();
    private final Map<String, Alumnos> alumnosPorId = new HashMap<>();
    private final Map<String, Cursos> cursosPorId = new HashMap<>();




    public RegistroInscripciones() {
        setTitle("Registro Inscripciones");
        setSize(1100,900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        cargarAlumnosYCursos();
        initComponents();
        MenuNavigation.instalarVolverAlMenu(this);
        ListarInscripciones();
    }

    private void cargarAlumnosYCursos() {
        try {
            for (Alumnos alumno : AS.listarAlumnos()) {
                alumnosDisponibles.add(alumno);
                alumnosPorId.put(alumno.getId(), alumno);
            }
            for (Cursos curso : CS.listarCursos()) {
                cursosDisponibles.add(curso);
                cursosPorId.put(curso.getId(), curso);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar alumnos y cursos: " + ex.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents(){
        setLayout(new BorderLayout());
        // Panel para registro de curso
        JPanel PanelRegistro = new JPanel();
        PanelRegistro.setLayout(new GridLayout(0,2,10,10));
        PanelRegistro.setBackground(Color.LIGHT_GRAY);

        // labels


        JLabel labelIdAlumno = new JLabel("Alumno");
        labelIdAlumno.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelIdCurso = new JLabel("Curso");
        labelIdCurso.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelFechaInscripcion = new JLabel("Fecha Inscripcion (dd/MM/aaaa o aaaa-MM-dd)");
        labelFechaInscripcion.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelEstado = new JLabel("Estado");
        labelEstado.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelIdInscripcion = new JLabel("ID de la inscripción:");
        JLabel idInsccripcionSeleccionada = new JLabel(""); // Inscripción seleccionado para modificar
        labelIdInscripcion.setVisible(false);
        idInsccripcionSeleccionada.setVisible(false);

        JLabel labelnuevoEstado=new JLabel("Nuevo estado");
        labelnuevoEstado.setFont(new Font("Arial", Font.BOLD, 14));
        labelnuevoEstado.setVisible(false);
        labelNotaExamen = new JLabel("Nota del examen (opcional, 1 a 10)");
        labelNotaExamen.setFont(new Font("Arial", Font.BOLD, 14));
        labelNotaExamen.setVisible(false);
        JLabel labelInscripcionAEliminar=new JLabel("Inscripción a eliminar");
        labelInscripcionAEliminar.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelCursoABuscar=new JLabel("Curso a buscar");
        labelCursoABuscar.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelAlumnoABuscar=new JLabel("Alumno a buscar");
        labelAlumnoABuscar.setFont(new Font("Arial", Font.BOLD, 14));
        JComboBox<String> comboBuscar = new JComboBox<>();
        comboBuscar.addItem("Inscripciones por Alumno");
        comboBuscar.addItem("Inscripciones por Curso");
        comboBuscar.addItem("Cursos por Alumno");
        comboBuscar.addItem("Alumnos por curso");



        IdTxt=new JTextField(10);
        IdAlumnoTxt = new JComboBox<>(alumnosDisponibles.toArray(new Alumnos[0]));
        IdCursoTxt = new JComboBox<>(cursosDisponibles.toArray(new Cursos[0]));
        IdAlumnoTxt.setSelectedIndex(-1);
        IdCursoTxt.setSelectedIndex(-1);
        configurarRenderizadores();
        FechaInscripcionTxt=new JTextField(10);
        NotaExamenTxt = new JTextField(10);
        NotaExamenTxt.setVisible(false);
        EstadoCombo = new JComboBox<>(EstadoInscripcion.values());
        EstadoCombo.setSelectedIndex(-1);
        NuevoEstadoCombo = new JComboBox<>(EstadoInscripcion.values());
        NuevoEstadoCombo.setSelectedIndex(-1);
        InscripcionAEliminarTxt=new JTextField(10);
        CursoABuscarCombo = new JComboBox<>(cursosDisponibles.toArray(new Cursos[0]));
        CursoABuscarCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Cursos) {
                    setText(((Cursos) value).getNombre_curso());
                }
                return this;
            }
        });
        CursoABuscarCombo.setSelectedIndex(-1);
        AlumnoABuscarCombo = new JComboBox<>(alumnosDisponibles.toArray(new Alumnos[0]));
        AlumnoABuscarCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Alumnos) {
                    setText(formatoAlumnoBusqueda((Alumnos) value));
                }
                return this;
            }
        });
        AlumnoABuscarCombo.setSelectedIndex(-1);
        comboBuscar.setSelectedIndex(-1);
        NuevoEstadoCombo.setVisible(false);
        CursoABuscarCombo.setVisible(false);
        labelCursoABuscar.setVisible(false);
        AlumnoABuscarCombo.setVisible(false);
        labelAlumnoABuscar.setVisible(false);



        // botones
        JButton botonRegistroInscripcion=new JButton("Registrar Inscripcion");
        botonRegistroInscripcion.setFont(new Font("Arial", Font.BOLD, 14));
        botonRegistroInscripcion.setBackground(new Color(51, 153, 255));
        botonRegistroInscripcion.setForeground(Color.WHITE);
        botonRegistroInscripcion.setFocusPainted(false);
        botonRegistroInscripcion.setBorderPainted(false);
        botonRegistroInscripcion.setPreferredSize(new Dimension(120,35));

        JButton botonModificarInscripcion=new JButton("Modificar Inscripcion");
        botonModificarInscripcion.setFont(new Font("Arial", Font.BOLD, 14));
        botonModificarInscripcion.setBackground(new Color(51, 153, 255));
        botonModificarInscripcion.setForeground(Color.WHITE);
        botonModificarInscripcion.setFocusPainted(false);
        botonModificarInscripcion.setBorderPainted(false);
        botonModificarInscripcion.setPreferredSize(new Dimension(120,35));

        JButton botonEliminarInscripcion=new JButton("Eliminar Inscripcion");
        botonEliminarInscripcion.setFont(new Font("Arial", Font.BOLD, 14));
        botonEliminarInscripcion.setBackground(new Color(51, 153, 255));
        botonEliminarInscripcion.setForeground(Color.WHITE);
        botonEliminarInscripcion.setFocusPainted(false);
        botonEliminarInscripcion.setBorderPainted(false);
        botonEliminarInscripcion.setPreferredSize(new Dimension(120,35));

        JButton botonBuscarInscripcion=new JButton("Buscar Inscripcion");
        botonBuscarInscripcion.setFont(new Font("Arial", Font.BOLD, 14));
        botonBuscarInscripcion.setBackground(new Color(51, 153, 255));
        botonBuscarInscripcion.setForeground(Color.WHITE);
        botonBuscarInscripcion.setFocusPainted(false);
        botonBuscarInscripcion.setBorderPainted(false);
        botonBuscarInscripcion.setPreferredSize(new Dimension(120,35));


        PanelRegistro.add(labelIdAlumno);
        PanelRegistro.add(IdAlumnoTxt);
        PanelRegistro.add(labelIdCurso);
        PanelRegistro.add(IdCursoTxt);
        PanelRegistro.add(labelFechaInscripcion);
        PanelRegistro.add(FechaInscripcionTxt);
        PanelRegistro.add(labelEstado);
        PanelRegistro.add(EstadoCombo);
        PanelRegistro.add(labelnuevoEstado);
        PanelRegistro.add(NuevoEstadoCombo);
        PanelRegistro.add(labelNotaExamen);
        PanelRegistro.add(NotaExamenTxt);
        PanelRegistro.add(new JLabel("Buscar por"));
        PanelRegistro.add(comboBuscar);
        PanelRegistro.add(labelCursoABuscar);
        PanelRegistro.add(CursoABuscarCombo);
        PanelRegistro.add(labelAlumnoABuscar);
        PanelRegistro.add(AlumnoABuscarCombo);
        PanelRegistro.add(botonRegistroInscripcion);
        PanelRegistro.add(botonModificarInscripcion);
        PanelRegistro.add(botonEliminarInscripcion);
        PanelRegistro.add(botonBuscarInscripcion);

        // Panel para la tabla
        JPanel PanelTabla = new JPanel(new BorderLayout());
        PanelTabla.setBorder(BorderFactory.createTitledBorder("Lista de Inscripciones"));
        PanelTabla.setBackground(Color.LIGHT_GRAY);


        ModeloInscripcion = new DefaultTableModel(new String[]{"id", "id_Alumno", "id_curso", "fecha_inscripcion", "estado"}, 0);
        TablaInscripciones= new JTable(ModeloInscripcion);
        JScrollPane scrollTabla = new JScrollPane(TablaInscripciones);
        PanelTabla.add(scrollTabla, BorderLayout.CENTER);

        add(PanelRegistro, BorderLayout.NORTH);
        add(PanelTabla, BorderLayout.CENTER);

        // Estilos de texto
        IdTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        FechaInscripcionTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        EstadoCombo.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        NuevoEstadoCombo.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        InscripcionAEliminarTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        CursoABuscarCombo.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        comboBuscar.addActionListener(e -> {
            String opcion = (String) comboBuscar.getSelectedItem();
            boolean buscarPorAlumno = Objects.equals(opcion, "Inscripciones por Alumno")
                    || Objects.equals(opcion, "Cursos por Alumno");
            boolean buscarPorCurso = Objects.equals(opcion, "Inscripciones por Curso")
                    || Objects.equals(opcion, "Alumnos por curso");
            labelAlumnoABuscar.setVisible(buscarPorAlumno);
            AlumnoABuscarCombo.setVisible(buscarPorAlumno);
            labelCursoABuscar.setVisible(buscarPorCurso);
            CursoABuscarCombo.setVisible(buscarPorCurso);
            PanelRegistro.revalidate();
            PanelRegistro.repaint();
        });
        botonRegistroInscripcion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Alumnos alumnoSeleccionado = (Alumnos) IdAlumnoTxt.getSelectedItem();
                Cursos cursoSeleccionado = (Cursos) IdCursoTxt.getSelectedItem();
                try {
                    IS.insertarInscripciones(
                            alumnoSeleccionado == null ? null : alumnoSeleccionado.getId(),
                            cursoSeleccionado == null ? null : cursoSeleccionado.getId(),
                            FechaInscripcionTxt.getText().trim(),
                            estadoSeleccionado(EstadoCombo));
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroInscripciones.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroInscripciones.this,
                            "No se pudo registrar la inscripción: " + ex.getMessage(),
                            "Error de base de datos",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroInscripciones.this,
                            "No se pudo registrar la inscripción: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                JOptionPane.showMessageDialog(
                        RegistroInscripciones.this,
                        "Inscripción registrada con éxito");

                ListarInscripciones();
                limpiarDatosInscripcion();

            }});
        TablaInscripciones.getSelectionModel().addListSelectionListener(e ->{
            if (!e.getValueIsAdjusting()) {
                int FilaSeleccionada=TablaInscripciones.getSelectedRow();
                if (FilaSeleccionada != -1 ){
                    FilaSeleccionada = TablaInscripciones.convertRowIndexToModel(FilaSeleccionada);
                    String idInscripcionSeleccionada =
                            String.valueOf(ModeloInscripcion.getValueAt(FilaSeleccionada, 0));
                    idInsccripcionSeleccionada.setText(idInscripcionSeleccionada);
                    InscripcionAEliminarTxt.setText(idInscripcionSeleccionada);
                    if (!idInscripcionSeleccionada.isBlank() && esVistaInscripciones()) {
                        inscripcion.setId(idInscripcionSeleccionada);
                        if (ModeloInscripcion.getColumnCount() > 4) {
                            NuevoEstadoCombo.setSelectedItem(EstadoInscripcion.desdeValor(
                                    String.valueOf(ModeloInscripcion.getValueAt(FilaSeleccionada, 4))));
                        }
                        if (ModeloInscripcion.getColumnCount() > 5) {
                            Object nota = ModeloInscripcion.getValueAt(FilaSeleccionada, 5);
                            NotaExamenTxt.setText(nota == null ? "" : nota.toString());
                        }
                        idInsccripcionSeleccionada.setVisible(true);
                        labelIdInscripcion.setVisible(true);
                        labelnuevoEstado.setVisible(true);
                        NuevoEstadoCombo.setVisible(true);
                        labelNotaExamen.setVisible(true);
                        NotaExamenTxt.setVisible(true);
                        PanelRegistro.revalidate();
                        PanelRegistro.repaint();

                    } else {
                        InscripcionAEliminarTxt.setText("");
                        inscripcion.setId("");
                        labelIdInscripcion.setVisible(false);
                        idInsccripcionSeleccionada.setVisible(false);
                        labelnuevoEstado.setVisible(false);
                        NuevoEstadoCombo.setVisible(false);
                        labelNotaExamen.setVisible(false);
                        NotaExamenTxt.setVisible(false);
                    }
                } else {
                    InscripcionAEliminarTxt.setText("");
                    idInsccripcionSeleccionada.setText("");
                    inscripcion.setId("");
                }
            }
        });
        botonModificarInscripcion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int fila=TablaInscripciones.getSelectedRow();
                if (fila == -1 || !esVistaInscripciones()) {
                    JOptionPane.showMessageDialog(
                            RegistroInscripciones.this, "Seleccione una inscripción de la tabla.");
                    return;
                }
                inscripcion.setEstado(estadoSeleccionado(NuevoEstadoCombo));
                try {
                    IS.editarInscripcion(inscripcion, NotaExamenTxt.getText());
                    JOptionPane.showMessageDialog(RegistroInscripciones.this, "Inscripción modificada con éxito");
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroInscripciones.this, ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroInscripciones.this,
                            "No se pudo modificar la inscripción: " + ex.getMessage(),
                            "Error de base de datos",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(
                            RegistroInscripciones.this,
                            "No se pudo modificar la inscripción: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                ListarInscripciones();
                limpiarDatosInscripcion();

                labelIdInscripcion.setVisible(false);
                idInsccripcionSeleccionada.setVisible(false);
            }
        });

        botonEliminarInscripcion.addActionListener(event -> {
            String idInscripcion = InscripcionAEliminarTxt.getText().trim();
            try {
                IS.EliminarInscripcion(idInscripcion);
                JOptionPane.showMessageDialog(
                        RegistroInscripciones.this, "Inscripción eliminada con éxito");
                ListarInscripciones();
                TablaInscripciones.clearSelection();
                InscripcionAEliminarTxt.setText("");
                idInsccripcionSeleccionada.setText("");
                inscripcion.setId("");
                labelIdInscripcion.setVisible(false);
                idInsccripcionSeleccionada.setVisible(false);
                labelnuevoEstado.setVisible(false);
                NuevoEstadoCombo.setVisible(false);
                limpiarDatosInscripcion();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        RegistroInscripciones.this, ex.getMessage(), "No se pudo eliminar",
                        JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        RegistroInscripciones.this,
                        "No se pudo eliminar la inscripción: " + ex.getMessage(),
                        "Error de base de datos",
                        JOptionPane.ERROR_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        RegistroInscripciones.this,
                        "No se pudo eliminar la inscripción: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
      botonBuscarInscripcion.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String opcion = String.valueOf(comboBuscar.getSelectedItem());
                if (Objects.equals(opcion, "Inscripciones por Curso")) {
                    Cursos curso = (Cursos) CursoABuscarCombo.getSelectedItem();
                    cargarTabla(IS.BuscarInscripcionesPorCurso(curso == null ? null : curso.getId()));
                } else if (Objects.equals(opcion, "Inscripciones por Alumno")) {
                    Alumnos alumno = (Alumnos) AlumnoABuscarCombo.getSelectedItem();
                    cargarTabla(IS.BuscarInscripcionesPorAlumno(alumno == null ? null : alumno.getId()));
                } else if (Objects.equals(opcion, "Alumnos por curso")) {
                    Cursos curso = (Cursos) CursoABuscarCombo.getSelectedItem();
                    cargarTablaAlumnos(IS.BuscarAlumnosPorCurso(curso == null ? null : curso.getId()));
                } else {
                    Alumnos alumno = (Alumnos) AlumnoABuscarCombo.getSelectedItem();
                    cargarTablaCursos(IS.BuscarCursosPorAlumno(alumno == null ? null : alumno.getId()));
                }
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        RegistroInscripciones.this,
                        "No se pudo completar la búsqueda: " + ex.getMessage(),
                        "Error de base de datos",
                        JOptionPane.ERROR_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        RegistroInscripciones.this,
                        "No se pudo completar la búsqueda: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
      });
    }

    private void configurarRenderizadores() {
        IdAlumnoTxt.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Alumnos) {
                    Alumnos alumno = (Alumnos) value;
                    setText(formatoAlumno(alumno));
                }
                return this;
            }
        });
        IdCursoTxt.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Cursos) {
                    Cursos curso = (Cursos) value;
                    setText(formatoCurso(curso));
                }
                return this;
            }
        });
    }

    private String formatoAlumno(Alumnos alumno) {
        return alumno.getNombre() + " " + alumno.getApellido() + " (ID: " + alumno.getId() + ")";
    }

    private String formatoAlumnoBusqueda(Alumnos alumno) {
        String nombreCompleto = alumno.getNombre() + " " + alumno.getApellido();
        long coincidencias = alumnosDisponibles.stream()
                .filter(otro -> nombreCompleto.equalsIgnoreCase(otro.getNombre() + " " + otro.getApellido()))
                .count();
        return coincidencias > 1 ? nombreCompleto + " (ID: " + alumno.getId() + ")" : nombreCompleto;
    }

    private String formatoCurso(Cursos curso) {
        return curso.getNombre_curso() + " - " + curso.getNivel() + " (ID: " + curso.getId() + ")";
    }

        private void ListarInscripciones()  {
            List<Inscripciones>ListaInscripciones= null;
            try {
                ListaInscripciones = IS.ListarInscripciones();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "No se pudieron cargar las inscripciones: " + ex.getMessage(),
                        "Error de base de datos",
                        JOptionPane.ERROR_MESSAGE);
                return;
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "No se pudieron cargar las inscripciones: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            cargarTabla(ListaInscripciones);
        }
private void cargarTabla(List<Inscripciones> lista) {
    ModeloInscripcion.setColumnIdentifiers(
            new String[]{"ID inscripción", "Alumno", "Curso", "Fecha inscripción",
                    "Estado administrativo", "Nota examen", "Estado académico"});
    ModeloInscripcion.setRowCount(0);

    for (Inscripciones i : lista) {
        ModeloInscripcion.addRow(new Object[]{
                i.getId(),
                nombreAlumno(i.getId_Alumno()),
                nombreCurso(i.getId_Curso()),
                i.getFechaInscripcion(),
                i.getEstado(),
                i.getNotaExamen(),
                InscripcionService.determinarEstadoAcademico(i.getNotaExamen())
        });
    }
}

    private String nombreAlumno(String idAlumno) {
        Alumnos alumno = alumnosPorId.get(idAlumno);
        return alumno == null ? "Alumno no encontrado" : alumno.getNombre() + " " + alumno.getApellido();
    }

    private String nombreCurso(String idCurso) {
        Cursos curso = cursosPorId.get(idCurso);
        return curso == null ? "Curso no encontrado" : curso.getNombre_curso();
    }

    private String estadoSeleccionado(JComboBox<EstadoInscripcion> combo) {
        EstadoInscripcion estado = (EstadoInscripcion) combo.getSelectedItem();
        return estado == null ? null : estado.getValor();
    }

    private void cargarTablaAlumnos(List<ResultadoAcademico> alumnos) {
        ModeloInscripcion.setColumnIdentifiers(
                new String[]{"ID", "Nombre", "Apellido", "Correo", "Nota examen", "Estado académico"}
        );

        ModeloInscripcion.setRowCount(0);

        for (ResultadoAcademico a : alumnos) {
            ModeloInscripcion.addRow(new Object[]{
                    a.getIdAlumno(),
                    a.getNombreAlumno(),
                    a.getApellidoAlumno(),
                    a.getCorreoAlumno(),
                    a.getNotaExamen(),
                    a.getEstadoAcademico()
            });
        }
    }
    private void cargarTablaCursos(List<ResultadoAcademico> cursos) {
        ModeloInscripcion.setColumnIdentifiers(
                new String[]{"ID", "Curso", "Nivel", "Cupo máximo", "Nota examen", "Estado académico"}
        );

        ModeloInscripcion.setRowCount(0);

        for (ResultadoAcademico c : cursos) {
            ModeloInscripcion.addRow(new Object[]{
                    c.getIdCurso(),
                    c.getNombreCurso(),
                    c.getNivel(),
                    c.getCupoMaximo(),
                    c.getNotaExamen(),
                    c.getEstadoAcademico()
            });
        }
    }

    private boolean esVistaInscripciones() {
        return ModeloInscripcion.getColumnCount() > 0
                && "ID inscripción".equals(ModeloInscripcion.getColumnName(0));
    }

        private void limpiarDatosInscripcion(){
            IdAlumnoTxt.setSelectedIndex(-1);
            IdCursoTxt.setSelectedIndex(-1);
            FechaInscripcionTxt.setText("");
            EstadoCombo.setSelectedIndex(-1);
            NuevoEstadoCombo.setSelectedIndex(-1);
            NotaExamenTxt.setText("");

            IdAlumnoTxt.setEnabled(true);
            IdCursoTxt.setEnabled(true);
            FechaInscripcionTxt.setEnabled(true);
            EstadoCombo.setEnabled(true);

            NuevoEstadoCombo.setVisible(false);
            labelNotaExamen.setVisible(false);
            NotaExamenTxt.setVisible(false);
        }




        public static void main(String[] args) {
            SwingUtilities.invokeLater(() ->
                    new RegistroInscripciones().setVisible(true));
        }
      };
