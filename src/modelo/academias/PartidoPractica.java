package modelo.academias;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import excepciones.DatoInvalidoException;
import excepciones.EstadoInvalidoException;
import excepciones.PermisoDenegadoException;
import excepciones.ReglaDeportivaException;
import modelo.usuarios.Entrenador;
import modelo.usuarios.Socio;
import modelo.usuarios.Usuario;

/**
 * Partido de práctica jugado sobre una reserva de instalación.
 * Registra a los participantes, valida y guarda estadísticas y actualiza el ELO (RF9, RF10).
 */
public class PartidoPractica {

	private String id;
	private Reserva reserva;
	private List<Socio> participantes;
	private boolean cancelado;
	private boolean jugado;
	private Socio ganador;
	private Map<Socio, EstadisticaPractica> estadisticas;

	public PartidoPractica(String id, Reserva reserva) {
		this(id, reserva, new ArrayList<Socio>());
	}

	public PartidoPractica(String id, Reserva reserva, List<Socio> participantes) {
		this.id = id;
		this.reserva = reserva;
		this.participantes = new ArrayList<Socio>(participantes);
		this.cancelado = false;
		this.jugado = false;
		this.ganador = null;
		this.estadisticas = new HashMap<Socio, EstadisticaPractica>();
		if (reserva != null) {
			reserva.setPartido(this);
		}
	}

	public String getId() {
		return id;
	}

	public Reserva getReserva() {
		return reserva;
	}

	public List<Socio> getParticipantes() {
		return participantes;
	}

	public void agregarParticipante(Socio socio) {
		if (socio != null && !participantes.contains(socio)) {
			participantes.add(socio);
		}
	}

	public boolean tieneParticipante(Socio socio) {
		return participantes.contains(socio);
	}

	public boolean estaCancelado() {
		return cancelado;
	}

	public boolean isJugado() {
		return jugado;
	}

	public Socio getGanador() {
		return ganador;
	}

	public Map<Socio, EstadisticaPractica> getEstadisticas() {
		return estadisticas;
	}

	public EstadisticaPractica getEstadistica(Socio socio) {
		return estadisticas.get(socio);
	}

	/**
	 * Se cancela automáticamente si la reserva asociada se cancela (RF8).
	 */
	public void cancelar() {
		this.cancelado = true;
	}

