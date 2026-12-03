package logica;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import excepciones.CupoExcedidoException;
import excepciones.DatoInvalidoException;
import excepciones.DuplicadoException;
import excepciones.EstadoInvalidoException;
import excepciones.JugadorNoHabilitadoException;
import excepciones.NoEncontradoException;
import excepciones.PermisoDenegadoException;
import excepciones.ReglaDeportivaException;
import modelo.competencias.Competencia;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.deportes.Suspension;
import modelo.partidos.Estadistica;
import modelo.partidos.EstadisticaBaloncesto;
import modelo.partidos.EstadisticaFutbol;
import modelo.partidos.EstadisticaVoleibol;
import modelo.partidos.Partido;
import modelo.partidos.PartidoCompetencia;
import modelo.partidos.PartidoInterno;
import modelo.competencias.ParticipanteCompetencia;
import modelo.usuarios.Administrador;
import modelo.usuarios.Empleado;
import modelo.usuarios.Entrenador;
import modelo.usuarios.Socio;
import modelo.usuarios.Usuario;

/**
 * Maneja los equipos, jugadores, partidos internos, estadísticas y suspensiones.
 * Cubre RF1, RF12, RF13, RF14, RF22, RF23 y RF24.
 */
public class GestorDeportes extends Gestor {

	public GestorDeportes(Club club) {
		super(club);
	}

	// RF22: crear equipos
	/**
	 * RF22. Crea un equipo sin jugadores. Solo el administrador.
	 * Se rechaza si ya hay un equipo con ese nombre o si el cupo es menor
	 * al mínimo de habilitados del deporte.
	 */
	public Equipo crearEquipo(Usuario quien, String nombre, DeporteEquipo deporte, Categoria categoria, int cupo)
			throws PermisoDenegadoException, DuplicadoException, CupoExcedidoException, DatoInvalidoException {
		verificarAdministrador(quien);

		if (nombre == null || nombre.trim().isEmpty() || deporte == null || categoria == null) {
			throw new DatoInvalidoException("Faltan datos del equipo: nombre, deporte y categoría son obligatorios");
		}
		if (club.existeEquipo(nombre)) {
			throw new DuplicadoException("Ya existe un equipo llamado '" + nombre + "'");
		}
		if (cupo < deporte.getMinimoHabilitados()) {
			throw new CupoExcedidoException("El cupo (" + cupo + ") es menor al mínimo de habilitados de "
					+ deporte.getNombre() + " (" + deporte.getMinimoHabilitados() + ")");
		}

		Equipo equipo = new Equipo(nombre, deporte, categoria, cupo);
		club.agregarEquipo(equipo);
		notificar("crearEquipo");
		return equipo;
	}

	/**
	 * RF22. Le asigna un entrenador a un equipo. Solo el administrador.
	 */
	public void asignarEntrenador(Usuario quien, String nombreEquipo, int idEntrenador)
			throws PermisoDenegadoException, NoEncontradoException {
		verificarAdministrador(quien);

		Equipo equipo = club.buscarEquipo(nombreEquipo);
		Empleado empleado = club.buscarEmpleado(idEntrenador);
		if (!(empleado instanceof Entrenador)) {
			throw new NoEncontradoException("El empleado " + idEntrenador + " no es entrenador");
		}

		equipo.setEntrenador((Entrenador) empleado);
		notificar("asignarEntrenador");
	}

