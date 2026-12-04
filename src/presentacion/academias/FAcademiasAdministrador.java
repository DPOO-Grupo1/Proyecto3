package presentacion.academias;

import java.time.LocalDate;
import java.util.List;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.academias.Reserva;

/**
 * Academias y reservas del administrador: inscribir socios en una academia,
 * consultar las reservas del club, las instalaciones y el ranking de cada disciplina.
 * El administrador no reserva ni juega partidos de práctica.
 */
@SuppressWarnings("serial")
public class FAcademiasAdministrador extends FAcademias {

	private PInscribirSocio pInscribir;
	private PReservasClub pReservas;
	private PInstalaciones pInstalaciones;

	public FAcademiasAdministrador(Controlador controlador) {
		super(controlador, "Academias y reservas");

		this.pInscribir = new PInscribirSocio(this);
		this.pestanas.addTab("Inscripciones", this.pInscribir);
		this.observar(this.gestor, this.pInscribir);

		this.pReservas = new PReservasClub(this);
		this.pestanas.addTab("Reservas del club", this.pReservas);
		this.observar(this.gestor, this.pReservas);

		// Las instalaciones no cambian desde la interfaz, así que este panel no observa
		this.pInstalaciones = new PInstalaciones(this);
		this.pestanas.addTab("Instalaciones", this.pInstalaciones);

		this.terminar();
	}

	/**
	 * Reservas de una fecha, o todas si la fecha es null.
	 */
	public List<Reserva> consultarReservas(LocalDate fecha) throws ClubException {
		return this.gestor.consultarReservas(this.controlador.getUsuario(), fecha);
	}
}
