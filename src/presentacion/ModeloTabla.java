package presentacion;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Modelo para las JTable de solo lectura (tablas de posiciones, inventario...).
 * Igual que con JList, para cambiar lo que muestra la tabla se cambia el modelo.
 */
@SuppressWarnings("serial")
public class ModeloTabla extends DefaultTableModel {

	public ModeloTabla(String[] columnas) {
		super(columnas, 0);
	}

	public void limpiar() {
		this.setRowCount(0);
	}

	public void agregarFila(Object[] fila) {
		this.addRow(fila);
	}

	/**
	 * Ancho preferido de cada columna, en el mismo orden de las columnas.
	 */
	public static void ajustarAnchos(JTable tabla, int[] anchos) {
		for (int i = 0; i < anchos.length; i++) {
			tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
		}
	}

	// El usuario no puede editar las celdas
	@Override
	public boolean isCellEditable(int fila, int columna) {
		return false;
	}
}
