package presentacion.deportes;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;

/**
 * Formularios para crear un equipo (HU-A03) e inscribir un socio en el equipo seleccionado (HU-A04).
 */
@SuppressWarnings("serial")
public class PFormulariosEquipo extends JPanel implements ActionListener {

	private FEquiposAdministrador ventana;

	private JTextField tNombre;
	private JComboBox<DeporteEquipo> cDeporte;
	private JComboBox<Categoria> cCategoria;
	private JTextField tCupo;
	private JButton bCrear;

	private JTextField tSocio;
	private JTextField tNumero;
	private JComboBox<String> cPosicion;
	private JButton bInscribir;

	public PFormulariosEquipo(FEquiposAdministrador ventana) {
		this.ventana = ventana;
		this.setLayout(new GridLayout(2, 1, 0, 10));

		// Crear equipo
		JPanel pCrear = new JPanel(new GridLayout(5, 2, 5, 5));
		pCrear.setBorder(BorderFactory.createTitledBorder("Crear equipo"));
		this.tNombre = new JTextField(12);
		this.cDeporte = new JComboBox<DeporteEquipo>();
		for (DeporteEquipo deporte : ventana.getDeportes()) {
			this.cDeporte.addItem(deporte);
		}
		this.cCategoria = new JComboBox<Categoria>();
		for (Categoria categoria : ventana.getCategorias()) {
			this.cCategoria.addItem(categoria);
		}
		this.tCupo = new JTextField(4);
		this.bCrear = new JButton("Crear");
		this.bCrear.addActionListener(this);
		pCrear.add(new JLabel("Nombre"));
		pCrear.add(this.tNombre);
		pCrear.add(new JLabel("Deporte"));
		pCrear.add(this.cDeporte);
		pCrear.add(new JLabel("Categoría"));
		pCrear.add(this.cCategoria);
		pCrear.add(new JLabel("Cupo máximo"));
		pCrear.add(this.tCupo);
		pCrear.add(new JLabel());
		pCrear.add(this.bCrear);
		this.add(pCrear);

		// Inscribir socio
		JPanel pInscribir = new JPanel(new GridLayout(4, 2, 5, 5));
		pInscribir.setBorder(BorderFactory.createTitledBorder("Inscribir socio en el equipo seleccionado"));
		this.tSocio = new JTextField(6);
		this.tNumero = new JTextField(4);
		this.cPosicion = new JComboBox<String>();
		this.bInscribir = new JButton("Inscribir");
		this.bInscribir.addActionListener(this);
		pInscribir.add(new JLabel("Id del socio (ej. S1)"));
		pInscribir.add(this.tSocio);
		pInscribir.add(new JLabel("Número de camiseta"));
		pInscribir.add(this.tNumero);
		pInscribir.add(new JLabel("Posición"));
		pInscribir.add(this.cPosicion);
		pInscribir.add(new JLabel());
		pInscribir.add(this.bInscribir);
		this.add(pInscribir);
	}

	/**
	 * Las posiciones dependen del deporte del equipo seleccionado (HU-A04).
	 */
	public void cambiarEquipo(Equipo equipo) {
		this.cPosicion.removeAllItems();
		if (equipo != null) {
			for (String posicion : equipo.getDeporte().getPosiciones()) {
				this.cPosicion.addItem(posicion);
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.bCrear) {
			this.crear();
		} else if (e.getSource() == this.bInscribir) {
			this.inscribir();
		}
	}

	private void crear() {
		try {
			int cupo = Integer.parseInt(this.tCupo.getText().trim());
			DeporteEquipo deporte = (DeporteEquipo) this.cDeporte.getSelectedItem();
			Categoria categoria = (Categoria) this.cCategoria.getSelectedItem();
			Equipo equipo = this.ventana.crearEquipo(this.tNombre.getText().trim(), deporte, categoria, cupo);
			this.tNombre.setText("");
			this.tCupo.setText("");
			this.ventana.mostrarMensaje("Se creó el equipo " + equipo);
		} catch (NumberFormatException ex) {
			this.ventana.mostrarError(new Exception("El cupo debe ser un número entero"));
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	private void inscribir() {
		Equipo equipo = this.ventana.getEquipoSeleccionado();
		if (equipo == null) {
			this.ventana.mostrarError(new Exception("Seleccione un equipo de la lista"));
			return;
		}
		try {
			int numero = Integer.parseInt(this.tNumero.getText().trim());
			JugadorEquipo jugador = this.ventana.inscribirJugador(equipo, this.tSocio.getText().trim(), numero,
					(String) this.cPosicion.getSelectedItem());
			this.tSocio.setText("");
			this.tNumero.setText("");
			this.ventana.mostrarMensaje("Se inscribió a " + jugador);
		} catch (NumberFormatException ex) {
			this.ventana.mostrarError(new Exception("El número de camiseta debe ser un número entero"));
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}
}
