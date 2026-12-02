package presentacion.torneos;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import modelo.torneos.Torneo;

/**
 * Lista de torneos con filtro por estado (HU-TI09). Observa al gestor de torneos.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PListaTorneos extends JPanel implements Observer, ActionListener, ListSelectionListener {

	private FTorneos ventana;

	private JComboBox<String> cFiltro;
	private DefaultListModel<Torneo> modelo;
	private JList<Torneo> liTorneos;

	public PListaTorneos(FTorneos ventana, List<String> filtros) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout(0, 5));
		this.setBorder(BorderFactory.createTitledBorder("Torneos"));

		// NORTH: filtro
		this.cFiltro = new JComboBox<String>();
		for (String filtro : filtros) {
			this.cFiltro.addItem(filtro);
		}
		this.cFiltro.addActionListener(this);
		JPanel pFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pFiltro.add(new JLabel("Mostrar"));
		pFiltro.add(this.cFiltro);
		this.add(pFiltro, BorderLayout.NORTH);

		// CENTER: torneos
		this.modelo = new DefaultListModel<Torneo>();
		this.liTorneos = new JList<Torneo>(this.modelo);
		this.liTorneos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		this.liTorneos.addListSelectionListener(this);
		JScrollPane scroll = new JScrollPane(this.liTorneos);
		scroll.setPreferredSize(new Dimension(300, 350));
		this.add(scroll, BorderLayout.CENTER);
	}

	public void actualizar() {
		Torneo seleccionado = this.getSeleccionado();
		this.modelo.clear();
		for (Torneo torneo : this.ventana.consultarTorneos((String) this.cFiltro.getSelectedItem())) {
			this.modelo.addElement(torneo);
		}
		if (seleccionado != null && this.modelo.contains(seleccionado)) {
			this.liTorneos.setSelectedValue(seleccionado, true);
		} else if (!this.modelo.isEmpty()) {
			this.liTorneos.setSelectedIndex(0);
		} else {
			this.ventana.cambiarTorneo(null);
		}
	}

	public Torneo getSeleccionado() {
		return this.liTorneos.getSelectedValue();
	}

	public void seleccionar(Torneo torneo) {
		this.liTorneos.setSelectedValue(torneo, true);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		this.actualizar();
	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		if (!e.getValueIsAdjusting()) {
			this.ventana.cambiarTorneo(this.getSeleccionado());
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
