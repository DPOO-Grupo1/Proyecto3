package presentacion.deportes;

import java.awt.BorderLayout;
import java.util.List;
import java.util.Map;

import controlador.Controlador;
import excepciones.PermisoDenegadoException;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Partido;

/**
 * Deportes y competencias del socio: su información deportiva (equipos, partidos, resultados del equipo
 * y estadísticas propias, HU-S10)
 * y la consulta de competencias (HU-S11 y HU-S12).
 * El panel de información observa a los dos gestores, porque los partidos pueden ser internos o de competencia.
 */
@SuppressWarnings("serial")
public class FDeportesSocio extends FConsultaCompetencias {

	private PMiInformacion pInformacion;

	public FDeportesSocio(Controlador controlador) {
		super(controlador, "Deportes y competencias");

		// EAST: mi información deportiva
		this.pInformacion = new PMiInformacion(this);
		this.add(this.pInformacion, BorderLayout.EAST);
		this.observar(controlador.getGestorDeportes(), this.pInformacion);
		this.observar(controlador.getGestorCompetencias(), this.pInformacion);

		this.pLista.actualizar();
		this.pInformacion.actualizar();
		this.mostrar();
	}

	public List<JugadorEquipo> consultarInformacion() throws PermisoDenegadoException {
		return this.controlador.getGestorDeportes().consultarInformacion(this.controlador.getUsuario());
	}

	public List<Partido> consultarPartidosDe(JugadorEquipo jugador) throws PermisoDenegadoException {
		return this.controlador.getGestorDeportes().consultarPartidosDe(this.controlador.getUsuario(), jugador);
	}

	public Map<String, Integer> consultarResumenEquipo(JugadorEquipo jugador) throws PermisoDenegadoException {
		return this.controlador.getGestorDeportes().consultarResumenEquipo(this.controlador.getUsuario(), jugador);
	}

	public Map<String, Integer> consultarMisEstadisticas(JugadorEquipo jugador) throws PermisoDenegadoException {
		return this.controlador.getGestorDeportes().consultarMisEstadisticas(this.controlador.getUsuario(), jugador);
	}
}
