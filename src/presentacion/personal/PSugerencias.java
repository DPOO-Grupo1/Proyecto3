package presentacion.personal;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import excepciones.ClubException;
import modelo.personal.Sugerencia;

/**
 * Sugerencias de productos de los empleados (RF32): el administrador aprueba o rechaza
 * la seleccionada. Para rechazar debe dar un motivo.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PSugerencias extends JPanel implements Observer, ActionListener {

	private FPersonal ventana;
	private DefaultListModel<Sugerencia> modelo;
	private JList<Sugerencia> liSugerencias;
	private JButton bAprobar;
	private JButton bRechazar;

	public PSugerencias(FPersonal ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		this.modelo = new DefaultListModel<Sugerencia>();
		this.liSugerencias = new JList<Sugerencia>(this.modelo);
		JScrollPane scroll = new JScrollPane(this.liSugerencias);
		scroll.setBorder(BorderFactory.createTitledBorder("Sugerencias de productos"));
		this.add(scroll, BorderLayout.CENTER);

		JPanel pBotones = new JPanel();
		this.bAprobar = new JButton("Aprobar");
		this.bRechazar = new JButton("Rechazar");
		this.bAprobar.addActionListener(this);
		this.bRechazar.addActionListener(this);
		pBotones.add(this.bAprobar);
		pBotones.add(this.bRechazar);
		this.add(pBotones, BorderLayout.SOUTH);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.clear();
		for (Sugerencia sugerencia : this.ventana.getSugerencias()) {
			this.modelo.addElement(sugerencia);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Sugerencia sugerencia = this.liSugerencias.getSelectedValue();
		if (sugerencia == null) {
			this.ventana.mostrarError(new Exception("Seleccione una sugerencia de la lista"));
			return;
		}
		try {
			if (e.getSource() == this.bAprobar) {
				this.ventana.resolverSugerencia(sugerencia, true, null);
				this.ventana.mostrarMensaje("Aprobada. Ya puede registrar el producto en la ventana de inventario");
			} else {
				String motivo = JOptionPane.showInputDialog(this.ventana, "Motivo del rechazo", "Rechazar",
						JOptionPane.QUESTION_MESSAGE);
				if (motivo != null) {
					this.ventana.resolverSugerencia(sugerencia, false, motivo);
				}
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
