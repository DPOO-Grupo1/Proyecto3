package logica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import excepciones.AutenticacionException;
import excepciones.DatoInvalidoException;
import excepciones.DuplicadoException;
import excepciones.PermisoDenegadoException;
import modelo.usuarios.Administrador;
import modelo.usuarios.Socio;
import modelo.usuarios.Usuario;

/**
 * Pruebas del inicio de sesión. Cada prueba arma su propio club en memoria.
 */
public class GestorUsuariosTest {

	private Club club;
	private GestorUsuarios gestor;

	@BeforeEach
	public void setUp() {
		club = new Club();
		club.agregarUsuario(new Administrador("admin", "123"));
		gestor = new GestorUsuarios(club);
	}

	@Test
	public void autenticaConLoginYPasswordCorrectos() throws AutenticacionException {
		Usuario usuario = gestor.autenticar("admin", "123");
		assertEquals("admin", usuario.getLogin());
	}

	@Test
	public void rechazaPasswordIncorrecta() {
		assertThrows(AutenticacionException.class, () -> gestor.autenticar("admin", "otra"));
	}

	@Test
	public void rechazaLoginInexistente() {
		assertThrows(AutenticacionException.class, () -> gestor.autenticar("nadie", "123"));
	}
	// HU-A02

	@Test
	public void a02RegistraUnSocioQuePuedeIniciarSesion() throws Exception {
		Usuario admin = club.buscarUsuario("admin");
		Socio socio = gestor.registrarSocio(admin, "Ana", "Ruiz", "S100", LocalDate.of(2000, 5, 10), "ana", "clave");

		assertEquals("S100", socio.getSocioID());
		assertEquals(socio, gestor.autenticar("ana", "clave"));
	}

	@Test
	public void a02RechazaLoginODocumentoRepetidos() throws Exception {
		Usuario admin = club.buscarUsuario("admin");
		gestor.registrarSocio(admin, "Ana", "Ruiz", "S100", LocalDate.of(2000, 5, 10), "ana", "clave");

		// mismo login
		assertThrows(DuplicadoException.class, () -> gestor.registrarSocio(admin, "Otra", "Persona", "S200",
				LocalDate.of(2001, 1, 1), "ana", "x"));
		// mismo documento
		assertThrows(DuplicadoException.class, () -> gestor.registrarSocio(admin, "Otra", "Persona", "S100",
				LocalDate.of(2001, 1, 1), "otra", "x"));
	}

	@Test
	public void a02RechazaDatosFaltantesFechaFuturaYSinPermiso() throws Exception {
		Usuario admin = club.buscarUsuario("admin");
		
		//nombre vacío
		assertThrows(DatoInvalidoException.class, () -> gestor.registrarSocio(admin, "", "Ruiz", "S300",
				LocalDate.of(2000, 5, 10), "nuevo", "clave"));
		//fecha futura
		assertThrows(DatoInvalidoException.class, () -> gestor.registrarSocio(admin, "Emma", "Valencia", "S300",
				LocalDate.of(2028, 5, 10), "nuevo", "clave"));
		//socio inscribe otro socio	
		Socio socio = gestor.registrarSocio(admin, "Lucía", "Ramírez", "S100", LocalDate.of(2000, 5, 10), "lucia", "clave");
		assertThrows(PermisoDenegadoException.class, () -> gestor.registrarSocio(socio, "Emilia", "Gómez", "S400",
				LocalDate.of(1999, 3, 3), "emilia", "clave"));
	}
}
