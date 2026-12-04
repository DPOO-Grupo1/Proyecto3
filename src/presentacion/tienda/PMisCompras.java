package presentacion.tienda;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import modelo.tienda.DetalleVenta;
import modelo.tienda.Venta;
import modelo.tienda.VentaCafeteria;
import modelo.usuarios.Cliente;
import presentacion.ModeloTabla;

/**
 * Puntos de fidelidad y compras del usuario (RF5). Observa al gestor de tienda:
 * después de cada compra se recargan los puntos y la tabla.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMisCompras extends JPanel implements Observer {

	private FTienda ventana;
	private JLabel lPuntos;
	private ModeloTabla modelo;

	public PMisCompras(FTienda ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: los puntos
		JPanel pPuntos = new JPanel(new FlowLayout(FlowLayout.LEFT));
		this.lPuntos = new JLabel();
		pPuntos.add(this.lPuntos);
		this.add(pPuntos, BorderLayout.NORTH);

		// CENTER: las compras
		this.modelo = new ModeloTabla(new String[] { "Fecha", "Lugar", "Productos", "Total", "Puntos ganados" });
		JTable tabla = new JTable(this.modelo);
		ModeloTabla.ajustarAnchos(tabla, new int[] { 120, 70, 300, 80, 90 });
		JScrollPane scroll = new JScrollPane(tabla);
		scroll.setBorder(BorderFactory.createTitledBorder("Mis compras"));
		this.add(scroll, BorderLayout.CENTER);
	}

	public void actualizar() {
		Cliente cliente = this.ventana.getCliente();
		this.lPuntos.setText("Tengo " + cliente.getPuntosFidelidad() + " puntos (1 punto = $1)");

		this.modelo.limpiar();
		for (Venta venta : cliente.getCompras()) {
			String lugar = "Tienda";
			if (venta instanceof VentaCafeteria) {
				lugar = "Cafetería";
			}
			String fecha = venta.getFechaHora().toLocalDate() + " " + venta.getFechaHora().toLocalTime();
			this.modelo.agregarFila(new Object[] { fecha, lugar, this.textoProductos(venta),
					(long) venta.getMontoTotal(), venta.calcularPuntosGenerados() });
		}
	}

	// Ejemplo: "2 Café americano, 1 Agua"
	private String textoProductos(Venta venta) {
		String texto = "";
		for (DetalleVenta detalle : venta.getDetalles()) {
			if (!texto.isEmpty()) {
				texto += ", ";
			}
			texto += detalle.getCantidad() + " " + detalle.getProducto().getNombre();
		}
		return texto;
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
