package logica;

import java.util.Observable;

import excepciones.PermisoDenegadoException;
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

	private String nombreDe(Usuario quien) {
		if (quien == null) {
			return "El usuario";
		}
		return "El usuario '" + quien.getLogin() + "'";
	}
}
