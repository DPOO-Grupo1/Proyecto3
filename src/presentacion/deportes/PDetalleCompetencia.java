package presentacion.deportes;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import excepciones.DatoInvalidoException;
import excepciones.ReglaDeportivaException;
import modelo.competencias.Competencia;
import modelo.competencias.FilaClasificacion;
import modelo.competencias.FilaTabla;
import modelo.competencias.GruposEliminacion;
import modelo.competencias.ParticipanteCompetencia;
import modelo.partidos.PartidoCompetencia;
import presentacion.ModeloTabla;

/**
 * Detalle de la competencia seleccionada: tabla de posiciones (con filtro de grupo), partidos,
 * participantes, goleadores y destacados (HU-S11 y HU-S12). Observa al gestor de competencias:
 * cuando se registra un resultado o una estadística, la tabla se recalcula sola.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PDetalleCompetencia extends JPanel implements Observer, ActionListener {

	private static final String TODOS = "Todos";
	private static final String SIN_INFORMACION = "(sin información disponible)";

	private FConsultaCompetencias ventana;
	private Competencia competencia;

	private JLabel lInfo;
	private JComboBox<String> cGrupo;
	private ModeloTabla mTabla;
	private JTable tTabla;
	private JLabel lClasificados;
	private DefaultListModel<PartidoCompetencia> mPartidos;
	private JList<PartidoCompetencia> liPartidos;
	private DefaultListModel<ParticipanteCompetencia> mParticipantes;
	private DefaultListModel<String> mGoleadores;
	private DefaultListModel<String> mDestacados;

	public PDetalleCompetencia(FConsultaCompetencias ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout(0, 5));
		this.setBorder(BorderFactory.createTitledBorder("Detalle de la competencia"));

		// NORTH: datos generales
		this.lInfo = new JLabel(" ");
		this.add(this.lInfo, BorderLayout.NORTH);

		// CENTER: cuatro secciones iguales
		JPanel pSecciones = new JPanel(new GridLayout(2, 2, 5, 5));

		// Tabla de posiciones
		JPanel pTabla = new JPanel(new BorderLayout());
		pTabla.setBorder(BorderFactory.createTitledBorder("Tabla de posiciones"));
		JPanel pGrupo = new JPanel(new FlowLayout(FlowLayout.LEFT));
		this.cGrupo = new JComboBox<String>();
		this.cGrupo.addActionListener(this);
		pGrupo.add(new JLabel("Grupo"));
		pGrupo.add(this.cGrupo);
		pTabla.add(pGrupo, BorderLayout.NORTH);
		String[] columnas = { "#", "Equipo", "PJ", "PG", "PE", "PP", "A favor", "En contra", "Dif", "Pts" };
		this.mTabla = new ModeloTabla(columnas);
		this.tTabla = new JTable(this.mTabla);
		int[] anchos = { 25, 150, 30, 30, 30, 30, 55, 65, 35, 35 };
		ModeloTabla.ajustarAnchos(this.tTabla, anchos);
		pTabla.add(new JScrollPane(this.tTabla), BorderLayout.CENTER);
		this.lClasificados = new JLabel(" ");
		pTabla.add(this.lClasificados, BorderLayout.SOUTH);
		pSecciones.add(pTabla);

		// Partidos (el administrador selecciona aquí el partido para registrar resultado o estadística)
		this.mPartidos = new DefaultListModel<PartidoCompetencia>();
		this.liPartidos = new JList<PartidoCompetencia>(this.mPartidos);
		this.liPartidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		pSecciones.add(this.crearSeccion("Partidos", this.liPartidos));

		// Participantes
		this.mParticipantes = new DefaultListModel<ParticipanteCompetencia>();
		pSecciones.add(this.crearSeccion("Participantes", new JList<ParticipanteCompetencia>(this.mParticipantes)));

		// Goleadores y destacados, lado a lado
		JPanel pClasificaciones = new JPanel(new GridLayout(1, 2, 5, 0));
		this.mGoleadores = new DefaultListModel<String>();
		this.mDestacados = new DefaultListModel<String>();
		pClasificaciones.add(this.crearSeccion("Goleadores", new JList<String>(this.mGoleadores)));
		pClasificaciones.add(this.crearSeccion("Destacados", new JList<String>(this.mDestacados)));
		pSecciones.add(pClasificaciones);

		pSecciones.setPreferredSize(new Dimension(820, 480));
		this.add(pSecciones, BorderLayout.CENTER);
	}

	private JScrollPane crearSeccion(String titulo, JList<?> lista) {
		JScrollPane scroll = new JScrollPane(lista);
		scroll.setBorder(BorderFactory.createTitledBorder(titulo));
		return scroll;
	}

	public void mostrar(Competencia competencia) {
		this.competencia = competencia;
		this.mPartidos.clear();
		this.mParticipantes.clear();
		this.mGoleadores.clear();
		this.mDestacados.clear();
		this.cargarGrupos();
		if (competencia == null) {
			this.lInfo.setText(" ");
			this.mTabla.limpiar();
			this.lClasificados.setText(" ");
			return;
		}
		this.lInfo.setText("Organiza " + competencia.getEntidadOrganizadora() + ". Nómina mínima: "
				+ competencia.getNominaMinima() + ". Desempate: " + competencia.getFormato().getCriterioDesempate());
		this.llenarTabla();
		for (PartidoCompetencia partido : competencia.getPartidos()) {
			this.mPartidos.addElement(partido);
		}
		for (ParticipanteCompetencia participante : competencia.getParticipantes()) {
			this.mParticipantes.addElement(participante);
		}
		this.llenarClasificaciones();
	}

	// Los grupos cambian con la competencia; sin el listener mientras se llenan, para no recalcular de más
	private void cargarGrupos() {
		String anterior = (String) this.cGrupo.getSelectedItem();
		this.cGrupo.removeActionListener(this);
		this.cGrupo.removeAllItems();
		this.cGrupo.addItem(TODOS);
		if (this.competencia != null && this.competencia.getFormato() instanceof GruposEliminacion) {
			for (String grupo : ((GruposEliminacion) this.competencia.getFormato()).getGrupos()) {
				this.cGrupo.addItem(grupo);
			}
			if (anterior != null) {
				this.cGrupo.setSelectedItem(anterior);
			}
		}
		this.cGrupo.setEnabled(this.cGrupo.getItemCount() > 1);
		this.cGrupo.addActionListener(this);
	}

	private void llenarTabla() {
		this.mTabla.limpiar();
		if (this.competencia == null) {
			return;
		}
		String grupo = (String) this.cGrupo.getSelectedItem();
		if (TODOS.equals(grupo)) {
			grupo = null;
		}
		try {
			int posicion = 1;
			for (FilaTabla fila : this.ventana.consultarTabla(this.competencia, grupo)) {
				Object[] datos = { posicion, fila.getParticipante().getNombre(), fila.getJugados(), fila.getGanados(),
						fila.getEmpatados(), fila.getPerdidos(), fila.getAFavor(), fila.getEnContra(),
						fila.getDiferencia(), fila.getPuntos() };
				this.mTabla.agregarFila(datos);
				posicion++;
			}
		} catch (DatoInvalidoException e) {
			this.lClasificados.setText(e.getMessage());
			return;
		}
		List<ParticipanteCompetencia> clasificados = this.ventana.consultarClasificados(this.competencia);
		String texto = "Clasifican: ";
		for (int i = 0; i < clasificados.size(); i++) {
			texto += (i > 0 ? ", " : "") + clasificados.get(i).getNombre();
		}
		this.lClasificados.setText(clasificados.isEmpty() ? SIN_INFORMACION : texto);
	}

	private void llenarClasificaciones() {
		try {
			for (FilaClasificacion fila : this.ventana.consultarGoleadores(this.competencia)) {
				this.mGoleadores.addElement(fila.toString());
			}
		} catch (ReglaDeportivaException e) {
			// La tabla de goleadores solo existe en fútbol
			this.mGoleadores.addElement(e.getMessage());
		}
		for (FilaClasificacion fila : this.ventana.consultarDestacados(this.competencia)) {
			this.mDestacados.addElement(fila.toString());
		}
		if (this.mGoleadores.isEmpty()) {
			this.mGoleadores.addElement(SIN_INFORMACION);
		}
		if (this.mDestacados.isEmpty()) {
			this.mDestacados.addElement(SIN_INFORMACION);
		}
	}

	public PartidoCompetencia getPartidoSeleccionado() {
		return this.liPartidos.getSelectedValue();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		// Cambió el grupo
		this.llenarTabla();
	}

	@Override
	public void update(Observable o, Object arg) {
		this.mostrar(this.competencia);
	}
}
