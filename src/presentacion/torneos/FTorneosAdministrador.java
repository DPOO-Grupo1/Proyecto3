package presentacion.torneos;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.academias.Disciplina;
import modelo.academias.Modalidad;
import modelo.academias.Nivel;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.torneos.BonoDescuento;
import modelo.torneos.EncuentroTorneo;
import modelo.torneos.FormatoTorneo;
import modelo.torneos.InscripcionEquipo;
import modelo.torneos.InscripcionTorneo;
import modelo.torneos.TipoTorneo;
import modelo.torneos.Torneo;
import modelo.torneos.TorneoConjunto;
import modelo.usuarios.ParticipanteExterno;

/**
 * Torneos del administrador (HU-TI01, TI02 y TI04 a TI08): crearlos, registrar externos,
 * manejar inscripciones y cupos, iniciarlos y registrar resultados.
 */
@SuppressWarnings("serial")
public class FTorneosAdministrador extends FTorneos {

	private PBotonesTorneosAdministrador pBotones;

	public FTorneosAdministrador(Controlador controlador) {
		super(controlador, "Torneos internos", false);

		this.pBotones = new PBotonesTorneosAdministrador(this);
		this.add(this.pBotones, BorderLayout.SOUTH);

		this.pLista.actualizar();
		this.mostrar();
	}

	// Datos que piden los formularios

	public List<DeporteEquipo> getDeportes() {
		return this.controlador.getClub().getDeportes();
	}

	public List<Categoria> getCategorias() {
		return this.controlador.getClub().getCategorias();
	}

	public List<Disciplina> getDisciplinas() {
		return this.controlador.getClub().getDisciplinas();
	}

	public LocalDate getFechaActual() {
		return this.controlador.getClub().getFechaActual();
	}

	/**
	 * Equipos del deporte y la categoría del torneo.
	 */
	public List<Equipo> getEquiposPara(TorneoConjunto torneo) {
		List<Equipo> candidatos = new ArrayList<Equipo>();
		for (Equipo equipo : this.controlador.getClub().getEquipos()) {
			if (equipo.getDeporte() == torneo.getDeporte() && equipo.getCategoria() == torneo.getCategoria()) {
				candidatos.add(equipo);
			}
		}
		return candidatos;
	}

	// Acciones

	public Torneo crearTorneoConjunto(String nombre, LocalDate fecha, int cupos, DeporteEquipo deporte,
			Categoria categoria, TipoTorneo tipo, FormatoTorneo formato) throws ClubException {
		Torneo torneo = this.gestorTorneos.crearTorneoConjunto(this.controlador.getUsuario(), nombre, fecha, cupos,
				deporte, categoria, tipo, formato);
		this.pLista.seleccionar(torneo);
		return torneo;
	}

	public Torneo crearTorneoIndividual(String nombre, LocalDate fecha, int cupos, Disciplina disciplina,
			Nivel nivel, Modalidad modalidad, TipoTorneo tipo, FormatoTorneo formato) throws ClubException {
		Torneo torneo = this.gestorTorneos.crearTorneoIndividual(this.controlador.getUsuario(), nombre, fecha, cupos,
				disciplina, nivel, modalidad, tipo, formato);
		this.pLista.seleccionar(torneo);
		return torneo;
	}

	public ParticipanteExterno registrarExterno(String login, String password, String nombre, String apellidos,
			String documento, boolean estudiante) throws ClubException {
		return this.gestorTorneos.registrarParticipanteExterno(this.controlador.getUsuario(), login, password, nombre,
				apellidos, documento, estudiante);
	}

	public InscripcionEquipo inscribirEquipo(Torneo torneo, Equipo equipo) throws ClubException {
		return this.gestorTorneos.inscribirEquipo(this.controlador.getUsuario(), torneo, equipo);
	}

	public void retirarInscripcion(Torneo torneo, InscripcionTorneo inscripcion) throws ClubException {
		this.gestorTorneos.retirarInscripcion(this.controlador.getUsuario(), torneo, inscripcion);
	}

	public void liberarCupos(Torneo torneo) throws ClubException {
		this.gestorTorneos.liberarCuposPreferenciales(this.controlador.getUsuario(), torneo);
	}

	public List<EncuentroTorneo> iniciar(Torneo torneo) throws ClubException {
		return this.gestorTorneos.iniciarTorneo(this.controlador.getUsuario(), torneo);
	}

	public List<BonoDescuento> registrarResultado(Torneo torneo, EncuentroTorneo encuentro, int local, int visitante)
			throws ClubException {
		return this.gestorTorneos.registrarResultado(this.controlador.getUsuario(), torneo, encuentro, local,
				visitante);
	}
}
