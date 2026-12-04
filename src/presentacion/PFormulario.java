package presentacion;

import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import excepciones.DatoInvalidoException;

/**
 * Formulario de etiquetas y campos, una fila por dato, que se muestra en un diálogo
 * con Aceptar y Cancelar. Lo usan los botones que necesitan pedir varios datos.
 * También tiene métodos para leer los campos y avisar con un mensaje claro si un dato no sirve.
 */
@SuppressWarnings("serial")
public class PFormulario extends JPanel {

	public PFormulario() {
		this.setLayout(new GridLayout(0, 2, 5, 5));
		this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
	}

	public void agregar(String etiqueta, JComponent campo) {
		this.add(new JLabel(etiqueta));
		this.add(campo);
	}

	/**
	 * Muestra el formulario en un diálogo. Retorna true si oprimieron Aceptar.
	 */
	public boolean mostrar(Component padre, String titulo) {
		int respuesta = JOptionPane.showConfirmDialog(padre, this, titulo, JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);
		return respuesta == JOptionPane.OK_OPTION;
	}

	// Lectura de campos

	public static String leerTexto(JTextField campo, String nombre) throws DatoInvalidoException {
		String texto = campo.getText().trim();
		if (texto.isEmpty()) {
			throw new DatoInvalidoException("Falta " + nombre);
		}
		return texto;
	}

	public static int leerEntero(JTextField campo, String nombre) throws DatoInvalidoException {
		try {
			return Integer.parseInt(campo.getText().trim());
		} catch (NumberFormatException e) {
			throw new DatoInvalidoException(nombre + " debe ser un número entero");
		}
	}

	public static double leerDecimal(JTextField campo, String nombre) throws DatoInvalidoException {
		try {
			return Double.parseDouble(campo.getText().trim());
		} catch (NumberFormatException e) {
			throw new DatoInvalidoException(nombre + " debe ser un número");
		}
	}

	public static LocalTime leerHora(JTextField campo, String nombre) throws DatoInvalidoException {
		try {
			return LocalTime.parse(campo.getText().trim());
		} catch (DateTimeParseException e) {
			throw new DatoInvalidoException(nombre + " debe tener el formato HH:MM, por ejemplo 07:30");
		}
	}

	public static LocalDate leerFecha(JTextField campo, String nombre) throws DatoInvalidoException {
		try {
			return LocalDate.parse(campo.getText().trim());
		} catch (DateTimeParseException e) {
			throw new DatoInvalidoException(nombre + " debe tener el formato AAAA-MM-DD");
		}
	}
}
