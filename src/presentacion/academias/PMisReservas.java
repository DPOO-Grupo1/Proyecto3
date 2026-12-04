package presentacion.academias;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import excepciones.ClubException;
import modelo.academias.Disciplina;
import modelo.academias.Instalacion;
import modelo.academias.Modalidad;
import modelo.academias.PartidoPractica;
import modelo.academias.Reserva;
import modelo.usuarios.Socio;
import presentacion.ModeloTabla;
import presentacion.PFormulario;

/**
 * Reservas del socio: crear una reserva, registrar el ingreso, cancelarla y programar
 * un partido de práctica sobre ella.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMisReservas extends JPanel implements Observer, ActionListener {

	private FAcademiasSocio ventana;

	// Las reservas en el mismo orden de las filas de la tabla
	private List<Reserva> reservas;
	private ModeloTabla modelo;
	private JTable tabla;

	private JButton bReservar;
	private JButton bIngreso;
	private JButton bCancelar;
	private JButton bProgramar;

	public PMisReservas(FAcademiasSocio ventana) {
		this.ventana = ventana;
		this.reservas = new ArrayList<Reserva>();
		this.setLayout(new BorderLayout());

		// CENTER: mis reservas
		this.modelo = new ModeloTabla(
				new String[] { "Id", "Instalación", "Fecha", "Horario", "Modalidad", "Jugadores", "Estado", "Partido" });
		this.tabla = new JTable(this.modelo);
		this.tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		ModeloTabla.ajustarAnchos(this.tabla, new int[] { 40, 170, 90, 100, 90, 70, 90, 80 });
		this.add(new JScrollPane(this.tabla), BorderLayout.CENTER);

		// SOUTH: acciones
		JPanel pBotones = new JPanel();
		this.bReservar = new JButton("Nueva reserva");
		this.bIngreso = new JButton("Registrar ingreso");
		this.bCancelar = new JButton("Cancelar reserva");
		this.bProgramar = new JButton("Programar partido de práctica");
		this.bReservar.addActionListener(this);
		this.bIngreso.addActionListener(this);
		this.bCancelar.addActionListener(this);
		this.bProgramar.addActionListener(this);
		pBotones.add(this.bReservar);
		pBotones.add(this.bIngreso);
		pBotones.add(this.bCancelar);
		pBotones.add(this.bProgramar);
		this.add(pBotones, BorderLayout.SOUTH);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		this.reservas.clear();
		for (Reserva reserva : this.ventana.getMisReservas()) {
			this.reservas.add(reserva);
			PartidoPractica partido = reserva.getPartido();
			this.modelo.agregarFila(new Object[] { reserva.getId(), reserva.getInstalacion().getNombre(),
					reserva.getFecha(), reserva.getHoraInicio() + " - " + reserva.getHoraFin(), reserva.getModalidad(),
					reserva.getNumJugadores(), reserva.getEstado(), partido == null ? "" : partido.getId() });
		}
	}

	private Reserva getSeleccionada() {
		int fila = this.tabla.getSelectedRow();
		if (fila < 0) {
			return null;
		}
		return this.reservas.get(fila);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			if (e.getSource() == this.bReservar) {
				this.reservar();
				return;
			}
			Reserva reserva = this.getSeleccionada();
			if (reserva == null) {
				this.ventana.mostrarError(new Exception("Seleccione una reserva de la tabla"));
				return;
			}
			if (e.getSource() == this.bIngreso) {
				this.registrarIngreso(reserva);
			} else if (e.getSource() == this.bCancelar) {
				this.cancelar(reserva);
			} else if (e.getSource() == this.bProgramar) {
				this.programarPartido(reserva);
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	private void reservar() throws ClubException {
		JComboBox<Instalacion> cInstalacion = new JComboBox<Instalacion>();
		for (Instalacion instalacion : this.ventana.consultarInstalaciones(null)) {
			if (instalacion.esReservable()) {
				cInstalacion.addItem(instalacion);
			}
		}
		JTextField tFecha = new JTextField(this.ventana.getHoy().plusDays(1).toString());
		JTextField tInicio = new JTextField("10:00");
		JTextField tFin = new JTextField("11:30");
		JComboBox<Modalidad> cModalidad = new JComboBox<Modalidad>(Modalidad.values());
		JTextField tJugadores = new JTextField("2");

		PFormulario formulario = new PFormulario();
		formulario.agregar("Instalación", cInstalacion);
		formulario.agregar("Fecha (AAAA-MM-DD)", tFecha);
		formulario.agregar("Hora de inicio (HH:MM)", tInicio);
		formulario.agregar("Hora de fin (HH:MM)", tFin);
		formulario.agregar("Modalidad", cModalidad);
		formulario.agregar("Número de jugadores", tJugadores);
		if (!formulario.mostrar(this.ventana, "Nueva reserva")) {
			return;
		}

		LocalDate fecha = PFormulario.leerFecha(tFecha, "La fecha");
		LocalTime inicio = PFormulario.leerHora(tInicio, "La hora de inicio");
		LocalTime fin = PFormulario.leerHora(tFin, "La hora de fin");
		int jugadores = PFormulario.leerEntero(tJugadores, "El número de jugadores");
		Reserva reserva = this.ventana.reservar((Instalacion) cInstalacion.getSelectedItem(), fecha, inicio, fin,
				jugadores, (Modalidad) cModalidad.getSelectedItem());
		this.ventana.mostrarMensaje("Reserva " + reserva.getId() + " creada");
	}

	private void registrarIngreso(Reserva reserva) throws ClubException {
		int respuesta = JOptionPane.showConfirmDialog(this.ventana, "¿Lleva una bebida caliente?", "Registrar ingreso",
				JOptionPane.YES_NO_CANCEL_OPTION);
		if (respuesta == JOptionPane.CANCEL_OPTION || respuesta == JOptionPane.CLOSED_OPTION) {
			return;
		}
		this.ventana.registrarIngreso(reserva, respuesta == JOptionPane.YES_OPTION);
		this.ventana.mostrarMensaje("Ingreso registrado en " + reserva.getInstalacion().getNombre());
	}

	private void cancelar(Reserva reserva) throws ClubException {
		int respuesta = JOptionPane.showConfirmDialog(this.ventana,
				"Si tiene un partido de práctica también se cancela. ¿Cancelar la reserva " + reserva.getId() + "?",
				"Cancelar reserva", JOptionPane.YES_NO_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			this.ventana.cancelarReserva(reserva);
			this.ventana.mostrarMensaje("Reserva " + reserva.getId() + " cancelada");
		}
	}

	/**
	 * Un desplegable por participante, con los inscritos en la disciplina de la instalación.
	 * El primero es el socio que reservó.
	 */
	private void programarPartido(Reserva reserva) throws ClubException {
		Disciplina disciplina = reserva.getInstalacion().getDisciplina();
		List<Socio> inscritos = this.ventana.getInscritos(disciplina);
		List<JComboBox<Socio>> combos = new ArrayList<JComboBox<Socio>>();
		PFormulario formulario = new PFormulario();
		for (int i = 0; i < reserva.getNumJugadores(); i++) {
			JComboBox<Socio> cSocio = new JComboBox<Socio>();
			for (Socio socio : inscritos) {
				cSocio.addItem(socio);
			}
			if (i == 0) {
				cSocio.setSelectedItem(this.ventana.getSocio());
			} else if (i < inscritos.size()) {
				cSocio.setSelectedIndex(i);
			}
			combos.add(cSocio);
			String etiqueta = "Jugador " + (i + 1);
			if (reserva.getModalidad() == Modalidad.DOBLES) {
				etiqueta += i < 2 ? " (pareja 1)" : " (pareja 2)";
			}
			formulario.agregar(etiqueta, cSocio);
		}
		if (!formulario.mostrar(this.ventana, "Partido de práctica en la reserva " + reserva.getId())) {
			return;
		}

		List<Socio> participantes = new ArrayList<Socio>();
		for (JComboBox<Socio> cSocio : combos) {
			participantes.add((Socio) cSocio.getSelectedItem());
		}
		PartidoPractica partido = this.ventana.programarPartido(reserva, participantes);
		this.ventana.mostrarMensaje("Partido " + partido.getId() + " programado. El entrenador registrará el resultado.");
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
