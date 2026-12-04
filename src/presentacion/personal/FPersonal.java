package presentacion.personal;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JTabbedPane;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.personal.SolicitudCambioTurno;
import modelo.personal.Sugerencia;
import modelo.personal.Turno;
import modelo.usuarios.Empleado;
import modelo.usuarios.Usuario;
import presentacion.FArea;

/**
 * Turnos y sugerencias del personal para el administrador: publicar turnos (RF33),
 * resolver solicitudes de cambio (RF33) y resolver sugerencias de productos (RF32).
 * Las tres pestañas observan al gestor de personal.
 */
@SuppressWarnings("serial")
public class FPersonal extends FArea {

	private JTabbedPane pestanas;
	private PTurnosPublicados pTurnos;
	private PSolicitudes pSolicitudes;
	private PSugerencias pSugerencias;

	public FPersonal(Controlador controlador) {
		super(controlador, "Turnos y sugerencias del personal");
		this.pestanas = new JTabbedPane();

		this.pTurnos = new PTurnosPublicados(this);
		this.pestanas.addTab("Turnos publicados", this.pTurnos);
		this.observar(controlador.getGestorPersonal(), this.pTurnos);

		this.pSolicitudes = new PSolicitudes(this);
		this.pestanas.addTab("Solicitudes de cambio", this.pSolicitudes);
		this.observar(controlador.getGestorPersonal(), this.pSolicitudes);

		this.pSugerencias = new PSugerencias(this);
		this.pestanas.addTab("Sugerencias", this.pSugerencias);
		this.observar(controlador.getGestorPersonal(), this.pSugerencias);

		this.add(this.pestanas, BorderLayout.CENTER);
		this.setSize(700, 480);
		this.setLocationRelativeTo(null);
		this.setVisible(true);
	}

	// Datos que piden los paneles

	public List<Turno> getTurnos() {
		return this.controlador.getClub().getTurnos();
	}

	public List<Empleado> getEmpleados() {
		List<Empleado> empleados = new ArrayList<Empleado>();
		for (Usuario usuario : this.controlador.getClub().getUsuarios()) {
			if (usuario instanceof Empleado) {
				empleados.add((Empleado) usuario);
			}
		}
		return empleados;
	}

	/**
	 * Todas las solicitudes de cambio de los turnos publicados.
	 */
	public List<SolicitudCambioTurno> getSolicitudes() {
		List<SolicitudCambioTurno> solicitudes = new ArrayList<SolicitudCambioTurno>();
		for (Turno turno : this.getTurnos()) {
			solicitudes.addAll(turno.getSolicitudes());
		}
		return solicitudes;
	}

	public List<Sugerencia> getSugerencias() {
		return this.controlador.getClub().getSugerencias();
	}

	/**
	 * Los turnos no se borran uno a uno, así que el siguiente id es el mayor + 1.
	 */
	public int siguienteIdTurno() {
		int mayor = 0;
		for (Turno turno : this.getTurnos()) {
			if (turno.getId() > mayor) {
				mayor = turno.getId();
			}
		}
		return mayor + 1;
	}

	// Acciones: el gestor revisa solapes y cobertura y lanza la excepción si algo no cumple

	public void publicarTurnos(List<Turno> turnos) throws ClubException {
		this.controlador.getGestorPersonal().publicarTurnos(this.controlador.getUsuario(), turnos);
	}

	public void resolverSolicitud(SolicitudCambioTurno solicitud, boolean aprobar) throws ClubException {
		this.controlador.getGestorPersonal().resolverSolicitud(this.controlador.getUsuario(), solicitud, aprobar);
	}

	public void resolverSugerencia(Sugerencia sugerencia, boolean aprobar, String motivo) throws ClubException {
		this.controlador.getGestorPersonal().resolverSugerencia(this.controlador.getUsuario(), sugerencia, aprobar,
				motivo);
	}
}
