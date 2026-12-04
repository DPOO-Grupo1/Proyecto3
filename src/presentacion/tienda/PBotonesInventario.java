package presentacion.tienda;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.tienda.Articulo;
import modelo.tienda.Bebida;
import modelo.tienda.Producto;
import modelo.tienda.Snack;
import modelo.tienda.Ubicacion;
import presentacion.PFormulario;

/**
 * Acciones sobre el inventario: reabastecer (RF31) y mover productos entre ubicaciones (RF30).
 * Cada botón pide los datos en un formulario y le pide a la ventana que llame al gestor.
 */
@SuppressWarnings("serial")
public class PBotonesInventario extends JPanel implements ActionListener {

	private FInventario ventana;

	private JButton bReabastecer;
	private JButton bMover;
	private JButton bRegistrar;

	public PBotonesInventario(FInventario ventana) {
		this.ventana = ventana;

		// JPanel usa FlowLayout: los botones quedan uno al lado del otro
		this.bReabastecer = new JButton("Reabastecer");
		this.bMover = new JButton("Mover productos");
		this.bReabastecer.addActionListener(this);
		this.bMover.addActionListener(this);
		this.add(this.bReabastecer);
		this.add(this.bMover);
		this.bRegistrar = new JButton("Registrar producto");
		this.bRegistrar.addActionListener(this);
		this.add(this.bRegistrar);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			if (e.getSource() == this.bReabastecer) {
				this.reabastecer();
			} else if (e.getSource() == this.bMover) {
				this.mover();
			} else if (e.getSource() == this.bRegistrar) {
				this.registrar();
			}
			} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	private void reabastecer() throws ClubException {
		// Formulario: producto, ubicación y cantidad
		JComboBox<Producto> cProducto = this.comboProductos();
		JComboBox<Ubicacion> cUbicacion = this.comboUbicaciones();
		JTextField tCantidad = new JTextField();

		PFormulario formulario = new PFormulario();
		formulario.agregar("Producto", cProducto);
		formulario.agregar("Ubicación", cUbicacion);
		formulario.agregar("Unidades que llegan", tCantidad);

		if (formulario.mostrar(this.ventana, "Reabastecer")) {
			int cantidad = PFormulario.leerEntero(tCantidad, "Las unidades");
			this.ventana.reabastecer((Producto) cProducto.getSelectedItem(),
					(Ubicacion) cUbicacion.getSelectedItem(), cantidad);
			this.ventana.mostrarMensaje("Se sumaron " + cantidad + " unidades");
		}
	}

	private void mover() throws ClubException {
		JComboBox<Producto> cProducto = this.comboProductos();
		JComboBox<Ubicacion> cOrigen = this.comboUbicaciones();
		JComboBox<Ubicacion> cDestino = this.comboUbicaciones();
		JTextField tCantidad = new JTextField();

		PFormulario formulario = new PFormulario();
		formulario.agregar("Producto", cProducto);
		formulario.agregar("Desde", cOrigen);
		formulario.agregar("Hacia", cDestino);
		formulario.agregar("Cantidad", tCantidad);

		if (formulario.mostrar(this.ventana, "Mover productos")) {
			int cantidad = PFormulario.leerEntero(tCantidad, "La cantidad");
			this.ventana.moverProductos((Producto) cProducto.getSelectedItem(),
					(Ubicacion) cOrigen.getSelectedItem(), (Ubicacion) cDestino.getSelectedItem(), cantidad);
			this.ventana.mostrarMensaje("Se movieron " + cantidad + " unidades");
		}
	}
	
	private void registrar() throws ClubException {
		// Primero el tipo: cada tipo pide datos distintos
		String[] tipos = { "Artículo (tienda)", "Bebida (cafetería)", "Snack (cafetería)" };
		Object tipo = JOptionPane.showInputDialog(this.ventana, "Tipo de producto", "Registrar producto",
				JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[0]);
		if (tipo == null) {
			return; // cancelaron
		}

		// Campos comunes
		JTextField tNombre = new JTextField();
		JTextField tPrecio = new JTextField();
		JComboBox<Ubicacion> cUbicacion = this.comboUbicaciones();
		JTextField tCantidad = new JTextField("0");

		// Campos de cada tipo
		JTextField tCategoria = new JTextField();
		JCheckBox chCaliente = new JCheckBox("Sí");
		JTextField tTamanio = new JTextField();
		JTextField tAlergenos = new JTextField();

		PFormulario formulario = new PFormulario();
		formulario.agregar("Nombre", tNombre);
		formulario.agregar("Precio", tPrecio);
		if (tipo == tipos[0]) {
			formulario.agregar("Categoría", tCategoria);
		} else if (tipo == tipos[1]) {
			formulario.agregar("¿Es caliente?", chCaliente);
			formulario.agregar("Tamaño en ml", tTamanio);
		} else {
			formulario.agregar("Alérgenos (separados por comas)", tAlergenos);
		}
		formulario.agregar("Ubicación inicial", cUbicacion);
		formulario.agregar("Cantidad inicial", tCantidad);

		if (!formulario.mostrar(this.ventana, "Registrar " + tipo)) {
			return;
		}

		String nombre = PFormulario.leerTexto(tNombre, "el nombre");
		double precio = PFormulario.leerDecimal(tPrecio, "El precio");
		int cantidad = PFormulario.leerEntero(tCantidad, "La cantidad inicial");

		// Se arma el producto según el tipo, igual que en la consola
		Producto producto;
		if (tipo == tipos[0]) {
			producto = new Articulo(nombre, precio, PFormulario.leerTexto(tCategoria, "la categoría"));
		} else if (tipo == tipos[1]) {
			String temperatura = "FRIA";
			if (chCaliente.isSelected()) {
				temperatura = "CALIENTE";
			}
			producto = new Bebida(temperatura, PFormulario.leerEntero(tTamanio, "El tamaño"), nombre, precio);
		} else {
			List<String> alergenos = new ArrayList<String>();
			for (String parte : tAlergenos.getText().split(",")) {
				if (!parte.trim().isEmpty()) {
					alergenos.add(parte.trim());
				}
			}
			producto = new Snack(alergenos, nombre, precio);
		}

		this.ventana.registrarProducto(producto, (Ubicacion) cUbicacion.getSelectedItem(), cantidad);
		this.ventana.mostrarMensaje("Se registró " + producto);
	}

	// Combos para los formularios con los datos que da la ventana

	private JComboBox<Producto> comboProductos() {
		JComboBox<Producto> combo = new JComboBox<Producto>();
		for (Producto producto : this.ventana.getProductos()) {
			combo.addItem(producto);
		}
		return combo;
	}

	private JComboBox<Ubicacion> comboUbicaciones() {
		JComboBox<Ubicacion> combo = new JComboBox<Ubicacion>();
		for (Ubicacion ubicacion : this.ventana.getUbicaciones()) {
			combo.addItem(ubicacion);
		}
		return combo;
	}
}
