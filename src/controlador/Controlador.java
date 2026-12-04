package controlador;

import excepciones.AutenticacionException;
import excepciones.PersistenciaException;
import logica.Club;
import logica.GestorAcademias;
import logica.GestorCompetencias;
import logica.GestorDeportes;
import logica.GestorEntrenamiento;
import logica.GestorPersonal;
import logica.GestorReportes;
import logica.GestorTienda;
import logica.GestorTorneos;
import logica.GestorUsuarios;
import modelo.usuarios.Usuario;
import persistencia.CentralPersistencia;

/**
 * Une la interfaz con la lógica. Carga y guarda el club, maneja la sesión
 * y tiene una sola instancia de cada gestor. Los paneles siempre le piden
 * los gestores a esta clase, así todos observan el mismo objeto.
 */
public class Controlador {

	private CentralPersistencia persistencia;
	private String carpetaDatos;
	private Club club;
	private Usuario usuario;

	private GestorUsuarios gestorUsuarios;
	private GestorDeportes gestorDeportes;
	private GestorCompetencias gestorCompetencias;
	private GestorTorneos gestorTorneos;
	private GestorAcademias gestorAcademias;
	private GestorEntrenamiento gestorEntrenamiento;
	private GestorTienda gestorTienda;
	private GestorPersonal gestorPersonal;
	private GestorReportes gestorReportes;

	/**
	 * Carga los datos de la carpeta datos/ y crea los gestores.
	 */
	public Controlador() throws PersistenciaException {
		this.persistencia = new CentralPersistencia();
		this.carpetaDatos = CentralPersistencia.carpetaPorDefecto();
		this.club = this.persistencia.cargarClub(this.carpetaDatos);

		this.gestorUsuarios = new GestorUsuarios(this.club);
		this.gestorDeportes = new GestorDeportes(this.club);
		this.gestorCompetencias = new GestorCompetencias(this.club);
		this.gestorTorneos = new GestorTorneos(this.club);
		this.gestorAcademias = new GestorAcademias(this.club);
		this.gestorEntrenamiento = new GestorEntrenamiento(this.club);
		this.gestorTienda = new GestorTienda(this.club);
		this.gestorPersonal = new GestorPersonal(this.club);
		this.gestorReportes = new GestorReportes(this.club);
	}

	// Sesión

	/**
	 * Si el login y la contraseña son correctos, ese usuario queda como el de la sesión.
	 */
	public Usuario iniciarSesion(String login, String password) throws AutenticacionException {
		this.usuario = this.gestorUsuarios.autenticar(login, password);
		return this.usuario;
	}

	public void cerrarSesion() {
		this.usuario = null;
	}

	/**
	 * Guarda todo el club en la misma carpeta de donde se cargó.
	 */
	public void guardar() throws PersistenciaException {
		this.persistencia.guardarClub(this.club, this.carpetaDatos);
	}

	public String getCarpetaDatos() {
		return this.carpetaDatos;
	}

	public Club getClub() {
		return this.club;
	}

	public Usuario getUsuario() {
		return this.usuario;
	}

	// Gestores

	public GestorDeportes getGestorDeportes() {
		return this.gestorDeportes;
	}

	public GestorCompetencias getGestorCompetencias() {
		return this.gestorCompetencias;
	}

	public GestorTorneos getGestorTorneos() {
		return this.gestorTorneos;
	}

	public GestorAcademias getGestorAcademias() {
		return this.gestorAcademias;
	}

	public GestorEntrenamiento getGestorEntrenamiento() {
		return this.gestorEntrenamiento;
	}

	public GestorTienda getGestorTienda() {
		return this.gestorTienda;
	}

	public GestorPersonal getGestorPersonal() {
		return this.gestorPersonal;
	}

	public GestorReportes getGestorReportes() {
		return this.gestorReportes;
	}

	public GestorUsuarios getGestorUsuarios() {
		return this.gestorUsuarios;
	}
}
