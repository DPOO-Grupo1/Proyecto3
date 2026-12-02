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

import modelo.partidos.PartidoInterno;

/**
 * Partidos internos del club. El entrenador selecciona aquí el partido para registrar
 * su resultado o una estadística. Observa al gestor de deportes.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PPartidosInternos extends JPanel implements Observer {

	private FEquiposEntrenador ventana;

	private DefaultListModel<PartidoInterno> modelo;
	private JList<PartidoInterno> liPartidos;

	public PPartidosInternos(FEquiposEntrenador ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());
		this.setBorder(BorderFactory.createTitledBorder("Partidos internos"));

		this.modelo = new DefaultListModel<PartidoInterno>();
		this.liPartidos = new JList<PartidoInterno>(this.modelo);
		this.liPartidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JScrollPane scroll = new JScrollPane(this.liPartidos);
		scroll.setPreferredSize(new Dimension(380, 380));
		this.add(scroll, BorderLayout.CENTER);
	}

	public void actualizar() {
		PartidoInterno seleccionado = this.getSeleccionado();
		this.modelo.clear();
		for (PartidoInterno partido : this.ventana.getPartidosInternos()) {
			this.modelo.addElement(partido);
		}
		if (seleccionado != null) {
			this.liPartidos.setSelectedValue(seleccionado, true);
		}
	}

	public PartidoInterno getSeleccionado() {
		return this.liPartidos.getSelectedValue();
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
