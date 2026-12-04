package logica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import excepciones.ConflictoHorarioException;
import excepciones.CupoExcedidoException;
import excepciones.DatoInvalidoException;
import excepciones.DuplicadoException;
import excepciones.EstadoInvalidoException;
import excepciones.PermisoDenegadoException;
import excepciones.ReglaDeportivaException;
import modelo.academias.EstadisticaPractica;
import modelo.academias.EstadisticaTenisPadel;
import modelo.academias.EstadoReserva;
import modelo.academias.Inscripcion;
import modelo.academias.Instalacion;
import modelo.academias.Modalidad;
import modelo.academias.Nivel;
import modelo.academias.PartidoPractica;
import modelo.academias.Reserva;
import modelo.usuarios.Socio;

/**
 * Pruebas de integración de academias, reservas y prácticas: RF6 a RF11 y RF36.
 */
public class GestorAcademiasTest {

	private static final LocalDate MANANA = LocalDate.of(2026, 11, 2);

	private ClubDePruebaAcademias datos;
	private GestorAcademias gestor;

	@BeforeEach
	public void setUp() {
		datos = new ClubDePruebaAcademias();
		gestor = new GestorAcademias(datos.club);
	}

	// RF6: inscribir en academia

	@Test
	public void rf6SocioSeInscribeEnAcademiaYAdminPuedeInscribir() throws Exception {
		Inscripcion i6 = gestor.inscribirEnAcademia(datos.s6, "S6", "Tenis", "Principiante");
		assertEquals(Nivel.PRINCIPIANTE, i6.getNivel());
		assertEquals(Inscripcion.ELO_INICIAL, i6.getPuntajeELO());

		Inscripcion iAdmin = gestor.inscribirEnAcademia(datos.admin, "S6", "Pádel", "Intermedio");
		assertEquals(Nivel.INTERMEDIO, iAdmin.getNivel());
	}

	@Test
	public void rf6RechazaInscripcionDuplicadaOPorOtroSocio() {
		assertThrows(DuplicadoException.class,
				() -> gestor.inscribirEnAcademia(datos.s1, "S1", "Tenis", "Intermedio"));
		assertThrows(PermisoDenegadoException.class,
				() -> gestor.inscribirEnAcademia(datos.s2, "S6", "Tenis", "Principiante"));
	}

	// RF7: reservar e ingresar

