package presentacion.reportes;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JTabbedPane;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.reportes.FiltroHistorial;
import modelo.reportes.Historial;
import modelo.reportes.Mensualidad;
import modelo.reportes.Periodo;
import modelo.reportes.ReporteDeportivo;
import modelo.reportes.ReporteFinanciero;
import modelo.usuarios.Entrenador;
import modelo.usuarios.Socio;
import modelo.usuarios.Usuario;
import presentacion.FArea;

/**
 * Reportes y mensualidades del administrador: registro de socios (HU-A02), historial global (RF28),
 * reportes financiero y deportivo (RF34) y registro de mensualidades (RF35). Cada opción de la consola es una pestaña.
 * Las pestañas que muestran datos observan a los gestores de donde salen esos datos.
 */
@SuppressWarnings("serial")
public class FReportes extends FArea {

	private JTabbedPane pestanas;
	private PMensualidades pMensualidades;
	private PReporteFinanciero pFinanciero;
	private PReporteDeportivo pDeportivo;
	private PHistorial pHistorial;

	public FReportes(Controlador controlador) {
		super(controlador, "Reportes y mensualidades");
		this.pestanas = new JTabbedPane();

		// Socios y mensualidades: la tabla cambia con cada pago y la lista de socios con cada socio nuevo
		this.pMensualidades = new PMensualidades(this);
		this.pestanas.addTab("Socios y mensualidades", this.pMensualidades);
		this.observar(controlador.getGestorReportes(), this.pMensualidades);
		this.observar(controlador.getGestorUsuarios(), this.pMensualidades);

		// Reporte financiero: cambia con cada venta y con cada mensualidad
		this.pFinanciero = new PReporteFinanciero(this);
		this.pestanas.addTab("Reporte financiero", this.pFinanciero);
		this.observar(controlador.getGestorTienda(), this.pFinanciero);
		this.observar(controlador.getGestorReportes(), this.pFinanciero);

		// Reporte deportivo e historial: se generan cuando el administrador lo pide
		this.pDeportivo = new PReporteDeportivo(this);
		this.pestanas.addTab("Reporte deportivo", this.pDeportivo);

		this.pHistorial = new PHistorial(this);
		this.pestanas.addTab("Historial global", this.pHistorial);

		this.add(this.pestanas, BorderLayout.CENTER);
		this.setSize(850, 550);
		this.setLocationRelativeTo(null);
		this.setVisible(true);
	}

	// Datos que piden los paneles

	public LocalDate getFechaActual() {
		return this.controlador.getClub().getFechaActual();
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

	public List<Entrenador> getEntrenadores() {
		List<Entrenador> entrenadores = new ArrayList<Entrenador>();
		for (Usuario usuario : this.controlador.getClub().getUsuarios()) {
			if (usuario instanceof Entrenador) {
				entrenadores.add((Entrenador) usuario);
			}
		}
		return entrenadores;
	}

	public List<Equipo> getEquipos() {
		return this.controlador.getClub().getEquipos();
	}

	public List<DeporteEquipo> getDeportes() {
		return this.controlador.getClub().getDeportes();
	}

	public List<Categoria> getCategorias() {
		return this.controlador.getClub().getCategorias();
	}

	public ReporteFinanciero generarReporteFinanciero(Periodo periodo, LocalDate desde) throws ClubException {
		return this.controlador.getGestorReportes().generarReporteFinanciero(this.controlador.getUsuario(), periodo,
				desde);
	}

	public ReporteDeportivo generarReporteDeportivo(Periodo periodo, LocalDate desde) throws ClubException {
		return this.controlador.getGestorReportes().generarReporteDeportivo(this.controlador.getUsuario(), periodo,
				desde);
	}

	public Historial consultarHistorial(FiltroHistorial filtro) throws ClubException {
		return this.controlador.getGestorReportes().consultarHistorial(this.controlador.getUsuario(), filtro);
	}

	// Acciones

	public Socio registrarSocio(String nombre, String apellidos, String documento, LocalDate fechaNacimiento,
			String login, String password) throws ClubException {
		return this.controlador.getGestorUsuarios().registrarSocio(this.controlador.getUsuario(), nombre, apellidos,
				documento, fechaNacimiento, login, password);
	}

	public Mensualidad registrarPago(Socio socio, YearMonth periodo, double valor) throws ClubException {
		return this.controlador.getGestorReportes().registrarPago(this.controlador.getUsuario(), socio.getSocioID(),
				periodo, valor);
	}
}
