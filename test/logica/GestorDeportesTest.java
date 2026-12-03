package logica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import excepciones.CupoExcedidoException;
import excepciones.DatoInvalidoException;
import excepciones.DuplicadoException;
import excepciones.EstadoInvalidoException;
import excepciones.JugadorNoHabilitadoException;
import excepciones.NoEncontradoException;
import excepciones.PermisoDenegadoException;
import excepciones.ReglaDeportivaException;
import modelo.competencias.Competencia;
import modelo.competencias.Liga;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.deportes.Suspension;
import modelo.partidos.EstadisticaBaloncesto;
import modelo.partidos.EstadisticaFutbol;
import modelo.partidos.Partido;
import modelo.partidos.PartidoInterno;
import modelo.usuarios.Entrenador;

/**
 * Pruebas de integración de equipos y partidos internos: RF1, RF12, RF13, RF14, RF22, RF23 y RF24.
 * Cada prueba arma su propio club con ClubDePruebaDeportes.
 */
public class GestorDeportesTest {

	private static final LocalDate EN_UNA_SEMANA = LocalDate.of(2026, 11, 8);
	private static final LocalDate EN_DOS_SEMANAS = LocalDate.of(2026, 11, 15);

	private ClubDePruebaDeportes datos;
	private GestorDeportes gestor;

	@BeforeEach
	public void setUp() {
		datos = new ClubDePruebaDeportes();
		gestor = new GestorDeportes(datos.club);
	}

	private PartidoInterno programarAguilasLobos(LocalDate fecha) throws Exception {
		return gestor.programarPartidoInterno(datos.e1, "Águilas FC", "Lobos FC", fecha, "práctica");
	}

	/**
	 * Lleva la fecha del club al día del partido: desde ahí ya se puede registrar su resultado (HU-T06).
	 */
	private void diaDelPartido(Partido partido) {
		datos.club.setFechaActual(partido.getFecha());
	}

	/**
	 * Alinea a todos los jugadores del equipo que pueden jugar el partido (HU-T05). Va antes del resultado.
	 * Lo hace e1, que programó los partidos de estas pruebas y por eso está a cargo.
	 */
	private void alinear(Partido partido, Equipo equipo) throws Exception {
		List<JugadorEquipo> jugadores = new ArrayList<JugadorEquipo>();
		for (JugadorEquipo jugador : equipo.getJugadoresActivos()) {
			if (jugador.estaHabilitadoPara(partido)) {
				jugadores.add(jugador);
			}
		}
		gestor.definirAlineacion(datos.e1, partido, equipo, jugadores);
	}

	// RF22: crear equipos y asignar entrenador

	@Test
	public void rf22ElAdministradorCreaUnEquipoYLeAsignaEntrenador() throws Exception {
		Equipo halcones = gestor.crearEquipo(datos.admin, "Halcones FC", datos.futbol, datos.mayores, 12);
		gestor.asignarEntrenador(datos.admin, "Halcones FC", 1);

		assertSame(halcones, datos.club.buscarEquipo("halcones fc"));
		assertSame(datos.e1, halcones.getEntrenador());
		assertTrue(halcones.getJugadores().isEmpty());
	}

	@Test
	public void rf22RechazaNombreRepetidoCupoBajoYUsuariosSinPermiso() {
		assertThrows(DuplicadoException.class,
				() -> gestor.crearEquipo(datos.admin, "Águilas FC", datos.futbol, datos.mayores, 12));
		assertThrows(CupoExcedidoException.class,
				() -> gestor.crearEquipo(datos.admin, "Halcones FC", datos.futbol, datos.mayores, 6));
		assertThrows(PermisoDenegadoException.class,
				() -> gestor.crearEquipo(datos.e1, "Halcones FC", datos.futbol, datos.mayores, 12));
		assertThrows(NoEncontradoException.class, () -> gestor.asignarEntrenador(datos.admin, "Lobos FC", 2));
	}

