package org.example.View;

import org.example.DTO.Alumnos;
import org.example.DTO.Asistencias;
import org.example.DTO.Cursos;
import org.example.DTO.PorcentajeAsistenciaAlumno;
import org.example.Enums.EstadoAsistencia;
import org.example.Services.AlumnoService;
import org.example.Services.AsistenciaService;
import org.example.Services.CursoService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class RegistroAsistencias extends JFrame {
    private final AsistenciaService asistenciaService = new AsistenciaService();
    private final AlumnoService alumnoService = new AlumnoService();
    private final CursoService cursoService = new CursoService();
    private final DefaultTableModel modeloAsistencias = new DefaultTableModel(
            new String[]{"ID", "Alumno", "Curso", "Fecha", "Estado", "Alumno ID", "Curso ID"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<Alumnos> alumnos = new ArrayList<>();
    private final List<Cursos> cursos = new ArrayList<>();

    private JTextField idTxt;
    private JTextField fechaTxt;
    private JTextField asistenciaABuscarTxt;
    private JTextField fechaFiltroTxt;
    private JComboBox<Alumnos> alumnoCombo;
    private JComboBox<Cursos> cursoCombo;
    private JComboBox<EstadoAsistencia> estadoCombo;
    private JComboBox<Alumnos> alumnoFiltroCombo;
    private JComboBox<Cursos> cursoFiltroCombo;
    private JComboBox<Cursos> cursoReporteCombo;
    private JTable tablaAsistencias;

    public RegistroAsistencias() {
        setTitle("Registro de Asistencias");
        setSize(1100, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        cargarAlumnosYCursos();
        initComponents();
        MenuNavigation.instalarVolverAlMenu(this);
        listarAsistencias();
    }

    private void cargarAlumnosYCursos() {
        try {
            alumnos.addAll(alumnoService.listarAlumnos());
            cursos.addAll(cursoService.listarCursos());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar alumnos y cursos: " + ex.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        JPanel panelRegistro = new JPanel(new GridLayout(0, 2, 10, 8));
        panelRegistro.setBackground(Color.LIGHT_GRAY);
        panelRegistro.setBorder(BorderFactory.createTitledBorder("Datos de la asistencia"));

        idTxt = new JTextField(10);
        idTxt.setEditable(false);
        asistenciaABuscarTxt = new JTextField(10);
        fechaTxt = new JTextField(10);
        fechaTxt.setToolTipText("Formato: YYYY-MM-DD");
        alumnoCombo = new JComboBox<>(alumnos.toArray(new Alumnos[0]));
        cursoCombo = new JComboBox<>(cursos.toArray(new Cursos[0]));
        estadoCombo = new JComboBox<>(EstadoAsistencia.values());
        configurarRenderizadores(alumnoCombo, cursoCombo);
        alumnoCombo.setSelectedIndex(-1);
        cursoCombo.setSelectedIndex(-1);
        estadoCombo.setSelectedIndex(-1);

        agregarCampo(panelRegistro, "ID de asistencia:", idTxt);
        agregarCampo(panelRegistro, "Alumno:", alumnoCombo);
        agregarCampo(panelRegistro, "Curso:", cursoCombo);
        agregarCampo(panelRegistro, "Fecha (YYYY-MM-DD):", fechaTxt);
        agregarCampo(panelRegistro, "Estado:", estadoCombo);
        agregarCampo(panelRegistro, "ID a buscar:", asistenciaABuscarTxt);

        JButton botonRegistrar = crearBoton("Registrar asistencia");
        JButton botonModificar = crearBoton("Modificar asistencia");
        JButton botonBuscarId = crearBoton("Buscar por ID");
        JButton botonEliminar = crearBoton("Eliminar asistencia");
        JButton botonLimpiar = crearBoton("Limpiar formulario");
        panelRegistro.add(botonRegistrar);
        panelRegistro.add(botonModificar);
        panelRegistro.add(botonBuscarId);
        panelRegistro.add(botonEliminar);
        panelRegistro.add(botonLimpiar);
        panelRegistro.add(new JLabel());

        JPanel panelFiltros = new JPanel(new GridLayout(0, 2, 10, 8));
        panelFiltros.setBackground(Color.LIGHT_GRAY);
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Búsqueda y porcentaje de asistencia"));
        alumnoFiltroCombo = new JComboBox<>(alumnos.toArray(new Alumnos[0]));
        cursoFiltroCombo = new JComboBox<>(cursos.toArray(new Cursos[0]));
        fechaFiltroTxt = new JTextField(10);
        configurarRenderizadores(alumnoFiltroCombo, cursoFiltroCombo);
        alumnoFiltroCombo.setSelectedIndex(-1);
        cursoFiltroCombo.setSelectedIndex(-1);
        JLabel porcentajeLabel = new JLabel("Porcentaje: —");
        porcentajeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JButton botonFiltrar = crearBoton("Filtrar asistencias");
        JButton botonMostrarTodas = crearBoton("Mostrar todas");
        JButton botonCalcularPorcentaje = crearBoton("Calcular porcentaje");
        JButton botonReporteCurso = crearBoton("Porcentaje por curso");
        JButton botonNormalizarEstados = crearBoton("Actualizar estados antiguos");
        cursoReporteCombo = new JComboBox<>(cursos.toArray(new Cursos[0]));
        configurarRenderizadores(alumnoFiltroCombo, cursoReporteCombo);
        cursoReporteCombo.setSelectedIndex(-1);
        agregarCampo(panelFiltros, "Alumno (opcional):", alumnoFiltroCombo);
        agregarCampo(panelFiltros, "Curso (opcional):", cursoFiltroCombo);
        agregarCampo(panelFiltros, "Fecha (opcional, YYYY-MM-DD):", fechaFiltroTxt);
        panelFiltros.add(botonFiltrar);
        panelFiltros.add(botonMostrarTodas);
        panelFiltros.add(botonCalcularPorcentaje);
        panelFiltros.add(porcentajeLabel);
        agregarCampo(panelFiltros, "Curso para reporte anual:", cursoReporteCombo);
        panelFiltros.add(botonReporteCurso);
        panelFiltros.add(botonNormalizarEstados);
        panelFiltros.add(new JLabel());

        panelSuperior.add(panelRegistro, BorderLayout.NORTH);
        panelSuperior.add(panelFiltros, BorderLayout.CENTER);

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(BorderFactory.createTitledBorder("Lista de asistencias"));
        tablaAsistencias = new JTable(modeloAsistencias);
        tablaAsistencias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaAsistencias.setFillsViewportHeight(true);
        tablaAsistencias.setAutoCreateRowSorter(true);
        ocultarColumna("Alumno ID");
        ocultarColumna("Curso ID");
        panelTabla.add(new JScrollPane(tablaAsistencias), BorderLayout.CENTER);

        add(panelSuperior, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);

        tablaAsistencias.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && tablaAsistencias.getSelectedRow() >= 0) {
                int row = tablaAsistencias.convertRowIndexToModel(tablaAsistencias.getSelectedRow());
                Asistencias asistencia = asistenciaEnFila(row);
                mostrarEnFormulario(asistencia);
            }
        });

        botonRegistrar.addActionListener(event -> ejecutarAccion(
                "No se pudo registrar la asistencia",
                () -> {
                    asistenciaService.CrearAsistencia(crearAsistenciaDesdeFormulario());
                    JOptionPane.showMessageDialog(this, "Asistencia registrada con éxito.");
                    listarAsistencias();
                    limpiarFormulario();
                }));

        botonModificar.addActionListener(event -> ejecutarAccion(
                "No se pudo modificar la asistencia",
                () -> {
                    if (idTxt.getText().isBlank()) {
                        throw new IllegalArgumentException("Seleccione o busque una asistencia para modificar.");
                    }
                    asistenciaService.editarAsistencia(crearAsistenciaDesdeFormulario());
                    JOptionPane.showMessageDialog(this, "Asistencia modificada con éxito.");
                    listarAsistencias();
                    limpiarFormulario();
                }));

        botonBuscarId.addActionListener(event -> ejecutarAccion(
                "No se pudo buscar la asistencia",
                () -> {
                    Asistencias asistencia = asistenciaService.BuscarAsistenciaPorId(
                            asistenciaABuscarTxt.getText().trim());
                    tablaAsistencias.clearSelection();
                    cargarTabla(Collections.singletonList(asistencia));
                }));

        botonEliminar.addActionListener(event -> ejecutarAccion(
                "No se pudo eliminar la asistencia",
                () -> {
                    if (idTxt.getText().isBlank()) {
                        throw new IllegalArgumentException("Seleccione o busque una asistencia para eliminar.");
                    }
                    int confirmacion = JOptionPane.showConfirmDialog(
                            this,
                            "¿Desea eliminar la asistencia seleccionada?",
                            "Confirmar eliminación",
                            JOptionPane.YES_NO_OPTION);
                    if (confirmacion != JOptionPane.YES_OPTION) {
                        return;
                    }
                    asistenciaService.eliminarAsistencia(idTxt.getText().trim());
                    JOptionPane.showMessageDialog(this, "Asistencia eliminada.");
                    listarAsistencias();
                    limpiarFormulario();
                }));

        botonFiltrar.addActionListener(event -> ejecutarAccion(
                "No se pudieron filtrar las asistencias",
                () -> cargarTabla(asistenciaService.buscarAsistencias(
                        idDe(alumnoFiltroCombo.getSelectedItem()),
                        idDe(cursoFiltroCombo.getSelectedItem()),
                        fechaFiltroTxt.getText().trim()))));

        botonMostrarTodas.addActionListener(event -> {
            limpiarFiltros();
            listarAsistencias();
            porcentajeLabel.setText("Porcentaje: —");
        });

        botonCalcularPorcentaje.addActionListener(event -> ejecutarAccion(
                "No se pudo calcular el porcentaje",
                () -> {
                    String idAlumno = idDe(alumnoFiltroCombo.getSelectedItem());
                    String idCurso = idDe(cursoFiltroCombo.getSelectedItem());
                    if (idAlumno == null || idCurso == null) {
                        throw new IllegalArgumentException(
                                "Seleccione alumno y curso para calcular el porcentaje.");
                    }
                    double porcentaje = asistenciaService.calcularPorcentajeAsistencia(idAlumno, idCurso);
                    porcentajeLabel.setText(String.format(Locale.ROOT, "Porcentaje: %.2f%%", porcentaje));
                }));

        botonReporteCurso.addActionListener(event -> ejecutarAccion(
                "No se pudo generar el reporte de asistencia",
                () -> mostrarReportePorCurso(idDe(cursoReporteCombo.getSelectedItem()))));

        botonNormalizarEstados.addActionListener(event -> ejecutarAccion(
                "No se pudieron actualizar los estados antiguos",
                () -> {
                    int filasActualizadas = asistenciaService.normalizarEstadosAnteriores();
                    listarAsistencias();
                    JOptionPane.showMessageDialog(
                            this,
                            "Se actualizaron " + filasActualizadas + " estados antiguos.");
                }));
    }

    private Asistencias crearAsistenciaDesdeFormulario() {
        Alumnos alumno = (Alumnos) alumnoCombo.getSelectedItem();
        Cursos curso = (Cursos) cursoCombo.getSelectedItem();
        EstadoAsistencia estado = (EstadoAsistencia) estadoCombo.getSelectedItem();
        Asistencias asistencia = new Asistencias();
        asistencia.setId(idTxt.getText().trim());
        asistencia.setIdAlumno(alumno == null ? null : alumno.getId());
        asistencia.setIdCurso(curso == null ? null : curso.getId());
        asistencia.setFecha(parseFecha(fechaTxt.getText()));
        asistencia.setEstado(estado == null ? null : estado.getValor());
        return asistencia;
    }

    private LocalDate parseFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            throw new IllegalArgumentException("La fecha de asistencia es obligatoria.");
        }
        try {
            return LocalDate.parse(fecha.trim());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("La fecha debe tener el formato YYYY-MM-DD.", ex);
        }
    }

    private Asistencias asistenciaEnFila(int row) {
        Asistencias asistencia = new Asistencias();
        asistencia.setId(String.valueOf(modeloAsistencias.getValueAt(row, 0)));
        asistencia.setIdAlumno(String.valueOf(modeloAsistencias.getValueAt(row, 5)));
        asistencia.setIdCurso(String.valueOf(modeloAsistencias.getValueAt(row, 6)));
        asistencia.setFecha(LocalDate.parse(String.valueOf(modeloAsistencias.getValueAt(row, 3))));
        asistencia.setEstado(String.valueOf(modeloAsistencias.getValueAt(row, 4)));
        return asistencia;
    }

    private void ocultarColumna(String nombre) {
        for (int i = 0; i < tablaAsistencias.getColumnModel().getColumnCount(); i++) {
            if (tablaAsistencias.getColumnModel().getColumn(i).getHeaderValue().equals(nombre)) {
                tablaAsistencias.removeColumn(tablaAsistencias.getColumnModel().getColumn(i));
                return;
            }
        }
    }

    private void mostrarEnFormulario(Asistencias asistencia) {
        idTxt.setText(asistencia.getId());
        asistenciaABuscarTxt.setText(asistencia.getId());
        seleccionarAlumno(alumnoCombo, asistencia.getIdAlumno());
        seleccionarCurso(cursoCombo, asistencia.getIdCurso());
        fechaTxt.setText(String.valueOf(asistencia.getFecha()));
        estadoCombo.setSelectedItem(EstadoAsistencia.desdeValor(asistencia.getEstado()));
    }

    private void seleccionarAlumno(JComboBox<Alumnos> combo, String id) {
        combo.setSelectedIndex(-1);
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId().equals(id)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarCurso(JComboBox<Cursos> combo, String id) {
        combo.setSelectedIndex(-1);
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId().equals(id)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void configurarRenderizadores(JComboBox<Alumnos> comboAlumno, JComboBox<Cursos> comboCurso) {
        comboAlumno.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Alumnos) {
                    Alumnos alumno = (Alumnos) value;
                    setText(alumno.getNombre() + " " + alumno.getApellido() + " (ID: " + alumno.getId() + ")");
                }
                return this;
            }
        });
        comboCurso.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Cursos) {
                    Cursos curso = (Cursos) value;
                    setText(curso.getNombre_curso() + " - " + curso.getNivel() + " (ID: " + curso.getId() + ")");
                }
                return this;
            }
        });
    }

    private String idDe(Object seleccion) {
        if (seleccion instanceof Alumnos) {
            return ((Alumnos) seleccion).getId();
        }
        if (seleccion instanceof Cursos) {
            return ((Cursos) seleccion).getId();
        }
        return null;
    }

    private void agregarCampo(JPanel panel, String etiqueta, JComponent componente) {
        JLabel label = new JLabel(etiqueta);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(label);
        panel.add(componente);
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 13));
        boton.setBackground(new Color(51, 153, 255));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        return boton;
    }

    private void ejecutarAccion(String mensajeError, AccionAsistencia accion) {
        try {
            accion.ejecutar();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this, mensajeError + ": " + ex.getMessage(), "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, mensajeError + ": " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarAsistencias() {
        try {
            cargarTabla(asistenciaService.ListarAsistencias());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar las asistencias: " + ex.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarTabla(List<Asistencias> asistencias) {
        modeloAsistencias.setRowCount(0);
        for (Asistencias asistencia : asistencias) {
            String nombreAlumno = alumnos.stream()
                    .filter(alumno -> alumno.getId().equals(asistencia.getIdAlumno()))
                    .map(alumno -> alumno.getNombre() + " " + alumno.getApellido())
                    .findFirst()
                    .orElse("Alumno no encontrado (ID: " + asistencia.getIdAlumno() + ")");
            String nombreCurso = cursos.stream()
                    .filter(curso -> curso.getId().equals(asistencia.getIdCurso()))
                    .map(Cursos::getNombre_curso)
                    .findFirst()
                    .orElse("Curso no encontrado (ID: " + asistencia.getIdCurso() + ")");
            modeloAsistencias.addRow(new Object[]{
                    asistencia.getId(),
                    nombreAlumno,
                    nombreCurso,
                    asistencia.getFecha(),
                    asistencia.getEstado(),
                    asistencia.getIdAlumno(),
                    asistencia.getIdCurso()
            });
        }
    }

    private void mostrarReportePorCurso(String idCurso) throws SQLException {
        if (idCurso == null) {
            throw new IllegalArgumentException("Seleccione un curso para generar el reporte.");
        }
        int anio = Year.now().getValue();
        List<PorcentajeAsistenciaAlumno> reporte =
                asistenciaService.reportePorcentajeAsistenciaCurso(idCurso, anio);
        if (reporte.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "El curso no tiene alumnos con inscripción pendiente o activa en el ciclo lectivo actual.",
                    "Reporte de asistencia",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DefaultTableModel modeloReporte = new DefaultTableModel(
                new String[]{"ID alumno", "Alumno", "Asistencias registradas", "Presentes", "Porcentaje"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (PorcentajeAsistenciaAlumno alumno : reporte) {
            modeloReporte.addRow(new Object[]{
                    alumno.getIdAlumno(),
                    alumno.getNombre() + " " + alumno.getApellido(),
                    alumno.getTotalAsistencias(),
                    alumno.getAsistenciasPresentes(),
                    String.format(Locale.ROOT, "%.2f%%", alumno.getPorcentajeAsistencia())
            });
        }
        JTable tablaReporte = new JTable(modeloReporte);
        tablaReporte.setFillsViewportHeight(true);
        tablaReporte.setAutoCreateRowSorter(true);
        JScrollPane scrollPane = new JScrollPane(tablaReporte);
        scrollPane.setPreferredSize(new Dimension(700, 300));
        Cursos curso = (Cursos) cursoReporteCombo.getSelectedItem();
        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Asistencia por alumno - " + curso.getNombre_curso() + " - Ciclo lectivo " + anio,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void limpiarFiltros() {
        alumnoFiltroCombo.setSelectedIndex(-1);
        cursoFiltroCombo.setSelectedIndex(-1);
        fechaFiltroTxt.setText("");
    }

    private void limpiarFormulario() {
        idTxt.setText("");
        asistenciaABuscarTxt.setText("");
        alumnoCombo.setSelectedIndex(-1);
        cursoCombo.setSelectedIndex(-1);
        fechaTxt.setText("");
        estadoCombo.setSelectedIndex(-1);
        tablaAsistencias.clearSelection();
    }

    @FunctionalInterface
    private interface AccionAsistencia {
        void ejecutar() throws SQLException;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegistroAsistencias().setVisible(true));
    }
}
