package presentacion.deportes;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import excepciones.ClubException;
import excepciones.DatoInvalidoException;
import modelo.competencias.Competencia;
import modelo.competencias.EquipoExterno;
import modelo.competencias.EquipoInscrito;
import modelo.competencias.Formato;
import modelo.competencias.GruposEliminacion;
import modelo.competencias.Liga;
import modelo.competencias.ParticipanteCompetencia;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Estadistica;
import modelo.partidos.PartidoCompetencia;
import modelo.usuarios.Entrenador;
import presentacion.PFormulario;

/**
 * Acciones del administrador sobre las competencias. Cada botón pide sus datos con un formulario
 * y le pasa todo a la ventana. Lo que se agregue aparece solo en la lista y el detalle, porque observan al gestor.
 */
@SuppressWarnings("serial")
public class PBotonesCompetencias extends JPanel implements ActionListener {

	private static final String LIGA = "Liga a una vuelta";
	private static final String LIGA_IDA_VUELTA = "Liga ida y vuelta";
	private static final String GRUPOS = "Grupos y eliminación";
	private static final String SIN_RESPONSABLE = "Sin entrenador (dos rivales externos)";

	private FCompetenciasAdministrador ventana;

	private JButton bCrear;
	private JButton bRival;
	private JButton bInscribir;
	private JButton bProgramar;
	private JButton bResultado;
	private JButton bEstadistica;
	private JButton bAlineacion;

	public PBotonesCompetencias(FCompetenciasAdministrador ventana) {
		this.ventana = ventana;
		this.setLayout(new GridLayout(2, 4, 5, 5));
		this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

		this.bCrear = this.crearBoton("Crear competencia");
		this.bRival = this.crearBoton("Agregar rival externo");
		this.bInscribir = this.crearBoton("Inscribir equipo del club");
		this.bProgramar = this.crearBoton("Programar partido");
		this.bAlineacion = this.crearBoton("Alineación del partido seleccionado");
		this.bResultado = this.crearBoton("Resultado del partido seleccionado");
		this.bEstadistica = this.crearBoton("Estadística en el partido seleccionado");
	}