	// RF23: inscribir jugadores

	@Test
	public void rf23InscribeAUnSocioConNumeroYPosicion() throws Exception {
		JugadorEquipo jugador = gestor.inscribirJugador(datos.admin, "S1", "Águilas FC", 20, "arquero");

		assertTrue(datos.aguilas.getJugadoresActivos().contains(jugador));
		assertTrue(datos.s1.getParticipaciones().contains(jugador));
		assertFalse(datos.aguilas.numeroDisponible(20));
	}

	@Test
	public void rf23RechazaNumeroUsadoEquipoLlenoYSegundoEquipoDelMismoDeporte() {
		assertThrows(DuplicadoException.class, () -> gestor.inscribirJugador(datos.admin, "S1", "Águilas FC", 3, "defensa"));
		assertThrows(CupoExcedidoException.class, () -> gestor.inscribirJugador(datos.admin, "S1", "Lobos FC", 20, "defensa"));
		assertThrows(ReglaDeportivaException.class, () -> gestor.inscribirJugador(datos.admin, "L1", "Águilas FC", 20, "defensa"));
		assertThrows(DatoInvalidoException.class, () -> gestor.inscribirJugador(datos.admin, "S1", "Águilas FC", 0, "defensa"));
	}

	@Test
	public void rf23LaEdadQueCuentaEsLaDelPrimeroDeEnero() throws Exception {
		assertThrows(ReglaDeportivaException.class, () -> gestor.inscribirJugador(datos.admin, "S14", "Pumas", 7, "volante"));
		assertNotNull(gestor.inscribirJugador(datos.admin, "S15", "Pumas", 7, "volante"));
		assertThrows(ReglaDeportivaException.class, () -> gestor.inscribirJugador(datos.admin, "S15", "Pumas", 8, "volante"));
	}

	// RF24: bajas

	@Test
	public void rf24AlRetirarAUnJugadorSuNumeroQuedaLibre() throws Exception {
		gestor.retirarJugador(datos.admin, "Águilas FC", 3);

		assertTrue(datos.aguilas.numeroDisponible(3));
		assertFalse(datos.jugador(datos.aguilas, 3).estaActivo());
		assertNotNull(gestor.inscribirJugador(datos.admin, "S1", "Águilas FC", 3, "defensa"));
	}

	@Test
	public void rf24NoSeDaDeBajaUnEquipoConPartidosPendientes() throws Exception {
		PartidoInterno partido = programarAguilasLobos(EN_UNA_SEMANA);
		assertThrows(EstadoInvalidoException.class, () -> gestor.darDeBajaEquipo(datos.admin, "Lobos FC"));

		diaDelPartido(partido);
		gestor.registrarResultadoInterno(datos.e1, partido, 1, 0);
		gestor.darDeBajaEquipo(datos.admin, "Lobos FC");

		assertFalse(datos.lobos.estaActivo());
		assertTrue(datos.lobos.getJugadoresActivos().isEmpty());
		assertThrows(EstadoInvalidoException.class, () -> gestor.darDeBajaEquipo(datos.admin, "Lobos FC"));
		assertThrows(EstadoInvalidoException.class, () -> gestor.inscribirJugador(datos.admin, "S1", "Lobos FC", 20, "volante"));
	}

	// RF12: programar partidos internos

	@Test
	public void rf12ElEntrenadorProgramaUnPartidoInterno() throws Exception {
		PartidoInterno partido = programarAguilasLobos(EN_UNA_SEMANA);

		assertEquals(1, partido.getId());
		assertSame(partido, datos.club.buscarPartidoInterno(1));
		assertFalse(partido.isJugado());
	}

