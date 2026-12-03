package presentacion.deportes;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.usuarios.Entrenador;
import modelo.usuarios.Usuario;

/**
 * Equipos y jugadores del administrador (HU-A03 a HU-A06): crear equipos, asignar entrenador,
 * inscribir y retirar jugadores y dar de baja equipos.
 * La lista y el detalle (de FEquipos) observan al gestor de deportes, así se actualizan solos
 * después de cada cambio. Los paneles no tocan la lógica: le piden todo a esta ventana.
 */
@SuppressWarnings("serial")
public class FEquiposAdministrador extends FEquipos {

	private PFormulariosEquipo pFormularios;
	private PBotonesEquipo pBotones;

	public FEquiposAdministrador(Controlador controlador) {
		super(controlador, "Equipos y jugadores");

		// EAST: formularios para crear e inscribir; SOUTH: acciones sobre lo seleccionado
		this.pFormularios = new PFormulariosEquipo(this);
		this.add(this.pFormularios, BorderLayout.EAST);

		this.pBotones = new PBotonesEquipo(this);
		this.add(this.pBotones, BorderLayout.SOUTH);

		this.pLista.actualizar();
		this.mostrar();
	}

	// Datos que piden los paneles

	@Override
	public List<Equipo> getEquipos() {
		return this.controlador.getClub().getEquipos();
	}

	public List<DeporteEquipo> getDeportes() {
		return this.controlador.getClub().getDeportes();
	}

	public List<Categoria> getCategorias() {
		return this.controlador.getClub().getCategorias();
	}

	public List<Entrenador> getEntrenadores() {
		List<Entrenador> entrenadores = new ArrayList<Entrenador>();
		for (Usuario usuario : this.controlador.getClub().getUsuarios()) {
			if (usuario instanceof Entrenador) {
				entrenadores.add((Entrenador) usuario);
			}
		}
		return entrenadores;
	}

	@Override
	public void cambiarEquipo(Equipo equipo) {
		super.cambiarEquipo(equipo);
		if (this.pFormularios != null) {
			this.pFormularios.cambiarEquipo(equipo);
		}
	}

	// Acciones: llaman al gestor. Si algo se rechaza, la excepción llega al panel y él muestra el motivo

	public Equipo crearEquipo(String nombre, DeporteEquipo deporte, Categoria categoria, int cupo)
			throws ClubException {
		Equipo equipo = this.gestor.crearEquipo(this.controlador.getUsuario(), nombre, deporte, categoria, cupo);
		this.pLista.seleccionar(equipo);
		return equipo;
	}

	public void asignarEntrenador(Equipo equipo, Entrenador entrenador) throws ClubException {
		this.gestor.asignarEntrenador(this.controlador.getUsuario(), equipo.getNombre(), entrenador.getIdEmpleado());
	}

	public JugadorEquipo inscribirJugador(Equipo equipo, String socioID, int numero, String posicion)
			throws ClubException {
		return this.gestor.inscribirJugador(this.controlador.getUsuario(), socioID, equipo.getNombre(), numero,
				posicion);
	}

	public void retirarJugador(JugadorEquipo jugador) throws ClubException {
		this.gestor.retirarJugador(this.controlador.getUsuario(), jugador.getEquipo().getNombre(),
				jugador.getNumeroCamiseta());
	}

	public void darDeBaja(Equipo equipo) throws ClubException {
		this.gestor.darDeBajaEquipo(this.controlador.getUsuario(), equipo.getNombre());
	}
}
