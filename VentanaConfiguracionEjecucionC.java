/* 
   La clase VentanaConfiguracionEjecucion es una ventana gráfica (JFrame) 
   que permite al usuario configurar los parámetros de la prueba de comparación 
   de algoritmos de ordenamiento. 

   Funcionalidades:
   - Seleccionar la cantidad de elementos aleatorios (opciones A, B, C, D).
   - Ingresar el tiempo de ejecución en segundos.
   - Validar dinámicamente que los campos sean correctos (solo números, opción seleccionada).
   - Habilitar el botón "Iniciar prueba" únicamente cuando la configuración es válida.
   - Al presionar el botón, abre la ventana VentanaConfirmacionDatos con los parámetros elegidos.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

import javax.swing.*; // Importa componentes gráficos de Swing
import javax.swing.event.DocumentEvent; // Importa eventos de documento
import javax.swing.event.DocumentListener; // Importa listener para cambios en texto
import java.awt.*; // Importa clases de diseño gráfico (layouts, colores, fuentes)
import java.awt.event.ActionListener; // Importa ActionListener para botones y radios

public class VentanaConfiguracionEjecucionC extends JFrame { // Clase que extiende JFrame

    public VentanaConfiguracionEjecucionC() { // Constructor de la ventana
        // Título de la ventana (barra superior)
        setTitle("Prueba de comparación de eficiencia");
        setSize(700, 500); // Tamaño de la ventana
        setLocationRelativeTo(null); // Centra la ventana en pantalla
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana al salir

        // Panel principal con GridBagLayout
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40)); // Márgenes internos
        GridBagConstraints gbc = new GridBagConstraints(); // Restricciones para el layout
        gbc.insets = new Insets(10, 10, 10, 10); // Espaciado entre componentes
        gbc.fill = GridBagConstraints.HORIZONTAL; // Componentes ocupan todo el ancho
        gbc.gridx = 0; // Columna inicial
        gbc.gridy = 0; // Fila inicial
        gbc.gridwidth = 2; // Ocupa dos columnas

        // Encabezado interno
        JLabel tituloContenido = new JLabel("Configuración de ejecución", SwingConstants.CENTER);
        tituloContenido.setFont(new Font("Arial", Font.BOLD, 22)); // Fuente grande y negrita
        panel.add(tituloContenido, gbc);

        // Etiqueta para cantidad de elementos
        gbc.gridy++;
        JLabel lblCantidad = new JLabel("Cantidad de elementos aleatorios:");
        lblCantidad.setFont(new Font("Arial", Font.PLAIN, 16));
        panel.add(lblCantidad, gbc);

        // Grupo de opciones (radio buttons)
        ButtonGroup grupoOpciones = new ButtonGroup();
        JRadioButton opcionA = new JRadioButton("A) 100 elementos");
        JRadioButton opcionB = new JRadioButton("B) 50,000 elementos");
        JRadioButton opcionC = new JRadioButton("C) 100,000 elementos");
        JRadioButton opcionD = new JRadioButton("D) 100,000 elementos (solo números del 1 al 5)");

        // Fuente para radios
        opcionA.setFont(new Font("Arial", Font.PLAIN, 14));
        opcionB.setFont(new Font("Arial", Font.PLAIN, 14));
        opcionC.setFont(new Font("Arial", Font.PLAIN, 14));
        opcionD.setFont(new Font("Arial", Font.PLAIN, 14));

        // Agregar radios al grupo
        grupoOpciones.add(opcionA);
        grupoOpciones.add(opcionB);
        grupoOpciones.add(opcionC);
        grupoOpciones.add(opcionD);

        // Añadir radios al panel
        gbc.gridy++; panel.add(opcionA, gbc);
        gbc.gridy++; panel.add(opcionB, gbc);
        gbc.gridy++; panel.add(opcionC, gbc);
        gbc.gridy++; panel.add(opcionD, gbc);

        // Etiqueta para tiempo
        gbc.gridy++;
        JLabel lblTiempo = new JLabel("Ingresa el tiempo en segundos que quieres que la prueba se ejecute:");
        lblTiempo.setFont(new Font("Arial", Font.PLAIN, 16));
        panel.add(lblTiempo, gbc);

        // Campo de texto para tiempo
        gbc.gridy++;
        JPanel panelTiempo = new JPanel(new BorderLayout());
        JTextField campoNumero = new JTextField();
        campoNumero.setFont(new Font("Arial", Font.PLAIN, 16));
        campoNumero.setPreferredSize(new Dimension(300, 34));

        JLabel etiquetaSegundos = new JLabel(" segundos");
        etiquetaSegundos.setFont(new Font("Arial", Font.PLAIN, 16));
        etiquetaSegundos.setForeground(Color.GRAY);

        panelTiempo.add(campoNumero, BorderLayout.CENTER);
        panelTiempo.add(etiquetaSegundos, BorderLayout.EAST);
        panel.add(panelTiempo, gbc);

        // Nota de ejemplo
        gbc.gridy++;
        JLabel notaEjemplo = new JLabel("Eje. 180 segundos para 3 minutos");
        notaEjemplo.setFont(new Font("Arial", Font.ITALIC, 13));
        notaEjemplo.setForeground(Color.GRAY);
        panel.add(notaEjemplo, gbc);

        // Botón iniciar
        gbc.gridy++;
        JButton btnIniciar = new JButton("Iniciar prueba");
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 16));
        btnIniciar.setEnabled(false); // Deshabilitado por defecto
        panel.add(btnIniciar, gbc);

        // Validación dinámica del campo y radios
        DocumentListener validador = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { validarCampos(); }
            @Override
            public void removeUpdate(DocumentEvent e) { validarCampos(); }
            @Override
            public void changedUpdate(DocumentEvent e) { validarCampos(); }

            private void validarCampos() {
                String texto = campoNumero.getText().trim();
                boolean tiempoValido = texto.matches("\\d+"); // Solo números
                boolean opcionSeleccionada = opcionA.isSelected() || opcionB.isSelected() || opcionC.isSelected() || opcionD.isSelected();
                btnIniciar.setEnabled(tiempoValido && opcionSeleccionada); // Habilita si todo es válido
            }
        };
        campoNumero.getDocument().addDocumentListener(validador);

        // Listener para radios
        ActionListener radioListener = e -> {
            String texto = campoNumero.getText().trim();
            boolean tiempoValido = texto.matches("\\d+");
            boolean opcionSeleccionada = opcionA.isSelected() || opcionB.isSelected() || opcionC.isSelected() || opcionD.isSelected();
            btnIniciar.setEnabled(tiempoValido && opcionSeleccionada);
        };
        opcionA.addActionListener(radioListener);
        opcionB.addActionListener(radioListener);
        opcionC.addActionListener(radioListener);
        opcionD.addActionListener(radioListener);

        // Bloquear letras y permitir solo números
        campoNumero.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.CHAR_UNDEFINED) {
                    e.consume(); // Cancela entrada inválida
                    JOptionPane.showMessageDialog(panel, "Solo puede haber números en este campo", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Acción del botón iniciar
        btnIniciar.addActionListener(e -> {
            char caso = 'A'; // Valor por defecto
            if (opcionB.isSelected()) caso = 'B';
            else if (opcionC.isSelected()) caso = 'C';
            else if (opcionD.isSelected()) caso = 'D';

            int segundos = Integer.parseInt(campoNumero.getText().trim()); // Convierte texto a número
            new VentanaConfirmacionDatosC(caso, segundos).setVisible(true); // Abre ventana de confirmación
            this.dispose(); // Cierra ventana actual
        });
        getRootPane().setDefaultButton(btnIniciar); // Enter activa el botón

        add(panel); // Añade panel principal a la ventana
    }
}
