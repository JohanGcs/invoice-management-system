package GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Programa: Interfaz inicio - Módulo de facturación
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Ventana principal que ofrece las opciones de facturar o registrar
 * productos. Mantiene acciones para abrir las otras ventanas del módulo.
 */
public class InicioGUI extends JFrame {

	public InicioGUI() {
		setTitle("Modulo de Facturacion");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(786, 602);
		setLocationRelativeTo(null);
		JPanel panel = new JPanel();
		// original bright yellow background
		panel.setBackground(new Color(48, 48, 48));
		getContentPane().add(panel);
		panel.setLayout(null);
		JLabel title = new JLabel("Modulo de Facturacion");
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(10, 123, 750, 121);
		title.setFont(new Font("Serif", Font.BOLD, 30));
		// original red title color
		title.setForeground(Color.CYAN);
		panel.add(title);
		JButton btnFacturar = new JButton("Facturar");
		btnFacturar.setBackground(new Color(255, 255, 255));
		btnFacturar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnFacturar.setBounds(285, 255, 200, 40);
		btnFacturar.setPreferredSize(new Dimension(200, 40));
		panel.add(btnFacturar);
		JButton btnRegistrar = new JButton("Registrar Producto");
		btnRegistrar.setBackground(new Color(255, 255, 255));
		btnRegistrar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnRegistrar.setBounds(285, 315, 200, 40);
		btnRegistrar.setPreferredSize(new Dimension(200, 40));
		panel.add(btnRegistrar);

		// Actions
		btnRegistrar.addActionListener(e -> {
			RefProdGUI ref = new RefProdGUI(this);
			ref.setVisible(true);
			this.setVisible(false);
		});

		btnFacturar.addActionListener(e -> {
			FacturaGUI f = new FacturaGUI(this);
			f.setVisible(true);
			this.setVisible(false);
		});
	}

}