	// RF23: inscribir jugadores
	/**
	 * RF23. Inscribe a un socio en un equipo con número y posición. Solo el administrador.
	 * Revisa que el equipo esté activo y tenga cupo, que la edad sirva para la categoría,
	 * que el socio no esté en otro equipo del mismo deporte y que el número esté libre.
	 */
	public JugadorEquipo inscribirJugador(Usuario quien, String socioID, String nombreEquipo, int numero,
			String posicion) throws PermisoDenegadoException, NoEncontradoException, DatoInvalidoException,
			EstadoInvalidoException, CupoExcedidoException, ReglaDeportivaException, DuplicadoException {
		verificarAdministrador(quien);

		Socio socio = club.buscarSocio(socioID);
		Equipo equipo = club.buscarEquipo(nombreEquipo);

		if (numero <= 0) {
			throw new DatoInvalidoException("El número de camiseta debe ser mayor a 0");
		}
		if (!equipo.estaActivo()) {
			throw new EstadoInvalidoException("El equipo " + equipo.getNombre() + " está inactivo");
		}
		if (posicion == null || !equipo.getDeporte().admitePosicion(posicion)) {
			throw new DatoInvalidoException("La posición '" + posicion + "' no existe en "
					+ equipo.getDeporte().getNombre() + ". Las posiciones son: " + equipo.getDeporte().getPosiciones());
		}
		if (!equipo.tieneCupo()) {
			throw new CupoExcedidoException("El equipo " + equipo.getNombre() + " tiene el cupo lleno ("
					+ equipo.getCupoMaximo() + " jugadores activos)");
		}
		Categoria categoria = equipo.getCategoria();
		if (!categoria.admite(socio, club.getFechaActual())) {
			throw new ReglaDeportivaException("La edad de " + socio.getNombreCompleto()
					+ " no corresponde a la categoría " + categoria.getNombre());
		}
		if (socio.juegaEnDeporte(equipo.getDeporte())) {
			throw new ReglaDeportivaException(socio.getNombreCompleto() + " ya juega en otro equipo de "
					+ equipo.getDeporte().getNombre());
		}
		if (!equipo.numeroDisponible(numero)) {
			throw new DuplicadoException("El número " + numero + " ya está en uso en " + equipo.getNombre());
		}

		JugadorEquipo jugador = new JugadorEquipo(socio, equipo, numero, posicion);
		equipo.agregarJugador(jugador);
		socio.agregarParticipacion(jugador);
		notificar("inscribirJugador");
		return jugador;
	}

	// RF24: bajas
	/**
	 * RF24. Da de baja un equipo que no tenga partidos pendientes. Solo el administrador.
	 * Sus jugadores quedan inactivos, pero no se borra nada.
	 */
	public void darDeBajaEquipo(Usuario quien, String nombreEquipo)
			throws PermisoDenegadoException, NoEncontradoException, EstadoInvalidoException {
		verificarAdministrador(quien);

		Equipo equipo = club.buscarEquipo(nombreEquipo);

		if (!equipo.estaActivo()) {
			throw new EstadoInvalidoException("El equipo " + equipo.getNombre() + " ya está inactivo");
		}
		if (tieneCompromisosPendientes(equipo)) {
			throw new EstadoInvalidoException("El equipo " + equipo.getNombre()
					+ " tiene partidos sin jugar, internos o de competencia");
		}
		List<String> enCurso = competenciasEnCursoDe(equipo, null);
		if (!enCurso.isEmpty()) {
			throw new EstadoInvalidoException("El equipo " + equipo.getNombre()
					+ " está inscrito en competencias en curso: " + enCurso);
		}

		equipo.desactivar();
		notificar("darDeBajaEquipo");
	}

	/**
	 * RF24. Retira a un jugador de un equipo y deja libre su número. Solo el administrador.
	 */
	public void retirarJugador(Usuario quien, String nombreEquipo, int numero)
			throws PermisoDenegadoException, NoEncontradoException, EstadoInvalidoException {
		verificarAdministrador(quien);

		Equipo equipo = club.buscarEquipo(nombreEquipo);
		// Solo se buscan los activos: uno que ya fue dado de baja no se encuentra
		JugadorEquipo jugador = equipo.buscarJugador(numero);
		List<String> enCurso = competenciasEnCursoDe(equipo, jugador);
		if (!enCurso.isEmpty()) {
			throw new EstadoInvalidoException(jugador.getSocio().getNombreCompleto()
					+ " está en la nómina de competencias en curso: " + enCurso);
		}

		jugador.desactivar();
		notificar("retirarJugador");
	}

