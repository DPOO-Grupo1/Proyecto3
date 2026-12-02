package presentacion.deportes;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import excepciones.DatoInvalidoException;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Estadistica;
import modelo.partidos.EstadisticaBaloncesto;
import modelo.partidos.EstadisticaFutbol;
import modelo.partidos.EstadisticaVoleibol;
import modelo.partidos.Partido;
import presentacion.PFormulario;

/**
 * Formulario para la estadística de un jugador en un partido. Los campos dependen del deporte:
 * goles, asistencias y tarjetas en fútbol; puntos y rebotes en baloncesto; aces y bloqueos en voleibol.
 * Lo usan el administrador (partidos oficiales) y el entrenador (partidos internos).
 */
@SuppressWarnings("serial")
public class PEstadistica extends PFormulario {

	private String deporte;
	private JComboBox<JugadorEquipo> cJugador;
	private JTextField tDato1;
	private JTextField tDato2;
	private JTextField tAmarillas;
	private JTextField tRojas;

	public PEstadistica(String deporte, List<JugadorEquipo> jugadores) {
		this.deporte = deporte;
		this.cJugador = new JComboBox<JugadorEquipo>();
		for (JugadorEquipo jugador : jugadores) {
			this.cJugador.addItem(jugador);
		}
		this.agregar("Jugador", this.cJugador);

		this.tDato1 = new JTextField("0", 4);
		this.tDato2 = new JTextField("0", 4);
		if (this.esFutbol()) {
			this.tAmarillas = new JTextField("0", 4);
			this.tRojas = new JTextField("0", 4);
			this.agregar("Goles", this.tDato1);
			this.agregar("Asistencias", this.tDato2);
			this.agregar("Tarjetas amarillas (0 a 2)", this.tAmarillas);
			this.agregar("Tarjetas rojas (0 o 1)", this.tRojas);
		} else if (deporte.equalsIgnoreCase(EstadisticaBaloncesto.DEPORTE)) {
			this.agregar("Puntos", this.tDato1);
			this.agregar("Rebotes", this.tDato2);
		} else {
			this.agregar("Aces", this.tDato1);
			this.agregar("Bloqueos", this.tDato2);
		}
	}

	private boolean esFutbol() {
		return this.deporte.equalsIgnoreCase(EstadisticaFutbol.DEPORTE);
	}

	/**
	 * Los jugadores que pueden jugar el partido. Así no se ofrece un suspendido o inactivo;
	 * el gestor de todas formas lo vuelve a revisar.
	 */
	public static List<JugadorEquipo> habilitados(List<JugadorEquipo> jugadores, Partido partido) {
		List<JugadorEquipo> habilitados = new ArrayList<JugadorEquipo>();
		for (JugadorEquipo jugador : jugadores) {
			if (jugador.estaHabilitadoPara(partido)) {
				habilitados.add(jugador);
			}
		}
		return habilitados;
	}

	public JugadorEquipo getJugador() {
		return (JugadorEquipo) this.cJugador.getSelectedItem();
	}

	/**
	 * Arma la estadística con los datos del formulario.
	 */
	public Estadistica crearEstadistica() throws DatoInvalidoException {
		JugadorEquipo jugador = this.getJugador();
		int dato1 = this.leerNoNegativo(this.tDato1);
		int dato2 = this.leerNoNegativo(this.tDato2);
		if (this.esFutbol()) {
			int amarillas = this.leerNoNegativo(this.tAmarillas);
			int rojas = this.leerNoNegativo(this.tRojas);
			if (amarillas > 2 || rojas > 1) {
				throw new DatoInvalidoException("Un jugador puede tener máximo 2 amarillas y 1 roja en un partido");
			}
			return new EstadisticaFutbol(jugador, dato1, dato2, amarillas, rojas);
		}
		if (this.deporte.equalsIgnoreCase(EstadisticaBaloncesto.DEPORTE)) {
			return new EstadisticaBaloncesto(jugador, dato1, dato2);
		}
		return new EstadisticaVoleibol(jugador, dato1, dato2);
	}

	private int leerNoNegativo(JTextField campo) throws DatoInvalidoException {
		int valor = PFormulario.leerEntero(campo, "Cada dato");
		if (valor < 0) {
			throw new DatoInvalidoException("Los datos de la estadística no pueden ser negativos");
		}
		return valor;
	}
}
