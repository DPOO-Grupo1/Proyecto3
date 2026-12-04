package presentacion.personal;

import java.awt.BorderLayout;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import javax.swing.JTabbedPane;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.personal.SolicitudCambioTurno;
import modelo.personal.Sugerencia;
import modelo.personal.Turno;
import modelo.usuarios.Empleado;
import presentacion.FArea;

/**
 * Turnos y sugerencias del empleado: ver sus turnos, pedir cambios (RF18, RF19)
 * y sugerir productos (RF21). Las dos pestañas observan al gestor de personal.
 */
@SuppressWarnings("serial")
public class FTurnosEmpleado extends FArea {

	private JTabbedPane pestanas;
	private PMisTurnos pTurnos;
	private PMisSugerencias pSugerencias;

	public FTurnosEmpleado(Controlador controlador) {
		super(controlador, "Turnos y sugerencias");
		this.pestanas = new JTabbedPane();

		this.pTurnos = new PMisTurnos(this);
		this.pestanas.addTab("Mis turnos", this.pTurnos);
		this.observar(controlador.getGestorPersonal(), this.pTurnos);

		this.pSugerencias = new PMisSugerencias(this);
		this.pestanas.addTab("Mis sugerencias", this.pSugerencias);
		this.observar(controlador.getGestorPersonal(), this.pSugerencias);

		this.add(this.pestanas, BorderLayout.CENTER);
		this.setSize(650, 450);
		this.setLocationRelativeTo(null);
		this.setVisible(true);
	}

	// Datos que piden los paneles

	public Empleado getEmpleado() {
		return (Empleado) this.controlador.getUsuario();
	}

	public List<Turno> getMisTurnos() {
		return this.getEmpleado().getTurnos();
	}

	public List<Sugerencia> getMisSugerencias() {
		return this.getEmpleado().getSugerencias();
	}

	public List<SolicitudCambioTurno> consultarMisSolicitudes() throws ClubException {
		return this.controlador.getGestorPersonal().consultarSolicitudes(this.controlador.getUsuario());
	}

	// Acciones

	public SolicitudCambioTurno solicitarCambio(Turno turno, DayOfWeek dia, LocalTime inicio, LocalTime fin)
			throws ClubException {
		return this.controlador.getGestorPersonal().solicitarCambio(this.controlador.getUsuario(), turno, dia,
				inicio, fin);
	}

	public Sugerencia sugerirProducto(String nombre, String tipo, String descripcion) throws ClubException {
		return this.controlador.getGestorPersonal().sugerirProducto(this.controlador.getUsuario(), nombre, tipo,
				descripcion);
	}
}