	// RF12: programar partidos internos
	/**
	 * RF12. Programa un partido interno. Solo un entrenador.
	 * Los dos equipos deben ser distintos, estar activos, ser del mismo deporte y categoría
	 * y tener el mínimo de habilitados. La fecha tiene que ser futura.
	 */
	public PartidoInterno programarPartidoInterno(Usuario quien, String nombreLocal, String nombreVisitante,
			LocalDate fecha, String proposito) throws PermisoDenegadoException, NoEncontradoException,
			EstadoInvalidoException, ReglaDeportivaException, DatoInvalidoException {
		verificarEntrenador(quien);

		Equipo local = club.buscarEquipo(nombreLocal);
		Equipo visitante = club.buscarEquipo(nombreVisitante);

		if (local == visitante) {
			throw new ReglaDeportivaException("Un partido interno enfrenta a dos equipos distintos");
		}
		if (!local.estaActivo()) {
			throw new EstadoInvalidoException("El equipo " + local.getNombre() + " está inactivo");
		}
		if (!visitante.estaActivo()) {
			throw new EstadoInvalidoException("El equipo " + visitante.getNombre() + " está inactivo");
		}
		if (local.getDeporte() != visitante.getDeporte()) {
			throw new ReglaDeportivaException("Los equipos son de deportes distintos ("
					+ local.getDeporte().getNombre() + " y " + visitante.getDeporte().getNombre() + ")");
		}
		if (local.getCategoria() != visitante.getCategoria()) {
			throw new ReglaDeportivaException("Los equipos son de categorías distintas ("
					+ local.getCategoria().getNombre() + " y " + visitante.getCategoria().getNombre() + ")");
		}
		if (!fecha.isAfter(club.getFechaActual())) {
			throw new DatoInvalidoException("La fecha " + fecha + " no es futura (hoy es " + club.getFechaActual() + ")");
		}

		// El partido se crea antes de contar habilitados porque las suspensiones dependen del partido.
		// Solo se agrega al club si pasa, así que un rechazo no gasta un id.
		PartidoInterno partido = new PartidoInterno(club.siguienteIdPartido(), fecha, local, visitante, proposito);
		verificarMinimoHabilitados(local, partido);
		verificarMinimoHabilitados(visitante, partido);

		// El entrenador que lo programa queda a cargo (HU-T06)
		partido.setEntrenador((Entrenador) quien);
		club.agregarPartidoInterno(partido);
		notificar("programarPartidoInterno");
		return partido;
	}

	// RF13 y RF14: resultados, estadísticas y tarjetas
	/**
	 * RF13. Registra el marcador de un partido interno (en voleibol es por sets). Solo un entrenador.
	 * No se puede registrar dos veces, ni con marcadores negativos, ni empates si el deporte no los admite.
	 * Al final se cumplen las suspensiones de los que no pudieron jugar.
	 */
	public void registrarResultadoInterno(Usuario quien, PartidoInterno partido, int local, int visitante)
			throws PermisoDenegadoException, EstadoInvalidoException, DatoInvalidoException,
			ReglaDeportivaException {
		verificarEntrenador(quien);

		if (partido.getEntrenador() != null && partido.getEntrenador() != quien) {
			throw new PermisoDenegadoException("Solo " + partido.getEntrenador().getNombreCompleto()
					+ ", que programó el partido #" + partido.getId() + ", puede registrar su resultado");
		}
		if (partido.isJugado()) {
			throw new EstadoInvalidoException("El resultado del partido #" + partido.getId() + " ya fue registrado");
		}
		verificarYaDisputado(partido);
		if (local < 0 || visitante < 0) {
			throw new DatoInvalidoException("El marcador no admite valores negativos");
		}
		String motivo = partido.getLocal().getDeporte().motivoMarcadorInvalido(local, visitante);
		if (motivo != null) {
			throw new ReglaDeportivaException(motivo);
		}

		partido.registrarResultado(local, visitante);
		cumplirSuspensiones(partido);
		notificar("registrarResultadoInterno");
	}

	/**
	 * RF13 y RF14. Registra la estadística de un jugador en un partido interno. Solo un entrenador.
	 * El jugador debe ser de uno de los dos equipos y estar habilitado, y la estadística
	 * debe ser del deporte del partido. En fútbol se revisan las tarjetas.
	 */
	public void registrarEstadistica(Usuario quien, PartidoInterno partido, JugadorEquipo jugador,
			Estadistica estadistica) throws PermisoDenegadoException, DatoInvalidoException,
			ReglaDeportivaException, JugadorNoHabilitadoException, DuplicadoException, EstadoInvalidoException {
		verificarEntrenador(quien);

		if (estadistica.getJugador() != jugador) {
			throw new DatoInvalidoException("La estadística no corresponde a " + jugador.getSocio().getNombreCompleto());
		}
		verificarEstadistica(partido, jugador, estadistica);
		Equipo equipo = jugador.getEquipo();
		if (!partido.participa(equipo)) {
			throw new ReglaDeportivaException(jugador.getSocio().getNombreCompleto() + " no es de los equipos que disputan el partido #"
					+ partido.getId());
		}
		String motivoNoHabilitado = jugador.motivoNoHabilitadoPara(partido);
		if (motivoNoHabilitado != null) {
			throw new JugadorNoHabilitadoException(motivoNoHabilitado);
		}
		DeporteEquipo deporte = equipo.getDeporte();
		if (!deporte.admiteEstadistica(estadistica)) {
			throw new ReglaDeportivaException("La estadística es de " + estadistica.getNombreDeporte()
					+ " y el partido es de " + deporte.getNombre());
		}
		if (partido.tieneEstadisticaDe(jugador)) {
			throw new DuplicadoException(jugador.getSocio().getNombreCompleto() + " ya tiene estadística en el partido #"
					+ partido.getId());
		}

		partido.agregarEstadistica(estadistica);
		// RF14: una roja o dos amarillas suspenden para el siguiente partido interno.
		if (estadistica instanceof EstadisticaFutbol) {
			String motivo = ((EstadisticaFutbol) estadistica).motivoSuspension();
			if (motivo != null) {
				jugador.agregarSuspension(new Suspension(motivo, partido));
			}
		}
		notificar("registrarEstadistica");
	}

