package presentacion.tienda;

import java.awt.BorderLayout;
import java.util.List;
import java.util.Map;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.tienda.Producto;
import modelo.tienda.Ubicacion;
import presentacion.FArea;

/**
 * Inventario de tienda y cafetería del administrador (RF29, RF30, RF31):
 * consultar por ubicación, mover productos, reabastecer y registrar productos nuevos.
 */
@SuppressWarnings("serial")
public class FInventario extends FArea {
	private PTablaInventario pTabla;
	private PBotonesInventario pBotones;
	
	public FInventario(Controlador controlador) {
		super(controlador, "Inventario de tienda y cafetería");
		
		// inventario se recarga solo con cada cambio del gestor
		this.pTabla = new PTablaInventario(this);
		this.add(this.pTabla, BorderLayout.CENTER);
		this.observar(controlador.getGestorTienda(), this.pTabla);

		// acciones
		this.pBotones = new PBotonesInventario(this);
		this.add(this.pBotones, BorderLayout.SOUTH);

		this.pTabla.actualizar();
		
		this.setSize(700, 450);
		this.setLocationRelativeTo(null);
		this.setVisible(true);
	}
	
	// datos para páneles

	public List<Ubicacion> getUbicaciones() {
		return this.controlador.getClub().getUbicaciones();
	}

	public Map<Producto, Integer> consultarInventario(Ubicacion ubicacion) throws ClubException {
		return this.controlador.getGestorTienda().consultarInventario(this.controlador.getUsuario(),
				ubicacion.getNombre());
	}

	public List<Producto> getProductos() {
		return this.controlador.getClub().getProductos();
	}

	// acciones: llaman al gestor

	public void reabastecer(Producto producto, Ubicacion ubicacion, int cantidad) throws ClubException {
		this.controlador.getGestorTienda().reabastecer(this.controlador.getUsuario(), producto.getNombre(),
				ubicacion.getNombre(), cantidad);
	}

	public void moverProductos(Producto producto, Ubicacion origen, Ubicacion destino, int cantidad)
			throws ClubException {
		this.controlador.getGestorTienda().moverProductos(this.controlador.getUsuario(), producto.getNombre(),
				origen.getNombre(), destino.getNombre(), cantidad);
	}
	

	public void registrarProducto(Producto producto, Ubicacion ubicacion, int cantidad) throws ClubException {
		this.controlador.getGestorTienda().registrarProducto(this.controlador.getUsuario(), producto,
				ubicacion.getNombre(), cantidad);
	}
}