package presentacion.deportes;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

import excepciones.ClubException;
import excepciones.DatoInvalidoException;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Estadistica;
import modelo.partidos.PartidoInterno;
import presentacion.PFormulario;

/**
 * Acciones del entrenador: programar un partido interno (HU-T04), registrar su resultado (HU-T06)
 * y la estadística de un jugador, que en fútbol incluye las tarjetas (HU-T07 y HU-T08).
 */
@SuppressWarnings("serial")
public class PBotonesEntrenador extends JPanel implements ActionListener {

	private FEquiposEntrenador ventana;

	private JButton bProgramar;
	private JButton bResultado;
	private JButton bEstadistica;

	public PBotonesEntrenador(FEquiposEntrenador ventana) {
		this.ventana = ventana;
		this.setLayout(new GridLayout(1, 3, 5, 5));
		this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

		this.bProgramar = new JButton("Programar partido interno");
		this.bResultado = new JButton("Registrar resultado del partido seleccionado");
		this.bEstadistica = new JButton("Registrar estadística en el partido seleccionado");
		this.bProgramar.addActionListener(this);
		this.bResultado.addActionListener(this);
		this.bEstadistica.addActionListener(this);
		this.add(this.bProgramar);
		this.add(this.bResultado);
		this.add(this.bEstadistica);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			if (e.getSource() == this.bProgramar) {
				this.programar();
			} else if (e.getSource() == this.bResultado) {
				this.registrarResultado();
			} else if (e.getSource() == this.bEstadistica) {
				this.registrarEstadistica();
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	private void programar() throws ClubException {
		List<Equipo> activos = this.ventana.getEquiposActivos();
		JComboBox<Equipo> cLocal = new JComboBox<Equipo>();
		JComboBox<Equipo> cVisitante = new JComboBox<Equipo>();
		for (Equipo equipo : activos) {
			cLocal.addItem(equipo);
			cVisitante.addItem(equipo);
		}
		// Si hay un equipo propio seleccionado, se propone como local
		if (this.ventana.getEquipoSeleccionado() != null) {
			cLocal.setSelectedItem(this.ventana.getEquipoSeleccionado());
		}
		JTextField tFecha = new JTextField(this.ventana.getFechaActual().plusDays(7).toString(), 10);
		JTextField tProposito = new JTextField("práctica", 12);
		PFormulario formulario = new PFormulario();
		formulario.agregar("Equipo local", cLocal);
		formulario.agregar("Equipo visitante (mismo deporte y categoría)", cVisitante);
		formulario.agregar("Fecha (AAAA-MM-DD)", tFecha);
		formulario.agregar("Propósito (práctica, evaluación...)", tProposito);
		if (!formulario.mostrar(this.ventana, "Programar partido interno")) {
			return;
		}
		PartidoInterno partido = this.ventana.programarPartido((Equipo) cLocal.getSelectedItem(),
				(Equipo) cVisitante.getSelectedItem(), PFormulario.leerFecha(tFecha, "La fecha"),
				PFormulario.leerTexto(tProposito, "el propósito"));
		this.ventana.mostrarMensaje("Se programó " + partido);
	}

	private PartidoInterno partidoSeleccionado() throws DatoInvalidoException {
		PartidoInterno partido = this.ventana.getPartidoSeleccionado();
		if (partido == null) {
			throw new DatoInvalidoException("Seleccione un partido en la lista de partidos internos");
		}
		return partido;
	}

	private void registrarResultado() throws ClubException {
		PartidoInterno partido = this.partidoSeleccionado();
		String unidad = partido.getLocal().getDeporte().isMarcadorPorSets() ? " (sets)" : "";
		JTextField tLocal = new JTextField(4);
		JTextField tVisitante = new JTextField(4);
		PFormulario formulario = new PFormulario();
		formulario.agregar(partido.getLocal().getNombre() + unidad, tLocal);
		formulario.agregar(partido.getVisitante().getNombre() + unidad, tVisitante);
		if (!formulario.mostrar(this.ventana, "Resultado del partido #" + partido.getId())) {
			return;
		}
		this.ventana.registrarResultado(partido, PFormulario.leerEntero(tLocal, "El marcador local"),
				PFormulario.leerEntero(tVisitante, "El marcador visitante"));
		this.ventana.mostrarMensaje("Resultado registrado: " + partido);
	}

	private void registrarEstadistica() throws ClubException {
		PartidoInterno partido = this.partidoSeleccionado();
		List<JugadorEquipo> jugadores = this.ventana.getJugadoresHabilitados(partido);
		if (jugadores.isEmpty()) {
			throw new DatoInvalidoException("Ningún jugador puede jugar este partido");
		}
		PEstadistica formulario = new PEstadistica(partido.getLocal().getDeporte().getNombre(), jugadores);
		if (!formulario.mostrar(this.ventana, "Estadística en el partido #" + partido.getId())) {
			return;
		}
		Estadistica estadistica = formulario.crearEstadistica();
		this.ventana.registrarEstadistica(partido, estadistica);
		JugadorEquipo jugador = estadistica.getJugador();
		String mensaje = "Se registró la estadística de " + jugador.getSocio().getNombreCompleto();
		if (jugador.getSuspensionPendiente() != null) {
			mensaje += ". Queda suspendido: " + jugador.getSuspensionPendiente();
		}
		this.ventana.mostrarMensaje(mensaje);
	}
}