	// HU-T05: alineación

	/**
	 * HU-T05. Define la alineación de un equipo para un partido interno u oficial que no se ha jugado.
	 * La define el entrenador del equipo, el entrenador a cargo del partido o el administrador. Cada jugador debe ser del equipo, estar activo,
	 * no estar suspendido para ese partido y, si es oficial, estar en la nómina.
	 */
	public void definirAlineacion(Usuario quien, Partido partido, Equipo equipo, List<JugadorEquipo> jugadores)
			throws PermisoDenegadoException, EstadoInvalidoException, ReglaDeportivaException,
			JugadorNoHabilitadoException, DatoInvalidoException {
		if (!(quien instanceof Administrador) && equipo.getEntrenador() != quien && partido.getEntrenador() != quien) {
			throw new PermisoDenegadoException("Solo el entrenador de " + equipo.getNombre()
					+ ", el entrenador a cargo del partido o el administrador definen su alineación");
		}
		if (partido.isJugado()) {
			throw new EstadoInvalidoException("El partido #" + partido.getId() + " ya se jugó");
		}
		if (!partido.participa(equipo)) {
			throw new ReglaDeportivaException(equipo.getNombre() + " no juega el partido #" + partido.getId());
		}
		if (jugadores.isEmpty()) {
			throw new DatoInvalidoException("La alineación debe tener al menos un jugador");
		}
		List<JugadorEquipo> revisados = new ArrayList<JugadorEquipo>();
		for (JugadorEquipo jugador : jugadores) {
			String nombre = jugador.getSocio().getNombreCompleto();
			if (jugador.getEquipo() != equipo) {
				throw new ReglaDeportivaException(nombre + " no es de " + equipo.getNombre());
			}
			if (revisados.contains(jugador)) {
				throw new DatoInvalidoException(nombre + " está repetido en la alineación");
			}
			String motivo = jugador.motivoNoHabilitadoPara(partido);
			if (motivo != null) {
				throw new JugadorNoHabilitadoException(motivo);
			}
			if (!partido.estaEnNomina(jugador)) {
				throw new JugadorNoHabilitadoException(nombre + " no está en la nómina inscrita para la competencia");
			}
			revisados.add(jugador);
		}

		partido.definirAlineacion(equipo, revisados);
		notificar("definirAlineacion");
	}

	// RF1: información deportiva
	/**
	 * RF1. Devuelve los equipos en que juega o jugó el socio que consulta.
	 */
	public List<JugadorEquipo> consultarInformacion(Usuario quien) throws PermisoDenegadoException {
		verificarSocio(quien);
		Socio socio = (Socio) quien;
		return socio.getParticipaciones();
	}

	/**
	 * RF1. Devuelve los partidos del equipo de una de las participaciones del socio.
	 * Un socio no puede consultar la de otro.
	 */
	public List<Partido> consultarPartidosDe(Usuario quien, JugadorEquipo jugador) throws PermisoDenegadoException {
		verificarSocio(quien);
		if (jugador.getSocio() != quien) {
			throw new PermisoDenegadoException("Un socio solo consulta su propia información deportiva");
		}

		return club.getPartidosDe(jugador.getEquipo());
	}

	// HU-S10: resultados de mi equipo y mis estadísticas

