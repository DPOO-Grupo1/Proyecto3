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
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import modelo.deportes.Equipo;

/**
 * Lista de equipos (todos para el administrador, los suyos para el entrenador). Observa al gestor de deportes:
 * cuando cambia algo, vuelve a cargar la lista sin perder la selección.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PListaEquipos extends JPanel implements Observer, ListSelectionListener {

	private DefaultListModel<Equipo> modelo;
	private JList<Equipo> liEquipos;
	private FEquipos ventana;

	public PListaEquipos(FEquipos ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());
		this.setBorder(BorderFactory.createTitledBorder("Equipos"));

		this.modelo = new DefaultListModel<Equipo>();
		this.liEquipos = new JList<Equipo>(this.modelo);
		this.liEquipos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		this.liEquipos.addListSelectionListener(this);

		JScrollPane scroll = new JScrollPane(this.liEquipos);
		scroll.setPreferredSize(new Dimension(260, 380));
		this.add(scroll, BorderLayout.CENTER);
	}

	/**
	 * Vuelve a cargar los equipos que le da la ventana y conserva el que estaba seleccionado.
	 */
	public void actualizar() {
		Equipo seleccionado = this.getSeleccionado();
		this.modelo.clear();
		for (Equipo equipo : this.ventana.getEquipos()) {
			this.modelo.addElement(equipo);
		}
		if (seleccionado != null) {
			this.liEquipos.setSelectedValue(seleccionado, true);
		} else if (!this.modelo.isEmpty()) {
			this.liEquipos.setSelectedIndex(0);
		}
	}

	public Equipo getSeleccionado() {
		return this.liEquipos.getSelectedValue();
	}

	public void seleccionar(Equipo equipo) {
		this.liEquipos.setSelectedValue(equipo, true);
	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		// Con el mouse el evento llega dos veces; se ignora el intermedio
		if (!e.getValueIsAdjusting()) {
			this.ventana.cambiarEquipo(this.getSeleccionado());
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