	@Test
	public void rf7SocioReservaCanchaEIngresaSinBebidaCaliente() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(10, 0), LocalTime.of(11, 0),
				2, Modalidad.SENCILLOS);
		assertEquals(EstadoReserva.ACTIVA, r.getEstado());
		assertTrue(gestor.registrarIngreso(datos.s1, r.getId(), false));
	}

	@Test
	public void rf7RechazaEscenarioConjuntoMorosoYCupoSimultaneo() throws Exception {
		// Escenario de conjunto no es reservable
		assertThrows(ReglaDeportivaException.class,
				() -> gestor.reservar(datos.s1, "I6", MANANA, LocalTime.of(10, 0), LocalTime.of(11, 0),
						2, Modalidad.SENCILLOS));

		// Socio moroso
		gestor.inscribirEnAcademia(datos.admin, "S7", "Tenis", "Principiante");
		assertThrows(EstadoInvalidoException.class,
				() -> gestor.reservar(datos.sMoroso, "I1", MANANA, LocalTime.of(10, 0), LocalTime.of(11, 0),
						2, Modalidad.SENCILLOS));

		// Cupo simultáneo de Tenis = 2
		gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(14, 0), LocalTime.of(15, 0), 2, Modalidad.SENCILLOS);
		gestor.reservar(datos.s2, "I2", MANANA, LocalTime.of(14, 0), LocalTime.of(15, 0), 2, Modalidad.SENCILLOS);
		assertThrows(CupoExcedidoException.class,
				() -> gestor.reservar(datos.s3, "I3", MANANA, LocalTime.of(14, 0), LocalTime.of(15, 0),
						2, Modalidad.SENCILLOS));
	}

	@Test
	public void rf7RechazaIngresoConBebidaCalienteEnPadel() throws Exception {
		Reserva r = gestor.reservar(datos.s4, "I4", MANANA, LocalTime.of(16, 0), LocalTime.of(17, 0),
				4, Modalidad.DOBLES);
		assertThrows(EstadoInvalidoException.class, () -> gestor.registrarIngreso(datos.s4, r.getId(), true));
	}

	// RF8: cancelar reserva

	@Test
	public void rf8TitularCancelaConMasDeDosHorasYCancelaPartido() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", ClubDePruebaAcademias.HOY, LocalTime.of(15, 0), LocalTime.of(16, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));

		gestor.cancelarReserva(datos.s1, r.getId(), LocalTime.of(12, 0));
		assertEquals(EstadoReserva.CANCELADA, r.getEstado());
		assertTrue(p.estaCancelado());
	}

	@Test
	public void rf8RechazaCancelarTardeYPorOtroUsuario() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", ClubDePruebaAcademias.HOY, LocalTime.of(15, 0), LocalTime.of(16, 0),
				2, Modalidad.SENCILLOS);

		assertThrows(PermisoDenegadoException.class,
				() -> gestor.cancelarReserva(datos.s2, r.getId(), LocalTime.of(10, 0)));
		assertThrows(PermisoDenegadoException.class,
				() -> gestor.cancelarReserva(datos.admin, r.getId(), LocalTime.of(10, 0)));
		assertThrows(EstadoInvalidoException.class,
				() -> gestor.cancelarReserva(datos.s1, r.getId(), LocalTime.of(13, 30)));
	}

	// RF9: programar partido de práctica

	@Test
	public void rf9ProgramaPartidoEntreNivelesAdyacentes() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));
		assertNotNull(p);
		assertEquals(2, p.getParticipantes().size());
	}

	@Test
	public void rf9RechazaNivelesNoAdyacentesYChoqueDeHorario() throws Exception {
		Reserva r1 = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		// s1 es Principiante y s3 es Avanzado: no son adyacentes
		assertThrows(ReglaDeportivaException.class,
				() -> gestor.programarPartidoPractica(datos.s1, r1.getId(), Arrays.asList("S1", "S3")));

		// s2 ya tiene otra reserva en el mismo horario
		gestor.reservar(datos.s2, "I2", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		assertThrows(ConflictoHorarioException.class,
				() -> gestor.programarPartidoPractica(datos.s1, r1.getId(), Arrays.asList("S1", "S2")));
	}

	// RF10: registrar resultado de práctica

	@Test
	public void rf10RegistraResultadoYActualizaElo() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));

		Map<Socio, EstadisticaPractica> stats = new HashMap<Socio, EstadisticaPractica>();
		stats.put(datos.s1, new EstadisticaTenisPadel(2, 12, 4, 2));
		stats.put(datos.s2, new EstadisticaTenisPadel(0, 4, 1, 5));

		// HU-T10: el entrenador lo registra el día del partido
		datos.club.setFechaActual(MANANA);
		gestor.registrarResultadoPractica(datos.e1, p.getId(), stats);
		assertTrue(p.isJugado());
		assertEquals(datos.s1, p.getGanador());
		assertTrue(datos.s1.getInscripcion(datos.tenis).getPuntajeELO() > 1000);
	}

	@Test
	public void rf10RechazaEmpateEnSetsYRegistroPorNoParticipante() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));

		Map<Socio, EstadisticaPractica> empate = new HashMap<Socio, EstadisticaPractica>();
		empate.put(datos.s1, new EstadisticaTenisPadel(1, 6, 1, 1));
		empate.put(datos.s2, new EstadisticaTenisPadel(1, 6, 1, 1));

		datos.club.setFechaActual(MANANA);
		assertThrows(PermisoDenegadoException.class,
				() -> gestor.registrarResultadoPractica(datos.s1, p.getId(), empate));
		assertThrows(ReglaDeportivaException.class,
				() -> gestor.registrarResultadoPractica(datos.e1, p.getId(), empate));
	}

	// RF11: consultar perfil, historial y ranking

	@Test
	public void rf11ConsultaPerfilHistorialYRanking() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));
		Map<Socio, EstadisticaPractica> stats = new HashMap<Socio, EstadisticaPractica>();
		stats.put(datos.s1, new EstadisticaTenisPadel(2, 12, 3, 1));
		stats.put(datos.s2, new EstadisticaTenisPadel(1, 9, 2, 2));
		datos.club.setFechaActual(MANANA);
		gestor.registrarResultadoPractica(datos.e1, p.getId(), stats);

		List<Inscripcion> perfil = gestor.consultarPerfil(datos.s1, "S1");
		assertEquals(1, perfil.size());

		List<PartidoPractica> historial = gestor.consultarHistorial(datos.s1, "S1", "Tenis", MANANA, MANANA);
		assertEquals(1, historial.size());

		List<Inscripcion> ranking = gestor.consultarRanking(datos.s1, "Tenis");
		assertEquals(3, ranking.size());
		assertTrue(ranking.get(0).getPuntajeELO() >= ranking.get(1).getPuntajeELO());
	}

	@Test
	public void rf11RechazaConsultarPerfilOHistorialDeOtroSocio() {
		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarPerfil(datos.s2, "S1"));
		assertThrows(PermisoDenegadoException.class,
				() -> gestor.consultarHistorial(datos.s2, "S1", "Tenis", null, null));
	}

	// RF36: consultar reservas e instalaciones

	@Test
	public void rf36ConsultaReservasPorFechaEInstalacionesPorDisciplina() throws Exception {
		gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0), 2, Modalidad.SENCILLOS);
		List<Reserva> reservas = gestor.consultarReservas(datos.admin, MANANA);
		assertEquals(1, reservas.size());

		List<Instalacion> canchasTenis = gestor.consultarInstalaciones(datos.admin, "Tenis");
		assertEquals(3, canchasTenis.size());
	}

	@Test
	public void rf36RechazaConsultarReservasAEmpleados() {
		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarReservas(datos.e1, MANANA));
		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarReservas(datos.f1, MANANA));
	}

	@Test
	public void rf7RechazaHorarioInvalido() {
		assertThrows(DatoInvalidoException.class,
				() -> gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(11, 0), LocalTime.of(10, 0),
						2, Modalidad.SENCILLOS));
	}

	// HU-T10: el entrenador registra el resultado de un partido de práctica

	@Test
	public void huT10PracticaElSocioNoRegistraYElEntrenadorNoRegistraAntesDeJugar() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));
		Map<Socio, EstadisticaPractica> stats = new HashMap<Socio, EstadisticaPractica>();
		stats.put(datos.s1, new EstadisticaTenisPadel(2, 12, 4, 2));
		stats.put(datos.s2, new EstadisticaTenisPadel(0, 4, 1, 5));

		// Hoy es 1 de noviembre y el partido es el 2: todavía no se ha jugado
		assertThrows(EstadoInvalidoException.class, () -> gestor.registrarResultadoPractica(datos.e1, p.getId(), stats));
		// Un jugador del partido no puede registrar su propio resultado
		datos.club.setFechaActual(MANANA);
		assertThrows(PermisoDenegadoException.class, () -> gestor.registrarResultadoPractica(datos.s1, p.getId(), stats));
		assertFalse(p.isJugado());
	}

	@Test
	public void huT10PracticaEntrenadorVePartidosSinResultado() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));
		assertEquals(Arrays.asList(p), gestor.consultarPartidosSinResultado(datos.e1));

		Map<Socio, EstadisticaPractica> stats = new HashMap<Socio, EstadisticaPractica>();
		stats.put(datos.s1, new EstadisticaTenisPadel(2, 12, 4, 2));
		stats.put(datos.s2, new EstadisticaTenisPadel(0, 4, 1, 5));
		datos.club.setFechaActual(MANANA);
		gestor.registrarResultadoPractica(datos.e1, p.getId(), stats);
		assertTrue(gestor.consultarPartidosSinResultado(datos.e1).isEmpty());

		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarPartidosSinResultado(datos.s1));
	}

	@Test
	public void consultaPartidosDeUnSocioSoloElMismoOElAdministrador() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));

		assertEquals(Arrays.asList(p), gestor.consultarPartidosDe(datos.s2, "S2"));
		assertEquals(Arrays.asList(p), gestor.consultarPartidosDe(datos.admin, "S1"));
		assertTrue(gestor.consultarPartidosDe(datos.s3, "S3").isEmpty());
		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarPartidosDe(datos.s3, "S1"));
	}

	// Gráfica de líneas: evolución del ELO

	@Test
	public void graficaEloGuardaUnPuntoPorPartidoEnOrden() throws Exception {
		// Dos partidos de S1 contra S2 en días distintos: S1 gana el primero y pierde el segundo
		jugarSencillos(MANANA, 9, datos.s1, datos.s2);
		jugarSencillos(MANANA.plusDays(7), 9, datos.s2, datos.s1);

		Map<String, Integer> evolucion = gestor.consultarEvolucionELO(datos.s1, "S1", "Tenis");
		List<String> fechas = new ArrayList<String>(evolucion.keySet());
		assertEquals(3, evolucion.size());
		assertEquals("Inicio", fechas.get(0));
		assertEquals(Integer.valueOf(1000), evolucion.get("Inicio"));
		assertTrue(fechas.get(1).startsWith(MANANA.toString()));
		assertTrue(fechas.get(2).startsWith(MANANA.plusDays(7).toString()));
		assertTrue(evolucion.get(fechas.get(1)) > 1000);
		assertTrue(evolucion.get(fechas.get(2)) < evolucion.get(fechas.get(1)));
		// El último punto es el ELO actual
		assertEquals(Integer.valueOf(datos.s1.getInscripcion(datos.tenis).getPuntajeELO()), evolucion.get(fechas.get(2)));
	}

	@Test
	public void graficaEloSinPartidosSoloTieneElInicioYRechazaOtroSocioONoInscrito() throws Exception {
		Map<String, Integer> evolucion = gestor.consultarEvolucionELO(datos.admin, "S3", "Tenis");
		assertEquals(1, evolucion.size());
		assertEquals(Integer.valueOf(1200), evolucion.get("Inicio"));

		assertEquals(1, gestor.consultarEvolucionELO(datos.e1, "S3", "Tenis").size());
		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarEvolucionELO(datos.s1, "S3", "Tenis"));
		assertThrows(ReglaDeportivaException.class, () -> gestor.consultarEvolucionELO(datos.admin, "S6", "Tenis"));
	}

	// Banco oficial: criterios que se agregaron en el Proyecto 3

	@Test
	public void huS04YA20SoloElTitularProgramaYElAdministradorNunca() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		assertThrows(PermisoDenegadoException.class,
				() -> gestor.programarPartidoPractica(datos.s2, r.getId(), Arrays.asList("S1", "S2")));
		assertThrows(PermisoDenegadoException.class,
				() -> gestor.programarPartidoPractica(datos.admin, r.getId(), Arrays.asList("S1", "S2")));
		assertEquals(null, r.getPartido());
		// HU-A20: el administrador tampoco reserva
		assertThrows(PermisoDenegadoException.class, () -> gestor.reservar(datos.admin, "I1", MANANA,
				LocalTime.of(11, 0), LocalTime.of(12, 0), 2, Modalidad.SENCILLOS));
	}

	@Test
	public void huS05SoloElTitularIniciaElUsoYEnTenisSePermiteBebidaCaliente() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		assertThrows(PermisoDenegadoException.class, () -> gestor.registrarIngreso(datos.s2, r.getId(), false));
		assertTrue(gestor.registrarIngreso(datos.s1, r.getId(), true));
	}

	@Test
	public void huS06PosicionEnElRankingYRechazoSiNoEstaInscrito() throws Exception {
		// Tenis: S3 (1200), S2 (1050), S1 (1000)
		assertEquals(1, gestor.consultarPosicionRanking(datos.s3, "S3", "Tenis"));
		assertEquals(3, gestor.consultarPosicionRanking(datos.s1, "S1", "Tenis"));
		// Sin partidos conserva su ELO inicial
		assertTrue(datos.s1.getInscripcion(datos.tenis).getPartidos().isEmpty());
		assertEquals(1000, datos.s1.getInscripcion(datos.tenis).getPuntajeELO());

		assertThrows(ReglaDeportivaException.class, () -> gestor.consultarPosicionRanking(datos.s1, "S1", "Pádel"));
		assertThrows(PermisoDenegadoException.class, () -> gestor.consultarPosicionRanking(datos.s2, "S1", "Tenis"));
	}

	@Test
	public void huS07HistorialCronologicoVacioSinErrorYRechazaRangoInvertido() throws Exception {
		assertTrue(gestor.consultarHistorial(datos.s1, "S1", "Tenis", null, null).isEmpty());
		// Se juega primero el partido de la semana siguiente y luego el de mañana
		jugarSencillos(MANANA.plusDays(7), 9, datos.s1, datos.s2);
		datos.club.setFechaActual(ClubDePruebaAcademias.HOY);
		jugarSencillos(MANANA, 9, datos.s2, datos.s1);

		List<PartidoPractica> historial = gestor.consultarHistorial(datos.s1, "S1", "Tenis", null, null);
		assertEquals(2, historial.size());
		assertEquals(MANANA, historial.get(0).getReserva().getFecha());

		assertThrows(DatoInvalidoException.class,
				() -> gestor.consultarHistorial(datos.s1, "S1", "Tenis", MANANA, MANANA.minusDays(1)));
	}

	@Test
	public void huT10PracticaRechazaMarcadorDeSetsImposible() throws Exception {
		Reserva r = gestor.reservar(datos.s1, "I1", MANANA, LocalTime.of(9, 0), LocalTime.of(10, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));
		datos.club.setFechaActual(MANANA);

		// Tenis es al mejor de 3: 3-0 y 1-0 son imposibles
		Map<Socio, EstadisticaPractica> tresCero = new HashMap<Socio, EstadisticaPractica>();
		tresCero.put(datos.s1, new EstadisticaTenisPadel(3, 18, 2, 1));
		tresCero.put(datos.s2, new EstadisticaTenisPadel(0, 6, 1, 4));
		assertThrows(ReglaDeportivaException.class, () -> gestor.registrarResultadoPractica(datos.e1, p.getId(), tresCero));

		Map<Socio, EstadisticaPractica> unoCero = new HashMap<Socio, EstadisticaPractica>();
		unoCero.put(datos.s1, new EstadisticaTenisPadel(1, 6, 2, 1));
		unoCero.put(datos.s2, new EstadisticaTenisPadel(0, 3, 1, 4));
		assertThrows(ReglaDeportivaException.class, () -> gestor.registrarResultadoPractica(datos.e1, p.getId(), unoCero));
		assertFalse(p.isJugado());

		// 2-1 sí es válido
		Map<Socio, EstadisticaPractica> dosUno = new HashMap<Socio, EstadisticaPractica>();
		dosUno.put(datos.s1, new EstadisticaTenisPadel(2, 15, 2, 1));
		dosUno.put(datos.s2, new EstadisticaTenisPadel(1, 13, 1, 4));
		gestor.registrarResultadoPractica(datos.e1, p.getId(), dosUno);
		assertTrue(p.isJugado());
		// Un partido que ya tiene resultado no se registra otra vez
		assertThrows(EstadoInvalidoException.class, () -> gestor.registrarResultadoPractica(datos.e1, p.getId(), dosUno));
	}

	/**
	 * Reserva, programa y registra un partido de sencillos de tenis. El primer socio gana 2-0.
	 */
	private void jugarSencillos(LocalDate fecha, int hora, Socio ganador, Socio perdedor) throws Exception {
		Reserva r = gestor.reservar(ganador, "I1", fecha, LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0),
				2, Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(ganador, r.getId(),
				Arrays.asList(ganador.getSocioID(), perdedor.getSocioID()));
		Map<Socio, EstadisticaPractica> stats = new HashMap<Socio, EstadisticaPractica>();
		stats.put(ganador, new EstadisticaTenisPadel(2, 12, 3, 1));
		stats.put(perdedor, new EstadisticaTenisPadel(0, 5, 1, 4));
		datos.club.setFechaActual(fecha);
		gestor.registrarResultadoPractica(datos.e1, p.getId(), stats);
	}
}
