package logica;

import java.time.LocalDate;

import excepciones.AutenticacionException;
import excepciones.DatoInvalidoException;
import excepciones.DuplicadoException;
import excepciones.NoEncontradoException;
import excepciones.PermisoDenegadoException;
import modelo.usuarios.Socio;
import modelo.usuarios.Usuario;

/**
 * Maneja el ingreso de los usuarios al sistema. Todos (socios, empleados y
 * administrador) entran con login y contraseña.
 */
public class GestorUsuarios extends Gestor {

	public GestorUsuarios(Club club) {
		super(club);
	}

	/**
	 * Devuelve el usuario si el login existe y la contraseña es correcta.
	 * El mensaje de error no dice cuál de los dos falló.
	 */
	public Usuario autenticar(String login, String password) throws AutenticacionException {
		if (login == null || login.trim().isEmpty() || password == null) {
			throw new AutenticacionException("Debe escribir el login y la contraseña");
		}
		Usuario usuario;
		try {
			usuario = club.buscarUsuario(login.trim());
		} catch (NoEncontradoException e) {
			throw new AutenticacionException("Login o contraseña incorrectos");
		}
		if (!usuario.verificarPassword(password)) {
			throw new AutenticacionException("Login o contraseña incorrectos");
		}
		return usuario;
	}
	/**
	 * HU-A02: el administrador registra un socio nuevo con sus datos y credenciales.
	 */
	public Socio registrarSocio(Usuario quien, String nombre, String apellidos, String documento,
			LocalDate fechaNacimiento, String login, String password)
			throws PermisoDenegadoException, DatoInvalidoException, DuplicadoException {

		verificarAdministrador(quien);
		if (nombre == null || nombre.trim().isEmpty() || apellidos == null || apellidos.trim().isEmpty() || documento == null || documento.trim().isEmpty()
				|| login == null || login.trim().isEmpty() || password == null || password.isEmpty()|| fechaNacimiento == null) {
			throw new DatoInvalidoException("Faltan datos del socio");
		}
		if (fechaNacimiento.isAfter(club.getFechaActual())) {
			throw new DatoInvalidoException("La fecha de nacimiento no puede ser mayor a la fecha actual");
		}
		if (club.existeUsuario(login)) {
			throw new DuplicadoException("El login ya existe");
		}
		try {
			club.buscarSocio(documento);
			throw new DuplicadoException("Ya existe un socio con el documento " + documento);
		} catch (NoEncontradoException e) {
		}
		Socio socio = new Socio(login, password, nombre, apellidos, documento, fechaNacimiento);
		club.agregarUsuario(socio);
		notificar("registrarSocio");
		return socio;
	}
}
