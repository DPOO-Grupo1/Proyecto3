package presentacion.academias;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JTabbedPane;

import controlador.Controlador;
import excepciones.ClubException;
import logica.GestorAcademias;
import modelo.academias.Disciplina;
import modelo.academias.Inscripcion;
import modelo.academias.Instalacion;
import modelo.academias.Nivel;
import modelo.usuarios.Socio;
import modelo.usuarios.Usuario;
import presentacion.FArea;

/**
 * Lo que comparten la ventana de academias del socio y la del administrador:
 * las pestañas, el ranking de cada disciplina y las consultas de datos básicos.
 * Los paneles no llaman al gestor: le piden todo a la ventana.
 */
@SuppressWarnings("serial")
public abstract class FAcademias extends FArea {

	protected GestorAcademias gestor;
	protected JTabbedPane pestanas;
	protected PRanking pRanking;

	public FAcademias(Controlador controlador, String titulo) {
		super(controlador, titulo);
		this.gestor = controlador.getGestorAcademias();
		this.pestanas = new JTabbedPane();
		this.pRanking = new PRanking(this);
	}

	/**
	 * Agrega el ranking como última pestaña y muestra la ventana. Va al final del constructor de cada ventana.
	 */
	protected void terminar() {
		this.pestanas.addTab("Ranking ELO", this.pRanking);
		this.observar(this.gestor, this.pRanking);
		this.add(this.pestanas);
		this.mostrar();
	}

	// Datos que piden los paneles

	public List<Disciplina> getDisciplinas() {
		return this.controlador.getClub().getDisciplinas();
	}

	public Nivel[] getNiveles() {
		return Nivel.values();
	}

	public List<Socio> getSocios() {
		List<Socio> socios = new ArrayList<Socio>();
		for (Usuario usuario : this.controlador.getClub().getUsuarios()) {
			if (usuario instanceof Socio) {
				socios.add((Socio) usuario);
			}
		}
		return socios;
	}

	public List<Instalacion> consultarInstalaciones(Disciplina disciplina) {
		String nombre = disciplina == null ? null : disciplina.getNombre();
		return this.gestor.consultarInstalaciones(this.controlador.getUsuario(), nombre);
	}

	public List<Inscripcion> consultarRanking(Disciplina disciplina) throws ClubException {
		return this.gestor.consultarRanking(this.controlador.getUsuario(), disciplina.getNombre());
	}

	// Acciones

	public Inscripcion inscribir(Socio socio, Disciplina disciplina, Nivel nivel) throws ClubException {
		return this.gestor.inscribirEnAcademia(this.controlador.getUsuario(), socio.getSocioID(),
				disciplina.getNombre(), nivel.name());
	}
}
