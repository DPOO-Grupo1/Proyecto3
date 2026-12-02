package presentacion;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Observer;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import controlador.Controlador;
import logica.Gestor;

/**
 * Ventana de un área (equipos, tienda, academias...). Todas las ventanas de área heredan de esta.
 * Se cierra sola sin terminar el programa y, al cerrarse, sus paneles dejan de observar los gestores.
 */
@SuppressWarnings({ "serial", "deprecation" })
public abstract class FArea extends JFrame {

	protected Controlador controlador;

	// Cada panel registrado y el gestor que observa, en la misma posición
	private ArrayList<Gestor> observados;
	private ArrayList<Observer> observadores;

	public FArea(Controlador controlador, String titulo) {
		this.controlador = controlador;
		this.observados = new ArrayList<Gestor>();
		this.observadores = new ArrayList<Observer>();

		this.setTitle(titulo);
		this.setLayout(new BorderLayout());
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		// Al cerrar la ventana se quitan sus observadores
		this.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				FArea.this.dejarDeObservar();
			}
		});
	}

	/**
	 * Registra el panel como observador del gestor. Cuando el gestor cambie algo,
	 * se llama el update del panel.
	 */
	protected void observar(Gestor gestor, Observer panel) {
		gestor.addObserver(panel);
		this.observados.add(gestor);
		this.observadores.add(panel);
	}

	private void dejarDeObservar() {
		for (int i = 0; i < this.observados.size(); i++) {
			this.observados.get(i).deleteObserver(this.observadores.get(i));
		}
		this.observados.clear();
		this.observadores.clear();
	}

	/**
	 * Ajusta el tamaño, centra y muestra la ventana. Va al final del constructor de cada ventana.
	 */
	protected void mostrar() {
		this.pack();
		this.setLocationRelativeTo(null);
		this.setVisible(true);
	}

	public Controlador getControlador() {
		return this.controlador;
	}

	// Mensajes que usan los paneles

	public void mostrarError(Exception e) {
		JOptionPane.showMessageDialog(this, e.getMessage(), "Rechazado", JOptionPane.ERROR_MESSAGE);
	}

	public void mostrarMensaje(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Listo", JOptionPane.INFORMATION_MESSAGE);
	}
}
