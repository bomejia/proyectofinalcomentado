/* 
   La clase VentanaPruebaFuncionamiento es una ventana gráfica (JFrame) 
   que muestra los resultados de la prueba inicial de funcionamiento 
   de los algoritmos de ordenamiento. 

   Funcionalidades:
   - Muestra el arreglo original generado aleatoriamente.
   - Ejecuta todos los algoritmos de ordenamiento y muestra:
       * Descripción del algoritmo.
       * Resultado ordenado.
       * Tiempo de ejecución en arreglo y en lista.
   - Permite repetir la prueba con un nuevo arreglo de 10 elementos.
   - Permite continuar hacia la prueba de comparación concurrente.
   - Incluye créditos de los desarrolladores en la parte inferior.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

import javax.swing.*; // Importa componentes gráficos de Swing
import javax.swing.border.TitledBorder; // Importa bordes con título
import java.awt.*; // Importa clases de diseño gráfico (layouts, colores, fuentes)
import java.util.ArrayList; // Importa ArrayList para listas dinámicas

public class VentanaPruebaFuncionamientoC extends JFrame { // Clase que extiende JFrame

    // Constructor que recibe la colección de algoritmos, el arreglo base y la lista base
    public VentanaPruebaFuncionamientoC(MainC.AlgorithmCollection algos, int[] baseArray, ArrayList<Integer> baseList) {
        setTitle("Prueba de Funcionamiento"); // Título de la ventana
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximiza la ventana
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Cierra aplicación al salir

        // Panel principal con BorderLayout
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40)); // Márgenes internos

        // Etiqueta con el arreglo original
        JLabel lblOriginal = new JLabel("Arreglo original: " + arrayToString(baseArray));
        lblOriginal.setFont(new Font("Arial", Font.BOLD, 16)); // Fuente negrita
        lblOriginal.setHorizontalAlignment(SwingConstants.CENTER); // Centrado
        panelPrincipal.add(lblOriginal, BorderLayout.NORTH);

        // Panel para mostrar resultados de algoritmos en cuadrícula
        JPanel panelAlgoritmos = new JPanel(new GridLayout(0, 2, 20, 20)); // 2 columnas, filas dinámicas
        ArrayList<ResultadoAlgoritmoC> resultados = MainC.runInitialTestsConDatos(algos, baseArray, baseList); // Ejecuta prueba inicial

        // Recorre resultados y crea panel para cada algoritmo
        for (ResultadoAlgoritmoC r : resultados) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(Color.DARK_GRAY), // Borde gris oscuro
                    r.nombre, // Nombre del algoritmo
                    TitledBorder.LEFT, // Alineación izquierda
                    TitledBorder.TOP, // Título arriba
                    new Font("Arial", Font.BOLD, 14) // Fuente negrita
            ));

            // Área de texto con resultados
            JTextArea area = new JTextArea();
            area.setEditable(false); // No editable
            area.setFont(new Font("Monospaced", Font.PLAIN, 13)); // Fuente monoespaciada
            area.setLineWrap(true); // Ajuste de línea
            area.setWrapStyleWord(true); // Ajuste por palabra
            area.setText(
                    "Descripción: " + r.descripcion + "\n\n" +
                    "Ordenado: " + r.ordenado + "\n\n" +
                    String.format("Tiempo Array: %.3f ms\n", r.tiempoArray) +
                    String.format("Tiempo List : %.3f ms\n", r.tiempoList)
            );

            panel.add(area, BorderLayout.CENTER); // Añade área al panel
            panelAlgoritmos.add(panel); // Añade panel al contenedor de algoritmos
        }

        panelPrincipal.add(panelAlgoritmos, BorderLayout.CENTER); // Añade panel de algoritmos al centro

        // 🔹 Botón para repetir prueba
        JButton btnRepetir = new JButton("Ejecutar prueba de funcionamiento de nuevo");
        btnRepetir.setFont(new Font("Arial", Font.BOLD, 14));
        btnRepetir.addActionListener(e -> {
            int[] nuevoArray = DataGeneratorC.generateRandomArray(10); // Genera nuevo arreglo
            ArrayList<Integer> nuevaLista = DataGeneratorC.arrayToArrayList(nuevoArray); // Convierte a lista
            new VentanaPruebaFuncionamientoC(new MainC.AlgorithmCollection(), nuevoArray, nuevaLista).setVisible(true); // Abre nueva ventana
            this.dispose(); // Cierra ventana actual
        });

        // 🔹 Botón para continuar a prueba de comparación
        JButton btnContinuar = new JButton("Continuar a prueba de comparación de eficiencia");
        btnContinuar.setFont(new Font("Arial", Font.BOLD, 14));
        btnContinuar.addActionListener(e -> {
            new VentanaConfiguracionEjecucionC().setVisible(true); // Abre ventana de configuración
            this.dispose(); // Cierra ventana actual
        });

        // 🔹 Texto de crédito en esquina inferior izquierda
        JLabel creditos = new JLabel("Desarrollado por Areli Perdue, Roberto Naredo y Rodrigo Mejia");
        creditos.setFont(new Font("Arial", Font.PLAIN, 12)); // Fuente pequeña
        creditos.setForeground(Color.GRAY); // Color gris

        // 🔹 Panel de botones alineados a la derecha
        JPanel botonesDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        botonesDerecha.add(btnRepetir);
        botonesDerecha.add(btnContinuar);

        // 🔹 Panel inferior con layout horizontal
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.add(creditos, BorderLayout.WEST); // Créditos a la izquierda
        panelInferior.add(botonesDerecha, BorderLayout.EAST); // Botones a la derecha

        panelPrincipal.add(panelInferior, BorderLayout.SOUTH); // Añade panel inferior

        add(panelPrincipal); // Añade panel principal a la ventana
    }

    // Método auxiliar para convertir arreglo a String legible
    private static String arrayToString(int[] arr) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i]);
            if (i < arr.length - 1) sb.append(", "); // Añade coma entre elementos
        }
        sb.append("]");
        return sb.toString(); // Devuelve representación en texto
    }
}
