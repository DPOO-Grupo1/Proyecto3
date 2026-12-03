package presentacion.deportes;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import modelo.partidos.Partido;

/**
 * Partidos del entrenador: los internos y los oficiales de los que es responsable.
 * Aquí se selecciona el partido para la alineación, el resultado o una estadística.
 * Observa a los gestores de deportes y de competencias.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PPartidosEntrenador extends JPanel implements Observer {

	private FEquiposEntrenador ventana;

	private DefaultListModel<Partido> modelo;
	private JList<Partido> liPartidos;

	public PPartidosEntrenador(FEquiposEntrenador ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());
		this.setBorder(BorderFactory.createTitledBorder("Partidos internos y oficiales a mi cargo"));

		this.modelo = new DefaultListModel<Partido>();
		this.liPartidos = new JList<Partido>(this.modelo);
		this.liPartidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JScrollPane scroll = new JScrollPane(this.liPartidos);
		scroll.setPreferredSize(new Dimension(420, 380));
		this.add(scroll, BorderLayout.CENTER);
	}

	public void actualizar() {
		Partido seleccionado = this.getSeleccionado();
		this.modelo.clear();
		for (Partido partido : this.ventana.getPartidos()) {
			this.modelo.addElement(partido);
		}
		if (seleccionado != null) {
			this.liPartidos.setSelectedValue(seleccionado, true);
		}
	}

	public Partido getSeleccionado() {
		return this.liPartidos.getSelectedValue();
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
