package GUI;

import Logica.ProductRepository;
import Logica.Producto;

import javax.swing.*;
import java.awt.*;

/**
 * Programa: Interfaz de registro de producto
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Ventana que permite ingresar el nombre y precio de un producto y
 * almacenarlo en el repositorio en memoria.
 */
public class RefProdGUI extends JFrame {
	private JTextField txtNombre;
	private JTextField txtPrecio;
	private JFrame parent;

	public RefProdGUI(JFrame parent) {
		this.parent = parent;
		setTitle("Registrar Producto");
		setSize(799, 583);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		JPanel p = new JPanel();
		p.setBackground(new Color(62, 62, 62));
		p.setLayout(null);
		getContentPane().add(p);

		// Título centrado
		JLabel title = new JLabel("Registrar Producto");
		title.setForeground(new Color(0, 255, 255));
		title.setBackground(new Color(255, 255, 255));
		title.setFont(new Font("Tahoma", Font.BOLD, 24));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(10, 63, 763, 43);
		p.add(title);

		JLabel lbl = new JLabel("Nombre:");
		lbl.setForeground(new Color(0, 255, 255));
		lbl.setFont(new Font("Tahoma", Font.PLAIN, 16));
		lbl.setBounds(185, 176, 80, 25);
		p.add(lbl);
		txtNombre = new JTextField();
		txtNombre.setBounds(275, 178, 260, 25);
		p.add(txtNombre);

		JLabel lbl2 = new JLabel("Precio:");
		lbl2.setForeground(new Color(0, 255, 255));
		lbl2.setFont(new Font("Tahoma", Font.PLAIN, 16));
		lbl2.setBounds(185, 255, 80, 25);
		p.add(lbl2);
		txtPrecio = new JTextField();
		txtPrecio.setBounds(275, 257, 260, 25);
		p.add(txtPrecio);

		JButton btnReg = new JButton("Registrar");
		btnReg.setFont(new Font("Tahoma", Font.PLAIN, 13));
		btnReg.setBounds(337, 359, 120, 30);
		p.add(btnReg);

		JButton btnVolver = new JButton("Volver");
		btnVolver.setFont(new Font("Tahoma", Font.PLAIN, 13));
		btnVolver.setBounds(185, 359, 100, 30);
		p.add(btnVolver);

		btnReg.addActionListener(e -> {
			String nombre = txtNombre.getText();
			String precioS = txtPrecio.getText();
			if (nombre == null || nombre.trim().isEmpty()) {
				JOptionPane.showMessageDialog(this, "El nombre está vacío", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}
			double precio;
			try {
				precio = Double.parseDouble(precioS.trim().replace(',', '.'));
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Precio inválido", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}
			Producto pprod = new Producto(nombre.trim(), precio);
			ProductRepository.add(pprod);
			JOptionPane.showMessageDialog(this, "Producto registrado");
			txtNombre.setText("");
			txtPrecio.setText("");
		});

		btnVolver.addActionListener(e -> {
			this.dispose();
			parent.setVisible(true);
		});
	}
}
