package presentacion.entrenamiento;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import excepciones.ClubException;
import modelo.academias.Disciplina;
import modelo.academias.Instalacion;
import modelo.deportes.Equipo;
import modelo.entrenamiento.Convocatoria;
import modelo.entrenamiento.EstadoAsistencia;
import modelo.entrenamiento.SesionEntrenamiento;
import modelo.usuarios.Socio;
import presentacion.ModeloTabla;
import presentacion.PFormulario;

/**
 * Sesiones del entrenador (arriba) y los convocados de la sesión seleccionada (abajo).
 * Los botones planean, finalizan y registran asistencia y evaluaciones.
 * Observa al gestor de entrenamiento: después de cada cambio se recargan las dos tablas.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PSesiones extends JPanel implements Observer, ActionListener, ListSelectionListener {

	private FEntrenamientos ventana;

	// Sesiones y convocatorias en el mismo orden de las filas de las tablas
	private List<SesionEntrenamiento> sesiones;
	private List<Convocatoria> convocatorias;
	private ModeloTabla modeloSesiones;
	private ModeloTabla modeloConvocados;
	private JTable tSesiones;
	private JTable tConvocados;

	private JButton bPlanear;
	private JButton bPlanearEquipo;
	private JButton bFinalizar;
	private JButton bAsistencia;
	private JButton bEvaluacion;

	public PSesiones(FEntrenamientos ventana) {
		this.ventana = ventana;
		this.sesiones = new ArrayList<SesionEntrenamiento>();
		this.convocatorias = new ArrayList<Convocatoria>();
		this.setLayout(new BorderLayout());

		// CENTER: las dos tablas, una encima de la otra
		JPanel pTablas = new JPanel(new GridLayout(2, 1, 0, 5));
		this.modeloSesiones = new ModeloTabla(
				new String[] { "Sesión", "Fecha", "Horario", "Tipo", "Instalación", "Convocados", "Estado" });
		this.tSesiones = new JTable(this.modeloSesiones);
		this.tSesiones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		this.tSesiones.getSelectionModel().addListSelectionListener(this);
		JScrollPane sSesiones = new JScrollPane(this.tSesiones);
		sSesiones.setBorder(BorderFactory.createTitledBorder("Mis sesiones"));
		pTablas.add(sSesiones);

		this.modeloConvocados = new ModeloTabla(new String[] { "Socio", "Id", "Asistencia", "Nota", "Comentario" });
		this.tConvocados = new JTable(this.modeloConvocados);
		this.tConvocados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JScrollPane sConvocados = new JScrollPane(this.tConvocados);
		sConvocados.setBorder(BorderFactory.createTitledBorder("Convocados de la sesión seleccionada"));
		pTablas.add(sConvocados);
		pTablas.setPreferredSize(new Dimension(820, 460));
		this.add(pTablas, BorderLayout.CENTER);

		// SOUTH: acciones
		JPanel pBotones = new JPanel();
		this.bPlanear = new JButton("Planear sesión individual o grupal");
		this.bPlanearEquipo = new JButton("Planear sesión de equipo");
		this.bFinalizar = new JButton("Finalizar sesión");
		this.bAsistencia = new JButton("Registrar asistencia");
		this.bEvaluacion = new JButton("Registrar evaluación");
		JButton[] botones = { this.bPlanear, this.bPlanearEquipo, this.bFinalizar, this.bAsistencia, this.bEvaluacion };
		for (JButton boton : botones) {
			boton.addActionListener(this);
			pBotones.add(boton);
		}
		this.add(pBotones, BorderLayout.SOUTH);

		this.actualizar();
	}

	/**
	 * Recarga las sesiones y conserva la seleccionada.
	 */
	public void actualizar() {
		SesionEntrenamiento seleccionada = this.getSesionSeleccionada();
		this.modeloSesiones.limpiar();
		this.sesiones.clear();
		try {
			this.sesiones.addAll(this.ventana.consultarMisSesiones());
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
		for (SesionEntrenamiento sesion : this.sesiones) {
			String tipo = "General";
			if (sesion.esDeEquipo()) {
				tipo = "Equipo " + sesion.getEquipo().getNombre();
			} else if (sesion.getDisciplina() != null) {
				tipo = sesion.getDisciplina().getNombre();
			}
			this.modeloSesiones.agregarFila(new Object[] { sesion.getId(), sesion.getFecha(),
					sesion.getHora() + " - " + sesion.getHoraFin(), tipo, sesion.getInstalacion().getNombre(),
					sesion.getConvocatorias().size(), sesion.estaFinalizada() ? "finalizada" : "planeada" });
		}
		// Conserva la seleccionada; si no había, selecciona la primera
		int fila = this.sesiones.indexOf(seleccionada);
		if (fila < 0 && !this.sesiones.isEmpty()) {
			fila = 0;
		}
		if (fila >= 0) {
			this.tSesiones.setRowSelectionInterval(fila, fila);
		}
		this.mostrarConvocados();
	}

	private void mostrarConvocados() {
		this.modeloConvocados.limpiar();
		this.convocatorias.clear();
		SesionEntrenamiento sesion = this.getSesionSeleccionada();
		if (sesion == null) {
			return;
		}
		for (Convocatoria convocatoria : sesion.getConvocatorias()) {
			this.convocatorias.add(convocatoria);
			boolean evaluada = convocatoria.tieneEvaluacion();
			this.modeloConvocados.agregarFila(new Object[] { convocatoria.getSocio().getNombreCompleto(),
					convocatoria.getSocio().getSocioID(), convocatoria.getAsistencia(),
					evaluada ? convocatoria.getEvaluacion().getNota() : "",
					evaluada ? convocatoria.getEvaluacion().getComentario() : "" });
		}
	}

	private SesionEntrenamiento getSesionSeleccionada() {
		int fila = this.tSesiones.getSelectedRow();
		if (fila < 0 || fila >= this.sesiones.size()) {
			return null;
		}
		return this.sesiones.get(fila);
	}

	private Convocatoria getConvocatoriaSeleccionada() {
		int fila = this.tConvocados.getSelectedRow();
		if (fila < 0) {
			return null;
		}
		return this.convocatorias.get(fila);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			if (e.getSource() == this.bPlanear) {
				this.planearSesion();
			} else if (e.getSource() == this.bPlanearEquipo) {
				this.planearSesionEquipo();
			} else {
				SesionEntrenamiento sesion = this.getSesionSeleccionada();
				if (sesion == null) {
					this.ventana.mostrarError(new Exception("Seleccione una sesión de la tabla"));
					return;
				}
				if (e.getSource() == this.bFinalizar) {
					this.ventana.finalizarSesion(sesion);
					this.ventana.mostrarMensaje("Sesión " + sesion.getId() + " finalizada");
				} else if (e.getSource() == this.bAsistencia) {
					this.registrarAsistencia(sesion);
				} else if (e.getSource() == this.bEvaluacion) {
					this.registrarEvaluacion(sesion);
				}
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	/**
	 * Primero se escoge la disciplina, porque de ella dependen las instalaciones y los socios que se pueden convocar.
	 */
	private void planearSesion() throws ClubException {
		Object elegida = JOptionPane.showInputDialog(this.ventana, "Disciplina de la sesión", "Planear sesión",
				JOptionPane.QUESTION_MESSAGE, null, this.ventana.getDisciplinas().toArray(), null);
		if (elegida == null) {
			return;
		}
		Disciplina disciplina = (Disciplina) elegida;

		JComboBox<Instalacion> cInstalacion = new JComboBox<Instalacion>();
		for (Instalacion instalacion : this.ventana.getInstalacionesDe(disciplina)) {
			cInstalacion.addItem(instalacion);
		}
		JTextField tFecha = new JTextField(this.ventana.getHoy().plusDays(1).toString());
		JTextField tHora = new JTextField("07:00");
		JTextField tDuracion = new JTextField("90");
		JList<Socio> liSocios = new JList<Socio>(this.ventana.getInscritos(disciplina).toArray(new Socio[0]));
		liSocios.setVisibleRowCount(6);

		PFormulario formulario = new PFormulario();
		formulario.agregar("Instalación", cInstalacion);
		formulario.agregar("Fecha (AAAA-MM-DD)", tFecha);
		formulario.agregar("Hora (HH:MM)", tHora);
		formulario.agregar("Duración en minutos", tDuracion);
		formulario.agregar("Convocados (Ctrl o Cmd para varios)", new JScrollPane(liSocios));
		if (!formulario.mostrar(this.ventana, "Sesión de " + disciplina.getNombre())) {
			return;
		}

		LocalDate fecha = PFormulario.leerFecha(tFecha, "La fecha");
		LocalTime hora = PFormulario.leerHora(tHora, "La hora");
		int duracion = PFormulario.leerEntero(tDuracion, "La duración");
		SesionEntrenamiento sesion = this.ventana.planearSesion(disciplina,
				(Instalacion) cInstalacion.getSelectedItem(), fecha, hora, duracion, liSocios.getSelectedValuesList());
		this.ventana.mostrarMensaje("Sesión " + sesion.getId() + " planeada con " + sesion.getConvocatorias().size()
				+ " convocados");
	}

	private void planearSesionEquipo() throws ClubException {
		List<Equipo> equipos = this.ventana.getMisEquipos();
		if (equipos.isEmpty()) {
			this.ventana.mostrarError(new Exception("No tiene equipos asignados"));
			return;
		}
		JComboBox<Equipo> cEquipo = new JComboBox<Equipo>(equipos.toArray(new Equipo[0]));
		JComboBox<Instalacion> cEscenario = new JComboBox<Instalacion>(
				this.ventana.getEscenariosConjunto().toArray(new Instalacion[0]));
		JTextField tFecha = new JTextField(this.ventana.getHoy().plusDays(1).toString());
		JTextField tHora = new JTextField("16:00");
		JTextField tDuracion = new JTextField("120");

		PFormulario formulario = new PFormulario();
		formulario.agregar("Equipo", cEquipo);
		formulario.agregar("Escenario", cEscenario);
		formulario.agregar("Fecha (AAAA-MM-DD)", tFecha);
		formulario.agregar("Hora (HH:MM)", tHora);
		formulario.agregar("Duración en minutos", tDuracion);
		if (!formulario.mostrar(this.ventana, "Sesión de equipo")) {
			return;
		}

		LocalDate fecha = PFormulario.leerFecha(tFecha, "La fecha");
		LocalTime hora = PFormulario.leerHora(tHora, "La hora");
		int duracion = PFormulario.leerEntero(tDuracion, "La duración");
		SesionEntrenamiento sesion = this.ventana.planearSesionEquipo((Equipo) cEquipo.getSelectedItem(),
				(Instalacion) cEscenario.getSelectedItem(), fecha, hora, duracion);
		this.ventana.mostrarMensaje("Sesión " + sesion.getId() + " planeada. Se convocó a "
				+ sesion.getConvocatorias().size() + " jugadores activos del equipo");
	}

	private void registrarAsistencia(SesionEntrenamiento sesion) throws ClubException {
		Convocatoria convocatoria = this.getConvocatoriaSeleccionada();
		if (convocatoria == null) {
			this.ventana.mostrarError(new Exception("Seleccione un convocado en la tabla de abajo"));
			return;
		}
		EstadoAsistencia[] estados = { EstadoAsistencia.ASISTIO, EstadoAsistencia.TARDE, EstadoAsistencia.FALTO };
		Object estado = JOptionPane.showInputDialog(this.ventana,
				"Asistencia de " + convocatoria.getSocio().getNombreCompleto(), "Registrar asistencia",
				JOptionPane.QUESTION_MESSAGE, null, estados, estados[0]);
		if (estado != null) {
			this.ventana.registrarAsistencia(sesion, convocatoria, (EstadoAsistencia) estado);
		}
	}

	private void registrarEvaluacion(SesionEntrenamiento sesion) throws ClubException {
		Convocatoria convocatoria = this.getConvocatoriaSeleccionada();
		if (convocatoria == null) {
			this.ventana.mostrarError(new Exception("Seleccione un convocado en la tabla de abajo"));
			return;
		}
		JComboBox<Integer> cNota = new JComboBox<Integer>(new Integer[] { 1, 2, 3, 4, 5 });
		cNota.setSelectedItem(4);
		JTextField tComentario = new JTextField(20);
		PFormulario formulario = new PFormulario();
		formulario.agregar("Nota (1 a 5)", cNota);
		formulario.agregar("Comentario", tComentario);
		if (formulario.mostrar(this.ventana, "Evaluación de " + convocatoria.getSocio().getNombreCompleto())) {
			this.ventana.registrarEvaluacion(sesion, convocatoria, (Integer) cNota.getSelectedItem(),
					tComentario.getText().trim());
		}
	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		if (!e.getValueIsAdjusting()) {
			this.mostrarConvocados();
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
