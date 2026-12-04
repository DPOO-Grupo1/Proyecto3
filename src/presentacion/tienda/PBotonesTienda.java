package presentacion.tienda;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.tienda.Producto;
import modelo.tienda.Venta;
import modelo.tienda.VentaCafeteria;
import modelo.torneos.BonoDescuento;
import presentacion.PFormulario;

/**
 * Acciones de la tienda: comprar en la tienda (RF3), comprar en la cafetería (RF4) y ver los bonos.
 * El formulario de compra trae una fila por producto con la cantidad (0 = no lo lleva).
 */
@SuppressWarnings("serial")
public class PBotonesTienda extends JPanel implements ActionListener {

	private static final String SIN_BONO = "Sin bono";

	private FTienda ventana;

	private JButton bTienda;
	private JButton bCafeteria;
	private JButton bBonos;

	public PBotonesTienda(FTienda ventana) {
		this.ventana = ventana;

		this.bTienda = new JButton("Comprar en tienda");
		this.bCafeteria = new JButton("Comprar en cafetería");
		this.bBonos = new JButton("Ver mis bonos");
		this.bTienda.addActionListener(this);
		this.bCafeteria.addActionListener(this);
		this.bBonos.addActionListener(this);
		this.add(this.bTienda);
		this.add(this.bCafeteria);
		this.add(this.bBonos);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			if (e.getSource() == this.bTienda) {
				this.comprar(false);
			} else if (e.getSource() == this.bCafeteria) {
				this.comprar(true);
			} else if (e.getSource() == this.bBonos) {
				this.verBonos();
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	/**
	 * Arma el formulario de compra. La cafetería pide además la propina y avisa de los alérgenos.
	 */
	private void comprar(boolean cafeteria) throws ClubException {
		List<Producto> productos = this.ventana.getProductosTienda();
		if (cafeteria) {
			productos = this.ventana.getProductosCafeteria();
		}

		// Una fila por producto con su cantidad
		PFormulario formulario = new PFormulario();
		JTextField[] tCantidades = new JTextField[productos.size()];
		for (int i = 0; i < productos.size(); i++) {
			tCantidades[i] = new JTextField("0");
			formulario.agregar(productos.get(i).toString(), tCantidades[i]);
		}

		// Descuentos: bono de torneo o código (no son acumulables), y puntos
		JComboBox<Object> cBono = new JComboBox<Object>();
		cBono.addItem(SIN_BONO);
		for (BonoDescuento bono : this.ventana.getBonosDisponibles()) {
			cBono.addItem(bono);
		}
		JTextField tCodigo = new JTextField();
		JTextField tPuntos = new JTextField("0");
		JTextField tPropina = new JTextField("10");
		formulario.agregar("Bono de torneo", cBono);
		formulario.agregar("Código de descuento (opcional)", tCodigo);
		formulario.agregar("Puntos a redimir (tengo " + this.ventana.getCliente().getPuntosFidelidad() + ")",
				tPuntos);
		if (cafeteria) {
			formulario.agregar("Propina (%)", tPropina);
		}

		String lugar = cafeteria ? "cafetería" : "tienda";
		if (!formulario.mostrar(this.ventana, "Comprar en " + lugar)) {
			return;
		}

		// Carrito: solo los productos con cantidad mayor a 0
		Map<String, Integer> carrito = new HashMap<String, Integer>();
		for (int i = 0; i < productos.size(); i++) {
			int cantidad = PFormulario.leerEntero(tCantidades[i], "La cantidad de " + productos.get(i).getNombre());
			if (cantidad > 0) {
				carrito.put(productos.get(i).getNombre(), cantidad);
			}
		}

		Integer idBono = null;
		if (cBono.getSelectedItem() instanceof BonoDescuento) {
			idBono = ((BonoDescuento) cBono.getSelectedItem()).getId();
		}
		Integer codigo = null;
		if (!tCodigo.getText().trim().isEmpty()) {
			codigo = PFormulario.leerEntero(tCodigo, "El código");
		}
		int puntos = PFormulario.leerEntero(tPuntos, "Los puntos");

		Venta venta;
		if (cafeteria) {
			// Aviso de alérgenos antes de comprar
			List<String> alergenos = this.ventana.consultarAlergenos(carrito);
			if (!alergenos.isEmpty()) {
				int respuesta = JOptionPane.showConfirmDialog(this.ventana,
						"Su pedido contiene: " + String.join(", ", alergenos) + ". ¿Continuar?", "Alérgenos",
						JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
				if (respuesta != JOptionPane.YES_OPTION) {
					return;
				}
			}
			int propina = PFormulario.leerEntero(tPropina, "La propina");
			venta = this.ventana.comprarEnCafeteria(carrito, codigo, puntos, propina, idBono);
		} else {
			venta = this.ventana.comprarEnTienda(carrito, codigo, puntos, idBono);
		}
		this.ventana.mostrarMensaje(this.resumen(venta));
	}

	private String resumen(Venta venta) {
		String texto = "Compra registrada\n";
		texto += "Subtotal: $" + (long) venta.getSubtotal() + "\n";
		texto += "Impuesto: $" + (long) venta.calcularImpuesto() + "\n";
		texto += "Descuento: $" + (long) venta.getDescuento() + "\n";
		texto += "Puntos redimidos: $" + venta.getPuntosRedimidos() + "\n";
		if (venta instanceof VentaCafeteria) {
			texto += "Propina: $" + (long) venta.calcularPropina() + "\n";
		}
		texto += "Total: $" + (long) venta.getMontoTotal() + "\n";
		texto += "Ganó " + venta.calcularPuntosGenerados() + " puntos";
		return texto;
	}

	private void verBonos() {
		List<BonoDescuento> bonos = this.ventana.getBonos();
		String texto = "No tiene bonos de torneos";
		if (!bonos.isEmpty()) {
			texto = "";
			for (BonoDescuento bono : bonos) {
				texto += bono + "\n";
			}
		}
		JOptionPane.showMessageDialog(this.ventana, texto, "Mis bonos", JOptionPane.INFORMATION_MESSAGE);
	}
}
