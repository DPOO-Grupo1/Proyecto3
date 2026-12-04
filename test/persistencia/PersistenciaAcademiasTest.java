package persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import logica.Club;
import logica.ClubDePruebaAcademias;
import logica.GestorAcademias;
import modelo.academias.CambioELO;
import modelo.academias.EstadisticaPractica;
import modelo.academias.EstadisticaTenisPadel;
import modelo.academias.Inscripcion;
import modelo.academias.Modalidad;
import modelo.academias.PartidoPractica;
import modelo.academias.Reserva;
import modelo.usuarios.Socio;

/**
 * Guarda las academias en un archivo temporal y las carga en un club que solo tiene los socios.
 * El historial de ELO (para la gráfica de líneas) tiene que quedar igual después de cargar.
 */
public class PersistenciaAcademiasTest {

	@Test
	public void elHistorialDeEloSobreviveAGuardarYCargar() throws Exception {
		ClubDePruebaAcademias datos = new ClubDePruebaAcademias();
		GestorAcademias gestor = new GestorAcademias(datos.club);
		LocalDate fecha = ClubDePruebaAcademias.HOY.plusDays(1);
		Reserva r = gestor.reservar(datos.s1, "I1", fecha, LocalTime.of(9, 0), LocalTime.of(10, 0), 2,
				Modalidad.SENCILLOS);
		PartidoPractica p = gestor.programarPartidoPractica(datos.s1, r.getId(), Arrays.asList("S1", "S2"));
		Map<Socio, EstadisticaPractica> stats = new HashMap<Socio, EstadisticaPractica>();
		stats.put(datos.s1, new EstadisticaTenisPadel(2, 12, 3, 1));
		stats.put(datos.s2, new EstadisticaTenisPadel(0, 5, 1, 4));
		datos.club.setFechaActual(fecha);
		gestor.registrarResultadoPractica(datos.e1, p.getId(), stats);

		File archivo = File.createTempFile("academias", ".json");
		archivo.deleteOnExit();
		PersistenciaAcademias persistencia = new PersistenciaAcademias();
		persistencia.guardar(archivo.getPath(), datos.club);

		// Club nuevo con los mismos socios y nada más
		Club otro = new Club();
		for (String id : new String[] { "S1", "S2", "S3", "S4", "S5" }) {
			otro.agregarUsuario(new Socio(id.toLowerCase(), "pass", "Nombre", "Apellido", id, LocalDate.of(1995, 5, 5)));
		}
		persistencia.cargar(archivo.getPath(), otro);

		Inscripcion original = datos.s1.getInscripcion(datos.tenis);
		Inscripcion cargada = otro.buscarSocio("S1").getInscripcion(otro.buscarDisciplina("Tenis"));
		List<CambioELO> historial = cargada.getHistorialELO();
		assertEquals(1, historial.size());
		assertEquals(fecha, historial.get(0).getFecha());
		assertEquals(p.getId(), historial.get(0).getIdPartido());
		assertEquals(1000, historial.get(0).getEloAntes());
		assertEquals(original.getPuntajeELO(), historial.get(0).getEloDespues());
		assertEquals(original.getPuntajeELO(), cargada.getPuntajeELO());

		// Quien no ha jugado queda sin historial
		assertTrue(otro.buscarSocio("S3").getInscripcion(otro.buscarDisciplina("Tenis")).getHistorialELO().isEmpty());
	}
}