	/**
	 * Registra el resultado y estadísticas del partido de práctica (RF10 y HU-T10).
	 * Solo lo registra un entrenador. Valida permisos, disciplina, coherencia de marcador y actualiza el ELO de los participantes.
	 */
	public void registrarResultado(Usuario quienRegistra, Map<Socio, EstadisticaPractica> stats)
			throws EstadoInvalidoException, PermisoDenegadoException, ReglaDeportivaException, DatoInvalidoException {
		if (cancelado) {
			throw new EstadoInvalidoException("No se pueden registrar estadísticas en un partido cancelado");
		}
		if (jugado) {
			throw new EstadoInvalidoException("El resultado del partido ya fue registrado previamente: solo se registra una vez");
		}
		// HU-T10: el resultado es un dato oficial, lo registra el entrenador y no los jugadores
		if (!(quienRegistra instanceof Entrenador)) {
			throw new PermisoDenegadoException("Solo un entrenador puede registrar el resultado de un partido de práctica");
		}
		if (stats == null || stats.isEmpty()) {
			throw new DatoInvalidoException("Debe ingresar las estadísticas de los participantes");
		}
		for (Socio participante : participantes) {
			if (!stats.containsKey(participante)) {
				throw new DatoInvalidoException("Falta registrar la estadística del participante " + participante.getLogin());
			}
		}

		Disciplina disciplina = reserva != null && reserva.getInstalacion() != null
				? reserva.getInstalacion().getDisciplina() : null;

		Socio posibleGanador = null;
		int maxSets = -1;
		boolean empateSets = false;

		for (Socio socio : stats.keySet()) {
			EstadisticaPractica stat = stats.get(socio);

			if (!tieneParticipante(socio)) {
				throw new ReglaDeportivaException("El socio '" + socio.getLogin() + "' no es participante de este partido");
			}

			// Validar que la disciplina admita este tipo de estadística (RF10, EP10.2a)
			if (disciplina != null && !disciplina.admiteEstadistica(stat)) {
				throw new ReglaDeportivaException("La estadística ingresada no corresponde a la disciplina "
						+ disciplina.getNombre());
			}

			// Validar no negativos (EP10.2d)
			if (stat.getSetsGanados() < 0) {
				throw new DatoInvalidoException("Los sets ganados no pueden ser negativos");
			}
			if (stat instanceof EstadisticaTenisPadel) {
				EstadisticaTenisPadel etp = (EstadisticaTenisPadel) stat;
				if (etp.getGamesGanados() < 0 || etp.getAces() < 0 || etp.getErroresNoForzados() < 0) {
					throw new DatoInvalidoException("Los valores de games, aces y errores no forzados no pueden ser negativos");
				}
			} else if (stat instanceof EstadisticaTenisMesa) {
				EstadisticaTenisMesa etm = (EstadisticaTenisMesa) stat;
				if (etm.getPuntosTotales() < 0) {
					throw new DatoInvalidoException("Los puntos totales no pueden ser negativos");
				}
			}
		}

		// Calcular ganador por sets (en dobles: pareja 1 = 0 y 1, pareja 2 = 2 y 3)
		if (participantes.size() == 4) {
			Socio p0 = participantes.get(0);
			Socio p1 = participantes.get(1);
			Socio p2 = participantes.get(2);
			Socio p3 = participantes.get(3);
			int setsP1 = stats.get(p0).getSetsGanados();
			int setsP2 = stats.get(p2).getSetsGanados();
			if (setsP1 != stats.get(p1).getSetsGanados() || setsP2 != stats.get(p3).getSetsGanados()) {
				throw new ReglaDeportivaException(
						"Marcador incoherente: los compañeros de una pareja en dobles deben tener los mismos sets ganados");
			}
			if (setsP1 == setsP2) {
				throw new ReglaDeportivaException(
						"Marcador incoherente: en partidos de academia debe haber una pareja ganadora y no puede haber empate en sets");
			}
			posibleGanador = setsP1 > setsP2 ? p0 : p2;
			verificarMarcador(disciplina, Math.max(setsP1, setsP2), Math.min(setsP1, setsP2));
		} else {
			for (Socio socio : stats.keySet()) {
				int sets = stats.get(socio).getSetsGanados();
				if (sets > maxSets) {
					maxSets = sets;
					posibleGanador = socio;
					empateSets = false;
				} else if (sets == maxSets) {
					empateSets = true;
				}
			}
			if (empateSets || posibleGanador == null) {
				throw new ReglaDeportivaException(
						"Marcador incoherente: en partidos de academia debe haber un ganador y no puede haber empate en sets");
			}
			// El segundo con más sets es el máximo de los demás
			int setsSegundo = 0;
			for (Socio socio : stats.keySet()) {
				if (socio != posibleGanador) {
					setsSegundo = Math.max(setsSegundo, stats.get(socio).getSetsGanados());
				}
			}
			verificarMarcador(disciplina, maxSets, setsSegundo);
		}

		this.ganador = posibleGanador;
		this.estadisticas = new HashMap<Socio, EstadisticaPractica>(stats);
		this.jugado = true;

		if (reserva != null) {
			reserva.setEstado(EstadoReserva.FINALIZADA);
		}

		// Actualizar ELO de los participantes en la disciplina (RF10, EP10.1) y guardar el cambio en su historial
		LocalDate fecha = reserva != null ? reserva.getFecha() : null;
		if (disciplina != null && participantes.size() == 2) {
			Socio s1 = participantes.get(0);
			Socio s2 = participantes.get(1);
			Inscripcion ins1 = s1.getInscripcion(disciplina);
			Inscripcion ins2 = s2.getInscripcion(disciplina);
			if (ins1 != null && ins2 != null) {
				int eloPrevio1 = ins1.getPuntajeELO();
				int eloPrevio2 = ins2.getPuntajeELO();
				ins1.actualizarELO(eloPrevio2, s1 == ganador, fecha, id);
				ins2.actualizarELO(eloPrevio1, s2 == ganador, fecha, id);
			}
		} else if (disciplina != null && participantes.size() == 4) {
			// En dobles se usa el promedio ELO de la pareja rival
			Inscripcion ins0 = participantes.get(0).getInscripcion(disciplina);
			Inscripcion ins1 = participantes.get(1).getInscripcion(disciplina);
			Inscripcion ins2 = participantes.get(2).getInscripcion(disciplina);
			Inscripcion ins3 = participantes.get(3).getInscripcion(disciplina);
			if (ins0 != null && ins1 != null && ins2 != null && ins3 != null) {
				int eloPareja1 = (int) Math.round((ins0.getPuntajeELO() + ins1.getPuntajeELO()) / 2.0);
				int eloPareja2 = (int) Math.round((ins2.getPuntajeELO() + ins3.getPuntajeELO()) / 2.0);
				boolean ganoPareja1 = (ganador == participantes.get(0));
				ins0.actualizarELO(eloPareja2, ganoPareja1, fecha, id);
				ins1.actualizarELO(eloPareja2, ganoPareja1, fecha, id);
				ins2.actualizarELO(eloPareja1, !ganoPareja1, fecha, id);
				ins3.actualizarELO(eloPareja1, !ganoPareja1, fecha, id);
			}
		}

		// Conectar el partido en el historial de las inscripciones (RF11)
		if (disciplina != null) {
			for (Socio p : participantes) {
				Inscripcion ins = p.getInscripcion(disciplina);
				if (ins != null && !ins.getPartidos().contains(this)) {
					ins.agregarPartido(this);
				}
			}
		}
	}

	/**
	 * HU-T10: el ganador llega exactamente a los sets para ganar y el perdedor se queda por debajo.
	 * Por ejemplo, en tenis (al mejor de 3) sirven 2-0 y 2-1, pero no 1-0, 3-0 ni 2-2.
	 */
	private void verificarMarcador(Disciplina disciplina, int setsGanador, int setsPerdedor)
			throws ReglaDeportivaException {
		if (disciplina == null) {
			return;
		}
		int paraGanar = disciplina.getSetsParaGanar();
		if (setsGanador != paraGanar || setsPerdedor >= paraGanar) {
			throw new ReglaDeportivaException("Marcador imposible " + setsGanador + "-" + setsPerdedor + ": en "
					+ disciplina.getNombre() + " se juega al mejor de " + (2 * paraGanar - 1) + " y el ganador llega a "
					+ paraGanar + " sets");
		}
	}

	public void setCancelado(boolean cancelado) {
		this.cancelado = cancelado;
	}

	public void setJugado(boolean jugado) {
		this.jugado = jugado;
	}

	public void setGanador(Socio ganador) {
		this.ganador = ganador;
	}

	public void agregarEstadistica(Socio socio, EstadisticaPractica stat) {
		if (socio != null && stat != null) {
			this.estadisticas.put(socio, stat);
		}
	}

	@Override
	public String toString() {
		String res = "Partido " + id;
		if (cancelado) {
			res += " (cancelado)";
		} else if (jugado) {
			res += " (finalizado, ganador: " + (ganador != null ? ganador.getLogin() : "-") + ")";
		} else {
			res += " (programado)";
		}
		return res;
	}
}