	private JButton crearBoton(String texto) {
		JButton boton = new JButton(texto);
		boton.addActionListener(this);
		this.add(boton);
		return boton;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			if (e.getSource() == this.bCrear) {
				this.crearCompetencia();
				return;
			}
			// Las demás acciones son sobre la competencia seleccionada
			Competencia competencia = this.ventana.getCompetenciaSeleccionada();
			if (competencia == null) {
				throw new DatoInvalidoException("Seleccione una competencia de la lista");
			}
			if (e.getSource() == this.bRival) {
				this.agregarRival(competencia);
			} else if (e.getSource() == this.bInscribir) {
				this.inscribirEquipo(competencia);
			} else if (e.getSource() == this.bProgramar) {
				this.programarPartido(competencia);
			} else if (e.getSource() == this.bResultado) {
				this.registrarResultado();
			} else if (e.getSource() == this.bEstadistica) {
				this.registrarEstadistica();
			} else if (e.getSource() == this.bAlineacion) {
				this.definirAlineacion();
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	// HU-A17
	private void crearCompetencia() throws ClubException {
		JTextField tNombre = new JTextField(15);
		JTextField tEntidad = new JTextField(15);
		JTextField tTemporada = new JTextField(String.valueOf(this.ventana.getFechaActual().getYear()), 6);
		JComboBox<DeporteEquipo> cDeporte = new JComboBox<DeporteEquipo>();
		for (DeporteEquipo deporte : this.ventana.getDeportes()) {
			cDeporte.addItem(deporte);
		}
		JComboBox<Categoria> cCategoria = new JComboBox<Categoria>();
		for (Categoria categoria : this.ventana.getCategorias()) {
			cCategoria.addItem(categoria);
		}
		JTextField tNomina = new JTextField(4);
		JTextField tAmarillas = new JTextField("2", 4);
		JComboBox<String> cFormato = new JComboBox<String>();
		cFormato.addItem(LIGA);
		cFormato.addItem(LIGA_IDA_VUELTA);
		cFormato.addItem(GRUPOS);
		JTextField tGrupos = new JTextField(4);
		JTextField tClasificados = new JTextField(4);

		PFormulario formulario = new PFormulario();
		formulario.agregar("Nombre", tNombre);
		formulario.agregar("Entidad organizadora", tEntidad);
		formulario.agregar("Temporada (año)", tTemporada);
		formulario.agregar("Deporte", cDeporte);
		formulario.agregar("Categoría", cCategoria);
		formulario.agregar("Nómina mínima", tNomina);
		formulario.agregar("Amarillas acumuladas que suspenden", tAmarillas);
		formulario.agregar("Formato", cFormato);
		formulario.agregar("Número de grupos (solo grupos)", tGrupos);
		formulario.agregar("Clasificados por grupo (solo grupos)", tClasificados);
		if (!formulario.mostrar(this.ventana, "Crear competencia")) {
			return;
		}

		Formato formato;
		String tipo = (String) cFormato.getSelectedItem();
		if (GRUPOS.equals(tipo)) {
			formato = new GruposEliminacion(PFormulario.leerEntero(tGrupos, "El número de grupos"),
					PFormulario.leerEntero(tClasificados, "Los clasificados por grupo"));
		} else {
			formato = new Liga(LIGA_IDA_VUELTA.equals(tipo));
		}
		Competencia competencia = this.ventana.crearCompetencia(PFormulario.leerTexto(tNombre, "el nombre"),
				PFormulario.leerTexto(tEntidad, "la entidad organizadora"),
				PFormulario.leerEntero(tTemporada, "La temporada"), (DeporteEquipo) cDeporte.getSelectedItem(),
				(Categoria) cCategoria.getSelectedItem(), PFormulario.leerEntero(tNomina, "La nómina mínima"),
				PFormulario.leerEntero(tAmarillas, "Las amarillas que suspenden"), formato);
		this.ventana.mostrarMensaje("Se creó " + competencia);
	}

	// Si la competencia es por grupos, el combo tiene sus grupos; si no, null
	private JComboBox<String> crearComboGrupos(Competencia competencia) {
		if (!(competencia.getFormato() instanceof GruposEliminacion)) {
			return null;
		}
		JComboBox<String> cGrupo = new JComboBox<String>();
		for (String grupo : ((GruposEliminacion) competencia.getFormato()).getGrupos()) {
			cGrupo.addItem(grupo);
		}
		return cGrupo;
	}

	// HU-A17: rivales de otras instituciones
	private void agregarRival(Competencia competencia) throws ClubException {
		JTextField tNombre = new JTextField(15);
		JTextField tInstitucion = new JTextField(15);
		JComboBox<String> cGrupo = this.crearComboGrupos(competencia);
		PFormulario formulario = new PFormulario();
		formulario.agregar("Nombre del rival", tNombre);
		formulario.agregar("Institución", tInstitucion);
		if (cGrupo != null) {
			formulario.agregar("Grupo", cGrupo);
		}
		if (!formulario.mostrar(this.ventana, "Agregar rival a " + competencia.getNombre())) {
			return;
		}
		EquipoExterno rival = this.ventana.agregarRival(competencia, PFormulario.leerTexto(tNombre, "el nombre"),
				PFormulario.leerTexto(tInstitucion, "la institución"),
				cGrupo == null ? null : (String) cGrupo.getSelectedItem());
		this.ventana.mostrarMensaje(rival.getNombre() + " participa en " + competencia.getNombre());
	}

	// HU-A18: primero se elige el equipo y después su nómina
	private void inscribirEquipo(Competencia competencia) throws ClubException {
		List<Equipo> candidatos = this.ventana.getEquiposPara(competencia);
		if (candidatos.isEmpty()) {
			throw new DatoInvalidoException("No hay equipos activos de " + competencia.getDeporte().getNombre() + " "
					+ competencia.getCategoria().getNombre());
		}
		Object elegido = JOptionPane.showInputDialog(this.ventana, "Equipo", "Inscribir equipo",
				JOptionPane.QUESTION_MESSAGE, null, candidatos.toArray(), candidatos.get(0));
		if (elegido == null) {
			return;
		}
		Equipo equipo = (Equipo) elegido;

		// Nómina: todos los jugadores activos aparecen marcados y se pueden desmarcar
		JList<JugadorEquipo> liNomina = new JList<JugadorEquipo>(
				equipo.getJugadoresActivos().toArray(new JugadorEquipo[0]));
		liNomina.setSelectionInterval(0, equipo.getJugadoresActivos().size() - 1);
		liNomina.setVisibleRowCount(8);
		JComboBox<String> cGrupo = this.crearComboGrupos(competencia);
		PFormulario formulario = new PFormulario();
		formulario.agregar("Nómina (mínimo " + competencia.getNominaMinima() + ")", new JScrollPane(liNomina));
		if (cGrupo != null) {
			formulario.agregar("Grupo", cGrupo);
		}
		if (!formulario.mostrar(this.ventana, "Nómina de " + equipo.getNombre())) {
			return;
		}
		List<Integer> numeros = new ArrayList<Integer>();
		for (JugadorEquipo jugador : liNomina.getSelectedValuesList()) {
			numeros.add(jugador.getNumeroCamiseta());
		}
		EquipoInscrito inscrito = this.ventana.inscribirEquipo(competencia, equipo, numeros,
				cGrupo == null ? null : (String) cGrupo.getSelectedItem());
		this.ventana.mostrarMensaje(inscrito.getNombre() + " quedó inscrito con " + inscrito.getNomina().size()
				+ " jugadores en la nómina");
	}

	// HU-A19
	private void programarPartido(Competencia competencia) throws ClubException {
		if (competencia.getParticipantes().size() < 2) {
			throw new DatoInvalidoException("La competencia necesita al menos dos participantes");
		}
		JComboBox<ParticipanteCompetencia> cLocal = new JComboBox<ParticipanteCompetencia>();
		JComboBox<ParticipanteCompetencia> cVisitante = new JComboBox<ParticipanteCompetencia>();
		for (ParticipanteCompetencia participante : competencia.getParticipantes()) {
			cLocal.addItem(participante);
			cVisitante.addItem(participante);
		}
		cVisitante.setSelectedIndex(1);
		JTextField tFecha = new JTextField(this.ventana.getFechaActual().plusDays(7).toString(), 10);
		JTextField tEscenario = new JTextField(12);
		JTextField tFase = new JTextField(12);
		// HU-A19: entrenador responsable; entre dos rivales externos puede no haber
		JComboBox<Object> cResponsable = new JComboBox<Object>();
		for (Entrenador entrenador : this.ventana.getEntrenadores()) {
			cResponsable.addItem(entrenador);
		}
		cResponsable.addItem(SIN_RESPONSABLE);
		PFormulario formulario = new PFormulario();
		formulario.agregar("Local", cLocal);
		formulario.agregar("Visitante", cVisitante);
		formulario.agregar("Fecha (AAAA-MM-DD)", tFecha);
		formulario.agregar("Escenario", tEscenario);
		formulario.agregar("Fase (por ejemplo Fecha 1)", tFase);
		formulario.agregar("Entrenador responsable", cResponsable);
		if (!formulario.mostrar(this.ventana, "Programar partido en " + competencia.getNombre())) {
			return;
		}
		Object elegido = cResponsable.getSelectedItem();
		Entrenador responsable = elegido instanceof Entrenador ? (Entrenador) elegido : null;
		PartidoCompetencia partido = this.ventana.programarPartido(competencia,
				((ParticipanteCompetencia) cLocal.getSelectedItem()).getNombre(),
				((ParticipanteCompetencia) cVisitante.getSelectedItem()).getNombre(),
				PFormulario.leerFecha(tFecha, "La fecha"), PFormulario.leerTexto(tEscenario, "el escenario"),
				PFormulario.leerTexto(tFase, "la fase"), responsable);
		this.ventana.mostrarMensaje("Se programó " + partido);
	}

	private PartidoCompetencia partidoSeleccionado() throws DatoInvalidoException {
		PartidoCompetencia partido = this.ventana.getPartidoSeleccionado();
		if (partido == null) {
			throw new DatoInvalidoException("Seleccione un partido en la lista de partidos");
		}
		return partido;
	}

	private void registrarResultado() throws ClubException {
		PartidoCompetencia partido = this.partidoSeleccionado();
		JTextField tLocal = new JTextField(4);
		JTextField tVisitante = new JTextField(4);
		PFormulario formulario = new PFormulario();
		formulario.agregar(partido.getLocal().getNombre(), tLocal);
		formulario.agregar(partido.getVisitante().getNombre(), tVisitante);
		if (!formulario.mostrar(this.ventana, "Resultado del partido #" + partido.getId())) {
			return;
		}
		this.ventana.registrarResultado(partido, PFormulario.leerEntero(tLocal, "El marcador local"),
				PFormulario.leerEntero(tVisitante, "El marcador visitante"));
		this.ventana.mostrarMensaje("Resultado registrado: " + partido);
	}

	// HU-T05
	private void definirAlineacion() throws ClubException {
		PartidoCompetencia partido = this.partidoSeleccionado();
		List<Equipo> equipos = this.ventana.getEquiposDelClubEn(partido);
		if (equipos.isEmpty()) {
			throw new DatoInvalidoException("En este partido no juega ningún equipo del club");
		}
		PAlineacion formulario = new PAlineacion(partido, equipos);
		if (!formulario.mostrar(this.ventana, "Alineación del partido #" + partido.getId())) {
			return;
		}
		this.ventana.definirAlineacion(partido, formulario.getEquipo(), formulario.getJugadores());
		this.ventana.mostrarMensaje("Alineación de " + formulario.getEquipo().getNombre() + ": "
				+ formulario.getJugadores().size() + " jugadores");
	}

	private void registrarEstadistica() throws ClubException {
		PartidoCompetencia partido = this.partidoSeleccionado();
		List<JugadorEquipo> jugadores = this.ventana.getJugadoresParaEstadistica(partido);
		if (jugadores.isEmpty()) {
			throw new DatoInvalidoException("No hay jugadores alineados sin estadística en este partido");
		}
		PEstadistica formulario = new PEstadistica(partido.getCompetencia().getDeporte().getNombre(), jugadores);
		if (!formulario.mostrar(this.ventana, "Estadística en el partido #" + partido.getId())) {
			return;
		}
		Estadistica estadistica = formulario.crearEstadistica();
		this.ventana.registrarEstadistica(partido, estadistica);
		JugadorEquipo jugador = estadistica.getJugador();
		String mensaje = "Se registró la estadística de " + jugador.getSocio().getNombreCompleto();
		if (jugador.getSuspensionPendiente() != null) {
			mensaje += ". Queda suspendido: " + jugador.getSuspensionPendiente();
		}
		this.ventana.mostrarMensaje(mensaje);
	}
}
