package logica;

import java.util.Observable;

import excepciones.DatoInvalidoException;
import excepciones.EstadoInvalidoException;
import excepciones.JugadorNoHabilitadoException;
import excepciones.PermisoDenegadoException;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Estadistica;
import modelo.partidos.Partido;
import modelo.usuarios.Administrador;
import modelo.usuarios.Entrenador;
import modelo.usuarios.Socio;
import modelo.usuarios.Usuario;

/**
 * Clase padre de todos los gestores. Guarda el club y revisa los permisos.
 * Es Observable: cuando un gestor cambia algo, avisa a los paneles que lo observan
 * para que se actualicen (patrón Observador, como en el ejemplo del árbol de la clase).
 * Observable está marcada como obsoleta desde Java 9, pero es la que usamos en el curso.
 */
@SuppressWarnings("deprecation")
public abstract class Gestor extends Observable {

	protected Club club;

	public Gestor(Club club) {
		this.club = club;
	}

	protected void verificarAdministrador(Usuario quien) throws PermisoDenegadoException {
		if (!(quien instanceof Administrador)) {
			throw new PermisoDenegadoException(nombreDe(quien) + " no tiene permiso: solo el administrador puede hacer esto");
		}
	}

	protected void verificarEntrenador(Usuario quien) throws PermisoDenegadoException {
		if (!(quien instanceof Entrenador)) {
			throw new PermisoDenegadoException(nombreDe(quien) + " no tiene permiso: solo un entrenador puede hacer esto");
		}
	}

	protected void verificarSocio(Usuario quien) throws PermisoDenegadoException {
		if (!(quien instanceof Socio)) {
			throw new PermisoDenegadoException(nombreDe(quien) + " no tiene permiso: solo un socio puede hacer esto");
		}
	}

	/**
	 * Avisa a los observadores que algo cambió. El argumento dice qué operación fue,
	 * por si un panel solo quiere reaccionar a algunas.
	 */
	protected void notificar(String cambio) {
		setChanged();
		notifyObservers(cambio);
	}

	// Reglas de partidos que comparten GestorDeportes y GestorCompetencias

	/**
	 * HU-T06 y HU-T09: el resultado se registra el día del partido o después, no antes.
	 */
	protected void verificarYaDisputado(Partido partido) throws EstadoInvalidoException {
		if (partido.getFecha().isAfter(club.getFechaActual())) {
			throw new EstadoInvalidoException("El partido #" + partido.getId() + " es el " + partido.getFecha()
					+ " y todavía no se ha disputado");
		}
	}

	/**
	 * HU-T07: la estadística va en un partido que ya terminó, para un jugador alineado y sin datos negativos.
	 */
	protected void verificarEstadistica(Partido partido, JugadorEquipo jugador, Estadistica estadistica)
			throws EstadoInvalidoException, JugadorNoHabilitadoException, DatoInvalidoException {
		if (!partido.isJugado()) {
			throw new EstadoInvalidoException("Primero se registra el resultado del partido #" + partido.getId());
		}
		if (!partido.estaAlineado(jugador)) {
			throw new JugadorNoHabilitadoException(jugador.getSocio().getNombreCompleto()
					+ " no fue alineado en el partido #" + partido.getId());
		}
		for (int i = 0; i < estadistica.getCantidadDatos(); i++) {
			if (estadistica.getDato(i) < 0) {
				throw new DatoInvalidoException("Los datos de la estadística no pueden ser negativos");
			}
		}
	}

	private String nombreDe(Usuario quien) {
		if (quien == null) {
			return "El usuario";
		}
		return "El usuario '" + quien.getLogin() + "'";
	}
}
