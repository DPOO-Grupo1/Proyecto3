package modelo.deportes;

import java.util.ArrayList;
import java.util.List;

import modelo.partidos.Estadistica;

/**
 * Deporte de conjunto (fútbol, baloncesto, voleibol).
 * Sus reglas (puntos, empates, mínimo de habilitados) son atributos.
 */
public class DeporteEquipo {

	private String nombre;
	private int minimoHabilitados;
	private int puntosVictoria;
	private int puntosEmpate;
	private int puntosDerrota;
	private boolean admiteEmpate;
	private boolean marcadorPorSets;
	// Posiciones que existen en el deporte (HU-A04); si está vacía no se revisa
	private List<String> posiciones;

	public DeporteEquipo(String nombre, int minimoHabilitados, int puntosVictoria, int puntosEmpate,
			int puntosDerrota, boolean admiteEmpate, boolean marcadorPorSets) {
		this.nombre = nombre;
		this.minimoHabilitados = minimoHabilitados;
		this.puntosVictoria = puntosVictoria;
		this.puntosEmpate = puntosEmpate;
		this.puntosDerrota = puntosDerrota;
		this.admiteEmpate = admiteEmpate;
		this.marcadorPorSets = marcadorPorSets;
		this.posiciones = new ArrayList<String>();
	}

	public String getNombre() {
		return nombre;
	}

	public int getMinimoHabilitados() {
		return minimoHabilitados;
	}

	public int getPuntosVictoria() {
		return puntosVictoria;
	}

	public int getPuntosEmpate() {
		return puntosEmpate;
	}

	public int getPuntosDerrota() {
		return puntosDerrota;
	}

	public boolean isAdmiteEmpate() {
		return admiteEmpate;
	}

	public boolean isMarcadorPorSets() {
		return marcadorPorSets;
	}

	/**
	 * Puntos que da un resultado según el marcador propio y el del rival.
	 */
	public int puntosPara(int propios, int rival) {
		if (propios > rival) {
			return puntosVictoria;
		}
		if (propios == rival) {
			return puntosEmpate;
		}
		return puntosDerrota;
	}

	/**
	 * Revisa que la estadística sea de este deporte.
	 */
	/**
	 * El motivo por el que un marcador no sirve en este deporte, o null si sirve.
	 * No hay negativos, solo el fútbol admite empates y por sets se gana 3-0, 3-1 o 3-2.
	 */
	public String motivoMarcadorInvalido(int local, int visitante) {
		if (local < 0 || visitante < 0) {
			return "El marcador no admite valores negativos";
		}
		if (local == visitante && !admiteEmpate) {
			return "En " + nombre + " no hay empates";
		}
		if (marcadorPorSets) {
			int ganador = Math.max(local, visitante);
			int perdedor = Math.min(local, visitante);
			if (ganador != 3 || perdedor > 2) {
				return "En " + nombre + " el marcador debe ser 3-0, 3-1 o 3-2";
			}
		}
		return null;
	}

	public List<String> getPosiciones() {
		return posiciones;
	}

	public void setPosiciones(List<String> posiciones) {
		this.posiciones = posiciones;
	}

	public boolean admitePosicion(String posicion) {
		if (posiciones.isEmpty()) {
			return true;
		}
		for (String valida : posiciones) {
			if (valida.equalsIgnoreCase(posicion)) {
				return true;
			}
		}
		return false;
	}

	public boolean admiteEstadistica(Estadistica estadistica) {
		return nombre.equalsIgnoreCase(estadistica.getNombreDeporte());
	}

	@Override
	public String toString() {
		return nombre;
	}
}
