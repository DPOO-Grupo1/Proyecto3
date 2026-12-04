package presentacion.tienda;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.tienda.Articulo;
import modelo.tienda.Producto;
import modelo.tienda.ProductoCafeteria;
import modelo.tienda.VentaCafeteria;
import modelo.tienda.VentaTienda;
import modelo.torneos.BonoDescuento;
import modelo.usuarios.Cliente;
import presentacion.FArea;

/**
 * Tienda y cafetería del socio y del empleado (RF3, RF4, RF5, RF17, RF20): ver puntos y compras,
 * comprar en la tienda o en la cafetería y ver los bonos de torneos.
 * Es la misma ventana para los dos roles: el gestor aplica el descuento del empleado si corresponde.
 */
@SuppressWarnings("serial")
public class FTienda extends FArea {

	private PMisCompras pCompras;
	private PBotonesTienda pBotones;

	public FTienda(Controlador controlador) {
		super(controlador, "Tienda y cafetería");

		// CENTER: puntos y compras; se recargan solos después de cada compra
		this.pCompras = new PMisCompras(this);
		this.add(this.pCompras, BorderLayout.CENTER);
		this.observar(controlador.getGestorTienda(), this.pCompras);

		// SOUTH: las acciones
		this.pBotones = new PBotonesTienda(this);
		this.add(this.pBotones, BorderLayout.SOUTH);

		this.pCompras.actualizar();
		this.setSize(750, 450);
		this.setLocationRelativeTo(null);
		this.setVisible(true);
	}

	// Datos que piden los paneles

	public Cliente getCliente() {
		return (Cliente) this.controlador.getUsuario();
	}

	public List<Producto> getProductosTienda() {
		List<Producto> productos = new ArrayList<Producto>();
		for (Producto producto : this.controlador.getClub().getProductos()) {
			if (producto instanceof Articulo) {
				productos.add(producto);
			}
		}
		return productos;
	}

	public List<Producto> getProductosCafeteria() {
		List<Producto> productos = new ArrayList<Producto>();
		for (Producto producto : this.controlador.getClub().getProductos()) {
			if (producto instanceof ProductoCafeteria) {
				productos.add(producto);
			}
		}
		return productos;
	}

	public List<BonoDescuento> getBonos() {
		return this.controlador.getClub().getBonosDe(this.controlador.getUsuario());
	}

	/**
	 * Bonos que todavía se pueden usar en una compra.
	 */
	public List<BonoDescuento> getBonosDisponibles() {
		List<BonoDescuento> disponibles = new ArrayList<BonoDescuento>();
		for (BonoDescuento bono : this.getBonos()) {
			if (bono.puedeUsar(this.controlador.getUsuario())) {
				disponibles.add(bono);
			}
		}
		return disponibles;
	}

	public List<String> consultarAlergenos(Map<String, Integer> carrito) throws ClubException {
		return this.controlador.getGestorTienda().consultarAlergenos(this.controlador.getUsuario(), carrito);
	}

	// Acciones: llaman al gestor. Si algo se rechaza, la excepción llega al panel y él muestra el motivo

	public VentaTienda comprarEnTienda(Map<String, Integer> carrito, Integer codigo, int puntos, Integer idBono)
			throws ClubException {
		return this.controlador.getGestorTienda().comprarEnTienda(this.controlador.getUsuario(), carrito, codigo,
				puntos, idBono);
	}

	public VentaCafeteria comprarEnCafeteria(Map<String, Integer> carrito, Integer codigo, int puntos, int propina,
			Integer idBono) throws ClubException {
		return this.controlador.getGestorTienda().comprarEnCafeteria(this.controlador.getUsuario(), carrito,
				codigo, puntos, propina, idBono);
	}
}
