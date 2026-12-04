package presentacion.tienda;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import excepciones.ClubException;
import modelo.tienda.Producto;
import modelo.tienda.Ubicacion;
import presentacion.ModeloTabla;

/**
 * Tabla con el inventario de la ubicación escogida (RF29).
 * Observa al gestor de tienda: después de una venta, un movimiento o un reabastecimiento se recarga sola.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PTablaInventario extends JPanel implements Observer, ActionListener {

	private FInventario ventana;
	private JComboBox<Ubicacion> cUbicacion;
	private ModeloTabla modelo;

	public PTablaInventario(FInventario ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// filtro de ubicación
		JPanel pFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pFiltro.add(new JLabel("Ubicación"));
		this.cUbicacion = new JComboBox<Ubicacion>();
		for (Ubicacion ubicacion : ventana.getUbicaciones()) {
			this.cUbicacion.addItem(ubicacion);
		}
		this.cUbicacion.addActionListener(this);
		pFiltro.add(this.cUbicacion);
		this.add(pFiltro, BorderLayout.NORTH);

		// tabla
		this.modelo = new ModeloTabla(new String[] { "Producto", "Precio", "Unidades" });
		JTable tabla = new JTable(this.modelo);
		this.add(new JScrollPane(tabla), BorderLayout.CENTER);
	}

	public void actualizar() {
		this.modelo.limpiar();
		Ubicacion ubicacion = this.getUbicacionSeleccionada();
		if (ubicacion == null) {
			return;
		}
		try {
			Map<Producto, Integer> inventario = this.ventana.consultarInventario(ubicacion);
			for (Producto producto : inventario.keySet()) {
				this.modelo.agregarFila(new Object[] { producto.getNombre(), producto.getPrecio(),
						inventario.get(producto) });
			}
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
	}

	public Ubicacion getUbicacionSeleccionada() {
		return (Ubicacion) this.cUbicacion.getSelectedItem();
	}

	// cambió la ubicación en el combo
	@Override
	public void actionPerformed(ActionEvent e) {
		this.actualizar();
	}

	// el gestor de tienda avisó que algo cambió
	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}