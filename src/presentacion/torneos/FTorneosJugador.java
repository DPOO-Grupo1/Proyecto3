package presentacion.torneos;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.deportes.Equipo;
import modelo.torneos.BonoDescuento;
import modelo.torneos.InscripcionEquipo;
import modelo.torneos.InscripcionIndividual;
import modelo.torneos.InscripcionTorneo;
import modelo.torneos.Torneo;
import modelo.torneos.TorneoConjunto;
import modelo.usuarios.Entrenador;
import modelo.usuarios.Usuario;

/**
 * Torneos de quien juega: socios, empleados y participantes externos (HU-TI03, TI05, TI09 y TI10).
 * Los entrenadores además inscriben y retiran sus equipos (HU-TI04).
 */
@SuppressWarnings("serial")
public class FTorneosJugador extends FTorneos {

	private PBotonesTorneosJugador pBotones;

	public FTorneosJugador(Controlador controlador) {
		super(controlador, "Torneos internos", true);

		this.pBotones = new PBotonesTorneosJugador(this, controlador.getUsuario() instanceof Entrenador);
		this.add(this.pBotones, BorderLayout.SOUTH);

		this.pLista.actualizar();
		this.mostrar();
	}

	public Usuario getUsuario() {
		return this.controlador.getUsuario();
	}

	public Usuario buscarUsuario(String login) throws ClubException {
		return this.controlador.getClub().buscarUsuario(login);
	}

	/**
	 * Los equipos activos que entrena el usuario y que son del deporte y la categoría del torneo.
	 */
	public List<Equipo> getMisEquiposPara(TorneoConjunto torneo) {
		List<Equipo> equipos = new ArrayList<Equipo>();
		for (Equipo equipo : this.controlador.getClub().getEquipos()) {
			if (equipo.getEntrenador() == this.getUsuario() && equipo.estaActivo()
					&& equipo.getDeporte() == torneo.getDeporte() && equipo.getCategoria() == torneo.getCategoria()) {
				equipos.add(equipo);
			}
		}
		return equipos;
	}

	/**
	 * Las inscripciones de equipos que entrena el usuario en el torneo.
	 */
	public List<InscripcionTorneo> getInscripcionesDeMisEquipos(Torneo torneo) {
		List<InscripcionTorneo> mias = new ArrayList<InscripcionTorneo>();
		for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
			if (inscripcion instanceof InscripcionEquipo
					&& ((InscripcionEquipo) inscripcion).getEquipo().getEntrenador() == this.getUsuario()) {
				mias.add(inscripcion);
			}
		}
		return mias;
	}

	// Acciones

	public InscripcionIndividual inscribirme(Torneo torneo, Usuario pareja) throws ClubException {
		return this.gestorTorneos.inscribirIndividual(this.getUsuario(), torneo, pareja);
	}

	public InscripcionEquipo inscribirEquipo(Torneo torneo, Equipo equipo) throws ClubException {
		return this.gestorTorneos.inscribirEquipo(this.getUsuario(), torneo, equipo);
	}

	public void retirar(Torneo torneo, InscripcionTorneo inscripcion) throws ClubException {
		this.gestorTorneos.retirarInscripcion(this.getUsuario(), torneo, inscripcion);
	}

	public List<BonoDescuento> consultarBonos() {
		return this.gestorTorneos.consultarBonos(this.getUsuario());
	}
}