	public static final String[] RESUMEN = { "Partidos jugados", "Ganados", "Empatados", "Perdidos", "A favor",
			"En contra" };

	/**
	 * HU-S10. Resumen de los partidos jugados del equipo del socio: jugados, ganados, empatados,
	 * perdidos, marcador a favor y en contra. Un equipo sin partidos da ceros.
	 */
	public Map<String, Integer> consultarResumenEquipo(Usuario quien, JugadorEquipo participacion)
			throws PermisoDenegadoException {
		verificarPropia(quien, participacion);
		Equipo equipo = participacion.getEquipo();
		int[] valores = new int[RESUMEN.length];
		for (Partido partido : club.getPartidosDe(equipo)) {
			if (partido.isJugado()) {
				int propios = partido.getMarcadorDe(equipo);
				int rival = partido.getMarcadorRivalDe(equipo);
				valores[0]++;
				if (propios > rival) {
					valores[1]++;
				} else if (propios == rival) {
					valores[2]++;
				} else {
					valores[3]++;
				}
				valores[4] += propios;
				valores[5] += rival;
			}
		}
		Map<String, Integer> resumen = new LinkedHashMap<String, Integer>();
		for (int i = 0; i < RESUMEN.length; i++) {
			resumen.put(RESUMEN[i], valores[i]);
		}
		return resumen;
	}

	/**
	 * HU-S10. Las estadísticas acumuladas del socio en su equipo, con los datos de su deporte.
	 */
	public Map<String, Integer> consultarMisEstadisticas(Usuario quien, JugadorEquipo participacion)
			throws PermisoDenegadoException {
		verificarPropia(quien, participacion);
		String[] nombres = consultarNombresDatos(participacion.getEquipo());
		Map<String, Integer> totales = new LinkedHashMap<String, Integer>();
		for (String nombre : nombres) {
			totales.put(nombre, 0);
		}
		for (Partido partido : club.getPartidosDe(participacion.getEquipo())) {
			Estadistica estadistica = partido.getEstadisticaDe(participacion);
			if (estadistica != null) {
				for (int i = 0; i < nombres.length; i++) {
					totales.put(nombres[i], totales.get(nombres[i]) + estadistica.getDato(i));
				}
			}
		}
		return totales;
	}

	// Un socio solo consulta los equipos a los que pertenece
	private void verificarPropia(Usuario quien, JugadorEquipo participacion) throws PermisoDenegadoException {
		verificarSocio(quien);
		if (participacion.getSocio() != quien) {
			throw new PermisoDenegadoException("Un socio solo consulta los equipos a los que pertenece");
		}
	}

	// Métodos privados
	private void verificarMinimoHabilitados(Equipo equipo, Partido partido) throws ReglaDeportivaException {
		int habilitados = equipo.contarHabilitadosPara(partido);
		int minimo = equipo.getDeporte().getMinimoHabilitados();
		if (habilitados < minimo) {
			throw new ReglaDeportivaException("El equipo " + equipo.getNombre() + " tiene " + habilitados
					+ " habilitados y " + equipo.getDeporte().getNombre() + " exige " + minimo + ": faltan "
					+ (minimo - habilitados));
		}
	}

	// RF14: los que tenían suspensión para este partido y no lo jugaron, ya la cumplieron.
	private void cumplirSuspensiones(PartidoInterno partido) {
		List<JugadorEquipo> jugadores = new ArrayList<JugadorEquipo>();
		jugadores.addAll(partido.getLocal().getJugadores());
		jugadores.addAll(partido.getVisitante().getJugadores());
		for (JugadorEquipo jugador : jugadores) {
			Suspension suspension = jugador.getSuspensionPendientePara(partido);
			if (suspension != null && !partido.tieneEstadisticaDe(jugador)) {
				suspension.cumplir(partido);
			}
		}
	}

	// Gráficas: la lógica calcula los datos y la interfaz solo los dibuja.
	// Filtro de partidos: si soloInternos es true, solo los internos; si no y hay competencia,
	// solo los de esa competencia; si no, todos.

	public static final String VICTORIAS = "Victorias";
	public static final String EMPATES = "Empates";
	public static final String DERROTAS = "Derrotas";

