package presentacion.deportes;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import modelo.competencias.Competencia;

/**
 * Lista de competencias con filtros por deporte y categoría (HU-S11).
 * Observa al gestor de competencias para mostrar las nuevas.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PListaCompetencias extends JPanel implements Observer, ActionListener, ListSelectionListener {

	private static final String TODOS = "Todos";

	private FConsultaCompetencias ventana;

	private JComboBox<String> cDeporte;
	private JComboBox<String> cCategoria;
	private DefaultListModel<Competencia> modelo;
	private JList<Competencia> liCompetencias;

	public PListaCompetencias(FConsultaCompetencias ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout(0, 5));
		this.setBorder(BorderFactory.createTitledBorder("Competencias"));

		// NORTH: filtros
		this.cDeporte = new JComboBox<String>();
		this.cDeporte.addItem(TODOS);
		for (String deporte : ventana.getNombresDeportes()) {
			this.cDeporte.addItem(deporte);
		}
		this.cCategoria = new JComboBox<String>();
		this.cCategoria.addItem(TODOS);
		for (String categoria : ventana.getNombresCategorias()) {
			this.cCategoria.addItem(categoria);
		}
		this.cDeporte.addActionListener(this);
		this.cCategoria.addActionListener(this);
		JPanel pFiltros = new JPanel(new GridLayout(2, 2, 5, 5));
		pFiltros.add(new JLabel("Deporte"));
		pFiltros.add(this.cDeporte);
		pFiltros.add(new JLabel("Categoría"));
		pFiltros.add(this.cCategoria);
		this.add(pFiltros, BorderLayout.NORTH);

		// CENTER: competencias que cumplen los filtros
		this.modelo = new DefaultListModel<Competencia>();
		this.liCompetencias = new JList<Competencia>(this.modelo);
		this.liCompetencias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		this.liCompetencias.addListSelectionListener(this);
		JScrollPane scroll = new JScrollPane(this.liCompetencias);
		scroll.setPreferredSize(new Dimension(280, 300));
		this.add(scroll, BorderLayout.CENTER);
	}

	public void actualizar() {
		Competencia seleccionada = this.getSeleccionada();
		String deporte = this.filtro(this.cDeporte);
		String categoria = this.filtro(this.cCategoria);
		this.modelo.clear();
		for (Competencia competencia : this.ventana.consultarCompetencias(deporte, categoria)) {
			this.modelo.addElement(competencia);
		}
		if (seleccionada != null && this.modelo.contains(seleccionada)) {
			this.liCompetencias.setSelectedValue(seleccionada, true);
		} else if (!this.modelo.isEmpty()) {
			this.liCompetencias.setSelectedIndex(0);
		} else {
			this.ventana.cambiarCompetencia(null);
		}
	}

	// "Todos" quiere decir sin filtro
	private String filtro(JComboBox<String> combo) {
		String valor = (String) combo.getSelectedItem();
		return TODOS.equals(valor) ? null : valor;
	}

	public Competencia getSeleccionada() {
		return this.liCompetencias.getSelectedValue();
	}

	public void seleccionar(Competencia competencia) {
		this.liCompetencias.setSelectedValue(competencia, true);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		this.actualizar();
	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		if (!e.getValueIsAdjusting()) {
			this.ventana.cambiarCompetencia(this.getSeleccionada());
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