	@Test
	public void rf12RechazaMismoEquipoOtroDeporteFechaPasadaYAlAdministrador() {
		assertThrows(ReglaDeportivaException.class,
				() -> gestor.programarPartidoInterno(datos.e1, "Lobos FC", "Lobos FC", EN_UNA_SEMANA, "práctica"));
		assertThrows(ReglaDeportivaException.class,
				() -> gestor.programarPartidoInterno(datos.e1, "Lobos FC", "Titanes", EN_UNA_SEMANA, "práctica"));
		assertThrows(DatoInvalidoException.class, () -> programarAguilasLobos(ClubDePruebaDeportes.HOY));
		assertThrows(PermisoDenegadoException.class,
				() -> gestor.programarPartidoInterno(datos.admin, "Águilas FC", "Lobos FC", EN_UNA_SEMANA, "práctica"));
	}

	@Test
	public void rf12SinElMinimoDeHabilitadosNoSeProgramaYNoSeGastaElId() throws Exception {
		gestor.retirarJugador(datos.admin, "Lobos FC", 7);

		assertThrows(ReglaDeportivaException.class, () -> programarAguilasLobos(EN_UNA_SEMANA));
		assertEquals(1, datos.club.siguienteIdPartido());
	}

	// RF13: resultados y estadísticas

	@Test
	public void rf13RegistraElResultadoUnaSolaVez() throws Exception {
		PartidoInterno partido = programarAguilasLobos(EN_UNA_SEMANA);
		diaDelPartido(partido);
		assertThrows(DatoInvalidoException.class, () -> gestor.registrarResultadoInterno(datos.e1, partido, -1, 0));

		gestor.registrarResultadoInterno(datos.e1, partido, 2, 2);

		assertTrue(partido.isJugado());
		assertEquals(2, partido.getMarcadorLocal());
		assertThrows(EstadoInvalidoException.class, () -> gestor.registrarResultadoInterno(datos.e1, partido, 3, 2));
	}

	@Test
	public void rf13EnBaloncestoNoHayEmpates() throws Exception {
		PartidoInterno partido = gestor.programarPartidoInterno(datos.e1, "Titanes", "Toros", EN_UNA_SEMANA, "evaluación");
		diaDelPartido(partido);

		assertThrows(ReglaDeportivaException.class, () -> gestor.registrarResultadoInterno(datos.e1, partido, 80, 80));
		gestor.registrarResultadoInterno(datos.e1, partido, 80, 78);
		assertTrue(partido.isJugado());
	}

	@Test
	public void rf13LaEstadisticaDebeSerDelDeporteYDeUnJugadorDelPartido() throws Exception {
		PartidoInterno partido = programarAguilasLobos(EN_UNA_SEMANA);
		alinear(partido, datos.aguilas);
		diaDelPartido(partido);
		gestor.registrarResultadoInterno(datos.e1, partido, 2, 0);
		JugadorEquipo a1 = datos.jugador(datos.aguilas, 1);
		JugadorEquipo t1 = datos.jugador(datos.titanes, 1);

		assertThrows(ReglaDeportivaException.class,
				() -> gestor.registrarEstadistica(datos.e1, partido, a1, new EstadisticaBaloncesto(a1, 10, 2)));
		// t1 no es de ninguno de los dos equipos: no participó del partido
		assertThrows(JugadorNoHabilitadoException.class,
				() -> gestor.registrarEstadistica(datos.e1, partido, t1, new EstadisticaFutbol(t1, 1, 0, 0, 0)));

		gestor.registrarEstadistica(datos.e1, partido, a1, new EstadisticaFutbol(a1, 2, 1, 0, 0));
		assertTrue(partido.tieneEstadisticaDe(a1));
		assertThrows(DuplicadoException.class,
				() -> gestor.registrarEstadistica(datos.e1, partido, a1, new EstadisticaFutbol(a1, 1, 0, 0, 0)));
	}

	// RF14: tarjetas y suspensiones

