package GUI;

import Logica.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Programa: Interfaz de Facturación
 * Autor: Garavito Hormaza Johan Camilo
 * Fecha: 02/05/2026
 *
 * Ventana que permite seleccionar productos, agregarlos a la factura,
 * aplicar descuentos (fijo o porcentual) y calcular el total a pagar.
 */
public class FacturaGUI extends JFrame {
	private JComboBox<Producto> cbProductos;
	private DefaultListModel<String> listModel;
	private JList<String> listProductos;
	private JTextField txtDescuento;
	private JRadioButton rbFijo, rbPorcentual;
	private JLabel lblSubtotal, lblTotalDescuento, lblTotal;
	private JFrame parent;
	private Factura factura;

	public FacturaGUI(JFrame parent) {
		this.parent = parent;
		factura = new Factura();
		setTitle("Factura");
		setSize(802, 589);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		JPanel p = new JPanel();
		p.setBackground(new Color(60, 60, 60));
		getContentPane().add(p);
		p.setLayout(null);

		// Title and product label
		JLabel lblTitle = new JLabel("Factura");
		lblTitle.setForeground(Color.CYAN);
		lblTitle.setBackground(Color.CYAN);
		lblTitle.setBounds(10, 11, 766, 25);
		lblTitle.setFont(new Font("Tahoma", Font.BOLD, 22));
		lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
		p.add(lblTitle);

		JLabel lblProducto = new JLabel("Producto:");
		lblProducto.setForeground(new Color(0, 255, 255));
		lblProducto.setFont(new Font("Tahoma", Font.PLAIN, 16));
		lblProducto.setBounds(61, 56, 80, 25);
		p.add(lblProducto);

		cbProductos = new JComboBox<>();
		cbProductos.setBounds(151, 56, 360, 25);
		p.add(cbProductos);
		JButton btnAgregar = new JButton("Agregar");
		btnAgregar.setFont(new Font("Tahoma", Font.PLAIN, 13));
		btnAgregar.setBounds(526, 55, 110, 26);
		p.add(btnAgregar);

		listModel = new DefaultListModel<>();
		JScrollPane sp = new JScrollPane();
		sp.setBounds(151, 92, 360, 150);
		p.add(sp);
		listProductos = new JList<>(listModel);
		sp.setViewportView(listProductos);

		JLabel lblDesc = new JLabel("Descuento:");
		lblDesc.setBackground(SystemColor.text);
		lblDesc.setForeground(Color.CYAN);
		lblDesc.setFont(new Font("Tahoma", Font.PLAIN, 16));
		lblDesc.setBounds(61, 271, 80, 25);
		p.add(lblDesc);
		txtDescuento = new JTextField();
		txtDescuento.setBounds(151, 271, 110, 25);
		p.add(txtDescuento);
		rbFijo = new JRadioButton("Fijo");
		rbFijo.setForeground(new Color(0, 0, 0));
		rbFijo.setFont(new Font("Tahoma", Font.PLAIN, 16));
		rbFijo.setBounds(298, 271, 80, 25);
		rbPorcentual = new JRadioButton("Porcentual %");
		rbPorcentual.setBackground(new Color(255, 255, 255));
		rbPorcentual.setForeground(new Color(0, 0, 0));
		rbPorcentual.setFont(new Font("Tahoma", Font.PLAIN, 16));
		rbPorcentual.setBounds(391, 271, 120, 25);
		ButtonGroup bg = new ButtonGroup();
		bg.add(rbFijo);
		bg.add(rbPorcentual);
		rbFijo.setSelected(true);
		p.add(rbFijo);
		p.add(rbPorcentual);

		lblSubtotal = new JLabel("Subtotal: 0");
		lblSubtotal.setForeground(Color.CYAN);
		lblSubtotal.setFont(new Font("Tahoma", Font.PLAIN, 16));
		lblSubtotal.setBounds(61, 330, 430, 25);
		p.add(lblSubtotal);
		lblTotalDescuento = new JLabel("Total descuento: 0");
		lblTotalDescuento.setForeground(Color.CYAN);
		lblTotalDescuento.setFont(new Font("Tahoma", Font.PLAIN, 16));
		lblTotalDescuento.setBounds(61, 366, 450, 25);
		p.add(lblTotalDescuento);
		lblTotal = new JLabel("Total: 0");
		lblTotal.setForeground(Color.CYAN);
		lblTotal.setFont(new Font("Tahoma", Font.PLAIN, 16));
		lblTotal.setBounds(61, 402, 450, 25);
		p.add(lblTotal);

		JButton btnFacturar = new JButton("Facturar");
		btnFacturar.setFont(new Font("Tahoma", Font.PLAIN, 13));
		btnFacturar.setBounds(271, 438, 110, 30);
		p.add(btnFacturar);
		JButton btnVolver = new JButton("Volver");
		btnVolver.setFont(new Font("Tahoma", Font.PLAIN, 13));
		btnVolver.setBounds(151, 438, 110, 30);
		p.add(btnVolver);

		// fill products
		refreshProducts();

		btnAgregar.addActionListener(e -> {
			Producto psel = (Producto) cbProductos.getSelectedItem();
			if (psel != null) {
				factura.agregarProducto(psel);
				listModel.addElement(psel.getNombre() + " - " + psel.getPrecio());
				updateTotals();
			}
		});

		btnFacturar.addActionListener(e -> {
			// apply discount
			String ds = txtDescuento.getText();
			Descuento d = null;
			if (ds != null && !ds.trim().isEmpty()) {
				try {
					double val = Double.parseDouble(ds.trim().replace(',', '.'));
					if (rbFijo.isSelected())
						d = new DescuentoFijo(val);
					else
						d = new DescuentoPorcentual(val);
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(this, "Descuento inválido", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
			}
			factura.setDescuento(d);
			double total = factura.getTotal();
			JOptionPane.showMessageDialog(this, "Total a pagar: " + String.format("%.2f", total));
			factura.clear();
			listModel.clear();
			updateTotals();
		});

		btnVolver.addActionListener(e -> {
			this.dispose();
			parent.setVisible(true);
		});
	}

	private void refreshProducts() {
		cbProductos.removeAllItems();
		for (Producto p : ProductRepository.list())
			cbProductos.addItem(p);
	}

	private void updateTotals() {
		lblSubtotal.setText("Subtotal: " + String.format("%.2f", factura.getSubtotal()));
		lblTotalDescuento.setText("Total descuento: " + String.format("%.2f", factura.getTotalDescuento()));
		lblTotal.setText("Total: " + String.format("%.2f", factura.getTotal()));
	}
}