	/**
	 * Gráfica de pastel: cuántos partidos jugados ganó, empató y perdió el equipo.
	 */
	public Map<String, Integer> consultarResultados(Usuario quien, Equipo equipo, Competencia competencia,
			boolean soloInternos) {
		Map<String, Integer> resultados = new LinkedHashMap<String, Integer>();
		resultados.put(VICTORIAS, 0);
		resultados.put(EMPATES, 0);
		resultados.put(DERROTAS, 0);
		for (Partido partido : partidosDe(equipo, competencia, soloInternos)) {
			if (partido.isJugado()) {
				int propios = partido.getMarcadorDe(equipo);
				int rival = partido.getMarcadorRivalDe(equipo);
				String clave = DERROTAS;
				if (propios > rival) {
					clave = VICTORIAS;
				} else if (propios == rival) {
					clave = EMPATES;
				}
				resultados.put(clave, resultados.get(clave) + 1);
			}
		}
		return resultados;
	}

	/**
	 * Nombres de los datos de la estadística del deporte del equipo, en el orden de Estadistica.getDato.
	 */
	public String[] consultarNombresDatos(Equipo equipo) {
		String deporte = equipo.getDeporte().getNombre();
		if (deporte.equalsIgnoreCase(EstadisticaFutbol.DEPORTE)) {
			return EstadisticaFutbol.DATOS;
		}
		if (deporte.equalsIgnoreCase(EstadisticaBaloncesto.DEPORTE)) {
			return EstadisticaBaloncesto.DATOS;
		}
		if (deporte.equalsIgnoreCase(EstadisticaVoleibol.DEPORTE)) {
			return EstadisticaVoleibol.DATOS;
		}
		return new String[0];
	}

	/**
	 * Gráfica de barras: el total de un dato (goles, puntos, aces...) de cada jugador activo del equipo.
	 * Los jugadores sin estadísticas aparecen con 0.
	 */
	public Map<String, Integer> consultarDatoPorJugador(Usuario quien, Equipo equipo, int indiceDato,
			Competencia competencia, boolean soloInternos) {
		Map<String, Integer> totales = new LinkedHashMap<String, Integer>();
		for (JugadorEquipo jugador : equipo.getJugadoresActivos()) {
			totales.put(nombreEnGrafica(jugador), 0);
		}
		for (Partido partido : partidosDe(equipo, competencia, soloInternos)) {
			for (Estadistica estadistica : partido.getEstadisticas()) {
				String nombre = nombreEnGrafica(estadistica.getJugador());
				if (totales.containsKey(nombre)) {
					totales.put(nombre, totales.get(nombre) + estadistica.getDato(indiceDato));
				}
			}
		}
		return totales;
	}

	// Nombre y número, porque dos jugadores pueden llamarse igual
	private String nombreEnGrafica(JugadorEquipo jugador) {
		return jugador.getSocio().getNombreCompleto() + " #" + jugador.getNumeroCamiseta();
	}

	private List<Partido> partidosDe(Equipo equipo, Competencia competencia, boolean soloInternos) {
		List<Partido> partidos = new ArrayList<Partido>();
		for (Partido partido : club.getPartidosDe(equipo)) {
			boolean sirve;
			if (soloInternos) {
				sirve = partido instanceof PartidoInterno;
			} else if (competencia != null) {
				sirve = partido instanceof PartidoCompetencia
						&& ((PartidoCompetencia) partido).getCompetencia() == competencia;
			} else {
				sirve = true;
			}
			if (sirve) {
				partidos.add(partido);
			}
		}
		return partidos;
	}

	/**
	 * Nombres de las competencias en curso donde está inscrito el equipo. Si se da un jugador,
	 * solo cuentan aquellas en cuya nómina está (HU-A05 y HU-A06).
	 */
	private List<String> competenciasEnCursoDe(Equipo equipo, JugadorEquipo jugador) {
		List<String> nombres = new ArrayList<String>();
		for (Competencia competencia : club.getCompetencias()) {
			ParticipanteCompetencia participante = competencia.getParticipanteDe(equipo);
			if (participante != null && competencia.estaEnCurso()
					&& (jugador == null || participante.estaEnNomina(jugador))) {
				nombres.add(competencia.getNombre() + " " + competencia.getTemporada());
			}
		}
		return nombres;
	}

	// El equipo no conoce sus partidos, por eso esto se busca en el club.
	private boolean tieneCompromisosPendientes(Equipo equipo) {
		for (Partido partido : club.getPartidosDe(equipo)) {
			if (!partido.isJugado()) {
				return true;
			}
		}
		return false;
	}
}