	@Test
	public void rf14UnaRojaSuspendeParaElSiguienteInternoYSeCumpleAlJugarlo() throws Exception {
		PartidoInterno primero = programarAguilasLobos(EN_UNA_SEMANA);
		JugadorEquipo a1 = datos.jugador(datos.aguilas, 1);
		alinear(primero, datos.aguilas);
		diaDelPartido(primero);
		gestor.registrarResultadoInterno(datos.e1, primero, 0, 1);
		gestor.registrarEstadistica(datos.e1, primero, a1, new EstadisticaFutbol(a1, 0, 0, 0, 1));

		Suspension suspension = a1.getSuspensionPendiente();
		assertEquals(Suspension.MOTIVO_ROJA, suspension.getMotivo());

		// HU-T05: suspendido, no se puede alinear en el siguiente partido
		PartidoInterno segundo = programarAguilasLobos(EN_DOS_SEMANAS);
		List<JugadorEquipo> conA1 = new ArrayList<JugadorEquipo>();
		conA1.add(a1);
		assertThrows(JugadorNoHabilitadoException.class,
				() -> gestor.definirAlineacion(datos.e1, segundo, datos.aguilas, conA1));
		diaDelPartido(segundo);
		gestor.registrarResultadoInterno(datos.e1, segundo, 1, 1);

		assertSame(segundo, suspension.getCumplidaEn());
		assertNull(a1.getSuspensionPendiente());
	}

	@Test
	public void rf14DosAmarillasSuspendenYUnEquipoJustoNoAlcanzaElMinimo() throws Exception {
		PartidoInterno primero = programarAguilasLobos(EN_UNA_SEMANA);
		JugadorEquipo l1 = datos.jugador(datos.lobos, 1);
		alinear(primero, datos.lobos);
		diaDelPartido(primero);
		gestor.registrarResultadoInterno(datos.e1, primero, 2, 0);
		gestor.registrarEstadistica(datos.e1, primero, l1, new EstadisticaFutbol(l1, 0, 0, 2, 0));

		assertEquals(Suspension.MOTIVO_DOS_AMARILLAS, l1.getSuspensionPendiente().getMotivo());
		// Lobos tiene 7 jugadores y uno suspendido: quedan 6 y el fútbol pide 7
		assertThrows(ReglaDeportivaException.class, () -> programarAguilasLobos(EN_DOS_SEMANAS));
	}

	// RF1: información deportiva del socio

	@Test
	public void rf1ElSocioVeSusEquiposYLosPartidosDeCadaUno() throws Exception {
		PartidoInterno partido = programarAguilasLobos(EN_UNA_SEMANA);
		JugadorEquipo a1 = datos.jugador(datos.aguilas, 1);
		alinear(partido, datos.aguilas);
		diaDelPartido(partido);
		gestor.registrarResultadoInterno(datos.e1, partido, 1, 0);
		gestor.registrarEstadistica(datos.e1, partido, a1, new EstadisticaFutbol(a1, 1, 0, 0, 0));

		List<JugadorEquipo> participaciones = gestor.consultarInformacion(a1.getSocio());
		List<Partido> partidos = gestor.consultarPartidosDe(a1.getSocio(), participaciones.get(0));

		assertEquals(1, participaciones.size());
		assertSame(datos.aguilas, participaciones.get(0).getEquipo());
		assertEquals(1, partidos.size());
		assertNotNull(partidos.get(0).getEstadisticaDe(a1));
	}

