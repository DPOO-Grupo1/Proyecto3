package presentacion.personal;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.personal.Sugerencia;
import presentacion.PFormulario;

/**
 * Sugerencias de productos del empleado (RF21) y su estado.
 * Observa al gestor de personal: cuando el administrador aprueba o rechaza, la lista se recarga.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMisSugerencias extends JPanel implements Observer, ActionListener {

	private FTurnosEmpleado ventana;
	private DefaultListModel<Sugerencia> modelo;
	private JButton bSugerir;

	public PMisSugerencias(FTurnosEmpleado ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		this.modelo = new DefaultListModel<Sugerencia>();
		JScrollPane scroll = new JScrollPane(new JList<Sugerencia>(this.modelo));
		scroll.setBorder(BorderFactory.createTitledBorder("Mis sugerencias"));
		this.add(scroll, BorderLayout.CENTER);

		JPanel pBotones = new JPanel();
		this.bSugerir = new JButton("Sugerir un producto");
		this.bSugerir.addActionListener(this);
		pBotones.add(this.bSugerir);
		this.add(pBotones, BorderLayout.SOUTH);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.clear();
		for (Sugerencia sugerencia : this.ventana.getMisSugerencias()) {
			this.modelo.addElement(sugerencia);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		JTextField tNombre = new JTextField();
		JComboBox<String> cTipo = new JComboBox<String>(new String[] { "Artículo", "Bebida", "Snack" });
		JTextField tDescripcion = new JTextField(20);

		PFormulario formulario = new PFormulario();
		formulario.agregar("Nombre del producto", tNombre);
		formulario.agregar("Tipo", cTipo);
		formulario.agregar("Descripción", tDescripcion);
		if (!formulario.mostrar(this.ventana, "Sugerir un producto")) {
			return;
		}
		try {
			Sugerencia sugerencia = this.ventana.sugerirProducto(PFormulario.leerTexto(tNombre, "el nombre"),
					(String) cTipo.getSelectedItem(), PFormulario.leerTexto(tDescripcion, "la descripción"));
			this.ventana.mostrarMensaje("Se envió la sugerencia: " + sugerencia);
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
