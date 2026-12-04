package presentacion.academias;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import excepciones.ClubException;
import modelo.academias.Disciplina;
import modelo.academias.EstadisticaPractica;
import modelo.academias.PartidoPractica;
import modelo.usuarios.Socio;
import presentacion.ModeloTabla;
import presentacion.PFormulario;

/**
 * Partidos de práctica del socio. Sin filtro muestra todos (programados, jugados y cancelados);
 * con una disciplina muestra el historial de partidos jugados en un rango de fechas, en orden
 * cronológico y con el ELO actual (HU-S07).
 * Abajo se ven las estadísticas del partido seleccionado.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMisPartidos extends JPanel implements Observer, ActionListener, ListSelectionListener {

	private static final String TODAS = "Todas (incluye programados)";

	private FAcademiasSocio ventana;

	private JComboBox<Object> cDisciplina;
	private JTextField tDesde;
	private JTextField tHasta;
	private JButton bFiltrar;

	private List<PartidoPractica> partidos;
	private ModeloTabla modelo;
	private JTable tabla;
	private JTextArea taDetalle;
	private JLabel lEloActual;

	public PMisPartidos(FAcademiasSocio ventana) {
		this.ventana = ventana;
		this.partidos = new ArrayList<PartidoPractica>();
		this.setLayout(new BorderLayout());

		// NORTH: filtros del historial
		JPanel pFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		this.cDisciplina = new JComboBox<Object>();
		this.cDisciplina.addItem(TODAS);
		for (Disciplina disciplina : ventana.getDisciplinas()) {
			this.cDisciplina.addItem(disciplina);
		}
		this.tDesde = new JTextField(8);
		this.tHasta = new JTextField(8);
		this.bFiltrar = new JButton("Filtrar");
		this.bFiltrar.addActionListener(this);
		pFiltros.add(new JLabel("Disciplina"));
		pFiltros.add(this.cDisciplina);
		pFiltros.add(new JLabel("Desde"));
		pFiltros.add(this.tDesde);
		pFiltros.add(new JLabel("Hasta"));
		pFiltros.add(this.tHasta);
		pFiltros.add(this.bFiltrar);
		this.lEloActual = new JLabel();
		pFiltros.add(this.lEloActual);
		this.add(pFiltros, BorderLayout.NORTH);

		// CENTER: partidos
		this.modelo = new ModeloTabla(new String[] { "Partido", "Fecha", "Disciplina", "Participantes", "Estado", "Ganador" });
		this.tabla = new JTable(this.modelo);
		this.tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		this.tabla.getSelectionModel().addListSelectionListener(this);
		ModeloTabla.ajustarAnchos(this.tabla, new int[] { 60, 90, 100, 300, 90, 140 });
		this.add(new JScrollPane(this.tabla), BorderLayout.CENTER);

		// SOUTH: estadísticas del partido seleccionado
		this.taDetalle = new JTextArea(5, 40);
		this.taDetalle.setEditable(false);
		JScrollPane scroll = new JScrollPane(this.taDetalle);
		scroll.setBorder(BorderFactory.createTitledBorder("Estadísticas del partido seleccionado"));
		this.add(scroll, BorderLayout.SOUTH);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		this.partidos.clear();
		this.taDetalle.setText("");
		this.lEloActual.setText("");
		try {
			Object filtro = this.cDisciplina.getSelectedItem();
			if (filtro instanceof Disciplina) {
				// HU-S07: el historial de una disciplina se muestra con el ELO actual
				Integer elo = this.ventana.getEloActual((Disciplina) filtro);
				if (elo != null) {
					this.lEloActual.setText("   ELO actual: " + elo);
				}
				LocalDate desde = this.leerFechaOpcional(this.tDesde, "La fecha desde");
				LocalDate hasta = this.leerFechaOpcional(this.tHasta, "La fecha hasta");
				this.partidos.addAll(this.ventana.consultarHistorial((Disciplina) filtro, desde, hasta));
			} else {
				this.partidos.addAll(this.ventana.consultarMisPartidos());
			}
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
		for (PartidoPractica partido : this.partidos) {
			this.modelo.agregarFila(new Object[] { partido.getId(), partido.getReserva().getFecha(),
					partido.getReserva().getInstalacion().getDisciplina(), this.describirParticipantes(partido),
					this.describirEstado(partido), partido.getGanador() == null ? "" : partido.getGanador().getNombreCompleto() });
		}
	}

	private LocalDate leerFechaOpcional(JTextField campo, String nombre) throws ClubException {
		if (campo.getText().trim().isEmpty()) {
			return null;
		}
		return PFormulario.leerFecha(campo, nombre);
	}

	private String describirParticipantes(PartidoPractica partido) {
		String texto = "";
		for (Socio socio : partido.getParticipantes()) {
			if (!texto.isEmpty()) {
				texto += ", ";
			}
			texto += socio.getNombreCompleto();
		}
		return texto;
	}

	private String describirEstado(PartidoPractica partido) {
		if (partido.estaCancelado()) {
			return "cancelado";
		}
		if (partido.isJugado()) {
			return "jugado";
		}
		return "programado";
	}

	private void mostrarDetalle(PartidoPractica partido) {
		String texto = "";
		for (Socio socio : partido.getParticipantes()) {
			EstadisticaPractica estadistica = partido.getEstadistica(socio);
			texto += socio.getNombreCompleto() + ": " + (estadistica == null ? "sin datos" : estadistica.toString()) + "\n";
		}
		this.taDetalle.setText(texto);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.bFiltrar) {
			this.actualizar();
		}
	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		int fila = this.tabla.getSelectedRow();
		if (!e.getValueIsAdjusting() && fila >= 0) {
			this.mostrarDetalle(this.partidos.get(fila));
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