	@Test
	public void rf1NadieConsultaLaInformacionDeOtroSocio() {
		JugadorEquipo a1 = datos.jugador(datos.aguilas, 1);

		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarPartidosDe(datos.s1, a1));
		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarInformacion(datos.admin));
		assertTrue(datos.s1.getParticipaciones().isEmpty());
	}

	// Gráficas: datos que calcula la lógica para que la interfaz solo los dibuje

	@Test
	public void graficaPastelCuentaVictoriasEmpatesYDerrotasSegunElFiltro() throws Exception {
		// Internos: Águilas gana 2-1 y empata 1-1; un tercer partido sin jugar no cuenta
		PartidoInterno victoria = programarAguilasLobos(EN_UNA_SEMANA);
		PartidoInterno empate = gestor.programarPartidoInterno(datos.e1, "Lobos FC", "Águilas FC", EN_DOS_SEMANAS,
				"práctica");
		programarAguilasLobos(EN_DOS_SEMANAS.plusDays(7));
		diaDelPartido(empate);
		gestor.registrarResultadoInterno(datos.e1, victoria, 2, 1);
		gestor.registrarResultadoInterno(datos.e1, empate, 1, 1);

		// Competencia: Águilas pierde 0-2 con un rival externo
		GestorCompetencias competencias = new GestorCompetencias(datos.club);
		Competencia liga = competencias.crearCompetencia(datos.admin, "Liga", "Liga Bogotá", 2026, datos.futbol,
				datos.mayores, 7, 2, new Liga(false));
		List<Integer> nomina = new ArrayList<Integer>();
		for (int numero = 1; numero <= 7; numero++) {
			nomina.add(numero);
		}
		competencias.inscribirEquipo(datos.admin, liga, "Águilas FC", nomina, null);
		competencias.agregarRival(datos.admin, liga, "Andes", "Universidad de los Andes", null);
		competencias.registrarResultado(datos.admin,
				competencias.programarPartido(datos.admin, liga, "Águilas FC", "Andes", EN_UNA_SEMANA, "Cancha", "Fecha 1", datos.e1),
				0, 2);

		Map<String, Integer> todos = gestor.consultarResultados(datos.admin, datos.aguilas, null, false);
		assertEquals(1, todos.get(GestorDeportes.VICTORIAS));
		assertEquals(1, todos.get(GestorDeportes.EMPATES));
		assertEquals(1, todos.get(GestorDeportes.DERROTAS));

		Map<String, Integer> internos = gestor.consultarResultados(datos.admin, datos.aguilas, null, true);
		assertEquals(0, internos.get(GestorDeportes.DERROTAS));

		Map<String, Integer> enLiga = gestor.consultarResultados(datos.admin, datos.aguilas, liga, false);
		assertEquals(0, enLiga.get(GestorDeportes.VICTORIAS));
		assertEquals(1, enLiga.get(GestorDeportes.DERROTAS));

		// Desde el otro lado: Lobos perdió y empató
		Map<String, Integer> lobos = gestor.consultarResultados(datos.admin, datos.lobos, null, false);
		assertEquals(1, lobos.get(GestorDeportes.DERROTAS));
		assertEquals(1, lobos.get(GestorDeportes.EMPATES));
	}

	@Test
	public void graficaBarrasSumaElDatoElegidoDeCadaJugadorDelEquipo() throws Exception {
		JugadorEquipo a1 = datos.jugador(datos.aguilas, 1);
		JugadorEquipo a2 = datos.jugador(datos.aguilas, 2);
		JugadorEquipo l1 = datos.jugador(datos.lobos, 1);
		PartidoInterno primero = programarAguilasLobos(EN_UNA_SEMANA);
		PartidoInterno segundo = programarAguilasLobos(EN_DOS_SEMANAS);
		alinear(primero, datos.aguilas);
		alinear(primero, datos.lobos);
		alinear(segundo, datos.aguilas);
		diaDelPartido(segundo);
		gestor.registrarResultadoInterno(datos.e1, primero, 3, 5);
		gestor.registrarResultadoInterno(datos.e1, segundo, 1, 0);
		gestor.registrarEstadistica(datos.e1, primero, a1, new EstadisticaFutbol(a1, 2, 1, 0, 0));
		gestor.registrarEstadistica(datos.e1, segundo, a1, new EstadisticaFutbol(a1, 1, 0, 0, 0));
		gestor.registrarEstadistica(datos.e1, primero, a2, new EstadisticaFutbol(a2, 0, 3, 0, 0));
		gestor.registrarEstadistica(datos.e1, primero, l1, new EstadisticaFutbol(l1, 5, 0, 0, 0));

		assertEquals(EstadisticaFutbol.DATOS, gestor.consultarNombresDatos(datos.aguilas));
		assertEquals(EstadisticaBaloncesto.DATOS, gestor.consultarNombresDatos(datos.titanes));

		String nombreA1 = a1.getSocio().getNombreCompleto() + " #1";
		String nombreA2 = a2.getSocio().getNombreCompleto() + " #2";
		Map<String, Integer> goles = gestor.consultarDatoPorJugador(datos.admin, datos.aguilas, 0, null, false);
		assertEquals(8, goles.size(), "aparecen todos los jugadores activos, aunque tengan 0");
		assertEquals(3, goles.get(nombreA1));
		assertEquals(0, goles.get(nombreA2));
		assertFalse(goles.containsKey(l1.getSocio().getNombreCompleto() + " #1"), "los de Lobos no cuentan");

		Map<String, Integer> asistencias = gestor.consultarDatoPorJugador(datos.admin, datos.aguilas, 1, null, false);
		assertEquals(3, asistencias.get(nombreA2));

		// Filtrando por una competencia sin partidos, todos quedan en 0
		GestorCompetencias competencias = new GestorCompetencias(datos.club);
		Competencia liga = competencias.crearCompetencia(datos.admin, "Liga", "Liga Bogotá", 2026, datos.futbol,
				datos.mayores, 7, 2, new Liga(false));
		assertEquals(0, gestor.consultarDatoPorJugador(datos.admin, datos.aguilas, 0, liga, false).get(nombreA1));
	}

	// Banco oficial de historias de usuario

	@Test
	public void huA03RechazaUnEquipoSinNombre() {
		assertThrows(DatoInvalidoException.class,
				() -> gestor.crearEquipo(datos.admin, " ", datos.futbol, datos.mayores, 12));
	}

	@Test
	public void huA04LaPosicionDebeExistirEnElDeporte() throws Exception {
		List<String> posiciones = new ArrayList<String>();
		posiciones.add("arquero");
		posiciones.add("defensa");
		datos.futbol.setPosiciones(posiciones);

		assertThrows(DatoInvalidoException.class,
				() -> gestor.inscribirJugador(datos.admin, "S1", "Águilas FC", 20, "líbero"));
		assertEquals("defensa", gestor.inscribirJugador(datos.admin, "S1", "Águilas FC", 20, "defensa").getPosicion());
	}

	private Competencia ligaConAguilasEnCurso() throws Exception {
		GestorCompetencias competencias = new GestorCompetencias(datos.club);
		Competencia liga = competencias.crearCompetencia(datos.admin, "Liga", "Liga Bogotá", 2026, datos.futbol,
				datos.mayores, 7, 2, new Liga(false));
		List<Integer> nomina = new ArrayList<Integer>();
		for (int numero = 1; numero <= 7; numero++) {
			nomina.add(numero);
		}
		competencias.inscribirEquipo(datos.admin, liga, "Águilas FC", nomina, null);
		competencias.agregarRival(datos.admin, liga, "Andes", "Uniandes", null);
		competencias.agregarRival(datos.admin, liga, "Javeriana", "PUJ", null);
		// Partido pendiente entre los dos rivales: Águilas no tiene partidos pendientes, pero la liga sigue en curso
		competencias.programarPartido(datos.admin, liga, "Andes", "Javeriana", EN_UNA_SEMANA, "Cancha", "Fecha 1",
				null);
		return liga;
	}

	@Test
	public void huA05NoSeRetiraUnJugadorDeLaNominaDeUnaCompetenciaEnCurso() throws Exception {
		ligaConAguilasEnCurso();

		assertThrows(EstadoInvalidoException.class, () -> gestor.retirarJugador(datos.admin, "Águilas FC", 1));
		// El 8 no está en la nómina: sí se puede retirar, pero no dos veces
		gestor.retirarJugador(datos.admin, "Águilas FC", 8);
		assertFalse(datos.jugador(datos.aguilas, 8).estaActivo());
		assertThrows(NoEncontradoException.class, () -> gestor.retirarJugador(datos.admin, "Águilas FC", 8));
	}

	@Test
	public void huA06NoSeDaDeBajaUnEquipoInscritoEnUnaCompetenciaEnCurso() throws Exception {
		Competencia liga = ligaConAguilasEnCurso();

		EstadoInvalidoException rechazo = assertThrows(EstadoInvalidoException.class,
				() -> gestor.darDeBajaEquipo(datos.admin, "Águilas FC"));
		assertTrue(rechazo.getMessage().contains("Liga 2026"), "informa sus compromisos");

		// Cuando la liga ya no tiene partidos pendientes, sí se puede
		datos.club.setFechaActual(EN_UNA_SEMANA);
		new GestorCompetencias(datos.club).registrarResultado(datos.admin, liga.getPartidos().get(0), 1, 0);
		gestor.darDeBajaEquipo(datos.admin, "Águilas FC");
		assertFalse(datos.aguilas.estaActivo());
	}

	@Test
	public void huT05LaAlineacionSoloTieneJugadoresHabilitadosDelEquipo() throws Exception {
		PartidoInterno partido = programarAguilasLobos(EN_UNA_SEMANA);
		JugadorEquipo a1 = datos.jugador(datos.aguilas, 1);
		JugadorEquipo l1 = datos.jugador(datos.lobos, 1);
		List<JugadorEquipo> deOtroEquipo = new ArrayList<JugadorEquipo>();
		deOtroEquipo.add(l1);
		List<JugadorEquipo> repetido = new ArrayList<JugadorEquipo>();
		repetido.add(a1);
		repetido.add(a1);

		assertThrows(ReglaDeportivaException.class,
				() -> gestor.definirAlineacion(datos.e1, partido, datos.aguilas, deOtroEquipo));
		assertThrows(DatoInvalidoException.class,
				() -> gestor.definirAlineacion(datos.e1, partido, datos.aguilas, repetido));
		assertThrows(DatoInvalidoException.class,
				() -> gestor.definirAlineacion(datos.e1, partido, datos.aguilas, new ArrayList<JugadorEquipo>()));
		assertThrows(PermisoDenegadoException.class,
				() -> gestor.definirAlineacion(a1.getSocio(), partido, datos.aguilas, deOtroEquipo));
		assertTrue(partido.getAlineados().isEmpty(), "los rechazos no cambian nada");

		alinear(partido, datos.aguilas);
		assertEquals(8, partido.getAlineacion(datos.aguilas).size());
		assertTrue(partido.estaAlineado(a1));

		// Ya jugado, no se cambia la alineación
		diaDelPartido(partido);
		gestor.registrarResultadoInterno(datos.e1, partido, 1, 0);
		assertThrows(EstadoInvalidoException.class, () -> alinear(partido, datos.lobos));
	}

	@Test
	public void huT05UnJugadorConUnaSolaAmarillaSiSeAlinea() throws Exception {
		PartidoInterno primero = programarAguilasLobos(EN_UNA_SEMANA);
		JugadorEquipo a1 = datos.jugador(datos.aguilas, 1);
		alinear(primero, datos.aguilas);
		diaDelPartido(primero);
		gestor.registrarResultadoInterno(datos.e1, primero, 1, 0);
		gestor.registrarEstadistica(datos.e1, primero, a1, new EstadisticaFutbol(a1, 0, 0, 1, 0));

		PartidoInterno segundo = programarAguilasLobos(EN_DOS_SEMANAS);
		alinear(segundo, datos.aguilas);
		assertTrue(segundo.estaAlineado(a1));
	}

	@Test
	public void huT06SoloElEntrenadorQueLoProgramoYDespuesDeJugarse() throws Exception {
		Entrenador otro = new Entrenador("e9", "pass", "Otro", "Entrenador", 9);
		datos.club.agregarUsuario(otro);
		PartidoInterno partido = programarAguilasLobos(EN_UNA_SEMANA);

		assertSame(datos.e1, partido.getEntrenador());
		assertThrows(EstadoInvalidoException.class, () -> gestor.registrarResultadoInterno(datos.e1, partido, 1, 0));
		diaDelPartido(partido);
		assertThrows(PermisoDenegadoException.class, () -> gestor.registrarResultadoInterno(otro, partido, 1, 0));
		assertFalse(partido.isJugado());
		gestor.registrarResultadoInterno(datos.e1, partido, 1, 0);
		assertTrue(partido.isJugado());
	}

	@Test
	public void huT07LaEstadisticaVaDespuesDelResultadoParaAlineadosYSinNegativos() throws Exception {
		PartidoInterno partido = programarAguilasLobos(EN_UNA_SEMANA);
		JugadorEquipo a1 = datos.jugador(datos.aguilas, 1);
		JugadorEquipo l1 = datos.jugador(datos.lobos, 1);
		alinear(partido, datos.aguilas);

		assertThrows(EstadoInvalidoException.class,
				() -> gestor.registrarEstadistica(datos.e1, partido, a1, new EstadisticaFutbol(a1, 1, 0, 0, 0)));
		diaDelPartido(partido);
		gestor.registrarResultadoInterno(datos.e1, partido, 1, 0);
		assertThrows(JugadorNoHabilitadoException.class,
				() -> gestor.registrarEstadistica(datos.e1, partido, l1, new EstadisticaFutbol(l1, 1, 0, 0, 0)));
		assertThrows(DatoInvalidoException.class,
				() -> gestor.registrarEstadistica(datos.e1, partido, a1, new EstadisticaFutbol(a1, -1, 0, 0, 0)));
		gestor.registrarEstadistica(datos.e1, partido, a1, new EstadisticaFutbol(a1, 1, 0, 0, 0));
		assertTrue(partido.tieneEstadisticaDe(a1));
	}

	@Test
	public void huS10ElSocioVeLosResultadosDeSuEquipoYSusEstadisticas() throws Exception {
		JugadorEquipo a1 = datos.jugador(datos.aguilas, 1);
		Map<String, Integer> sinPartidos = gestor.consultarResumenEquipo(a1.getSocio(), a1);
		assertEquals(0, sinPartidos.get("Partidos jugados"));

		PartidoInterno victoria = programarAguilasLobos(EN_UNA_SEMANA);
		PartidoInterno derrota = programarAguilasLobos(EN_DOS_SEMANAS);
		alinear(victoria, datos.aguilas);
		alinear(derrota, datos.aguilas);
		diaDelPartido(derrota);
		gestor.registrarResultadoInterno(datos.e1, victoria, 2, 1);
		gestor.registrarResultadoInterno(datos.e1, derrota, 0, 1);
		gestor.registrarEstadistica(datos.e1, victoria, a1, new EstadisticaFutbol(a1, 2, 0, 0, 0));
		gestor.registrarEstadistica(datos.e1, derrota, a1, new EstadisticaFutbol(a1, 0, 1, 0, 0));

		Map<String, Integer> resumen = gestor.consultarResumenEquipo(a1.getSocio(), a1);
		assertEquals(2, resumen.get("Partidos jugados"));
		assertEquals(1, resumen.get("Ganados"));
		assertEquals(1, resumen.get("Perdidos"));
		assertEquals(2, resumen.get("A favor"));
		assertEquals(2, resumen.get("En contra"));
		Map<String, Integer> mias = gestor.consultarMisEstadisticas(a1.getSocio(), a1);
		assertEquals(2, mias.get("Goles"));
		assertEquals(1, mias.get("Asistencias"));

		// Un equipo al que no pertenece
		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarResumenEquipo(datos.s1, a1));
	}
}
