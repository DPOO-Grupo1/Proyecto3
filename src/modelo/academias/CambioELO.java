package modelo.academias;

import java.time.LocalDate;

/**
 * Un cambio del ELO de una inscripción después de un partido de práctica.
 * Con la lista de cambios se dibuja la evolución del ELO del jugador.
 */
public class CambioELO {

	private LocalDate fecha;
	private String idPartido;
	private int eloAntes;
	private int eloDespues;

	public CambioELO(LocalDate fecha, String idPartido, int eloAntes, int eloDespues) {
		this.fecha = fecha;
		this.idPartido = idPartido;
		this.eloAntes = eloAntes;
		this.eloDespues = eloDespues;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public String getIdPartido() {
		return idPartido;
	}

	public int getEloAntes() {
		return eloAntes;
	}

	public int getEloDespues() {
		return eloDespues;
	}

	/**
	 * Puntos ganados (positivo) o perdidos (negativo) en el partido.
	 */
	public int getDiferencia() {
		return eloDespues - eloAntes;
	}

	@Override
	public String toString() {
		return fecha + " (" + idPartido + "): " + eloAntes + " -> " + eloDespues;
	}
}
