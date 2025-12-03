/* 
   La clase VentanasProcedimientos es una ventana gráfica (JFrame) 
   que muestra el procedimiento paso a paso de un algoritmo de ordenamiento. 

   Funcionalidades:
   - Muestra el nombre y descripción del algoritmo.
   - Presenta el arreglo original y el resultado ordenado.
   - Indica los tiempos de ejecución en arreglo y lista.
   - Despliega el procedimiento paso a paso (cuando está disponible).
   - Incluye un botón "Volver" para cerrar la ventana y regresar.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

import javax.swing.*; // Importa componentes gráficos de Swing
import java.awt.*;    // Importa clases de diseño gráfico (layouts, colores, fuentes)
import java.util.ArrayList; // Importa ArrayList para listas dinámicas
import java.util.Arrays;    // Importa utilidades para arreglos

public class VentanasProcedimientosC extends JFrame { // Clase que extiende JFrame

    // Constructor que recibe el resultado del algoritmo, los pasos y el arreglo original
    public VentanasProcedimientosC(ResultadoAlgoritmoC resultado, ArrayList<String> pasos, int[] arregloOriginal) {
        setTitle("Procedimiento: " + resultado.nombre); // Título de la ventana
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximiza la ventana
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana

        // Panel principal con BorderLayout
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60)); // Márgenes internos

        // Título superior
        JLabel titulo = new JLabel("Método de clasificación: " + resultado.nombre);
        titulo.setFont(new Font("Arial", Font.BOLD, 24)); // Fuente grande y negrita
        titulo.setHorizontalAlignment(SwingConstants.CENTER); // Centrado
        panelPrincipal.add(titulo, BorderLayout.NORTH);

        // Área de texto para mostrar procedimiento
        JTextArea area = new JTextArea();
        area.setEditable(false); // No editable
        area.setFont(new Font("Monospaced", Font.PLAIN, 14)); // Fuente monoespaciada
        area.setLineWrap(true); // Ajuste de línea
        area.setWrapStyleWord(true); // Ajuste por palabra

        StringBuilder sb = new StringBuilder(); // Constructor de texto

        /*-----Bubble----*/
        if (resultado.nombre.equals("Bubble")) {
            sb.append("Descripción: ").append(resultado.descripcion).append("\n\n");
            sb.append("Arreglo original: ").append(Arrays.toString(arregloOriginal)).append("\n\n");
            sb.append("Ordenado: ").append(resultado.ordenado).append("\n\n");
            sb.append(String.format("Tiempo Array: %.3f ms\n", resultado.tiempoArray));
            sb.append(String.format("Tiempo List : %.3f ms\n\n", resultado.tiempoList));
            sb.append("Procedimiento paso por paso:\n\n");

            for (String paso : pasos) { // Recorre pasos
                sb.append(paso).append("\n");
            }

            sb.append("Total de pasos: ").append(pasos.size()); // Total de pasos
        }

        /*-----Insertion----*/
        else if (resultado.nombre.equals("Insertion")) {
            sb.append("Descripción: ").append(resultado.descripcion).append("\n\n");
            sb.append("Ordenado: ").append(resultado.ordenado).append("\n\n");
            sb.append(String.format("Tiempo Array: %.3f ms\n", resultado.tiempoArray));
            sb.append(String.format("Tiempo List : %.3f ms\n\n", resultado.tiempoList));
            sb.append("Arreglo original: ").append(Arrays.toString(arregloOriginal)).append("\n\n");
            sb.append("Procedimiento paso por paso:\n\n");

            for (String paso : pasos) {
                sb.append(paso).append("\n");
            }

            sb.append("Total de pasos: ").append(pasos.size());
        }
        
        /*-----Selection----*/
        else if (resultado.nombre.equals("Selection")) {
            sb.append("Descripción: ").append(resultado.descripcion).append("\n\n");
            sb.append("Ordenado: ").append(resultado.ordenado).append("\n\n");
            sb.append(String.format("Tiempo Array: %.3f ms\n", resultado.tiempoArray));
            sb.append(String.format("Tiempo List : %.3f ms\n\n", resultado.tiempoList));
            sb.append("Arreglo original: ").append(Arrays.toString(arregloOriginal)).append("\n\n");
            sb.append("Procedimiento paso por paso:\n\n");

            for (String paso : pasos) {
                sb.append(paso).append("\n");
            }

            sb.append("Total de pasos: ").append(pasos.size());
        }
        
        /*-----Shell----*/
        else if (resultado.nombre.equals("Shell")) {
            sb.append("Descripción: ").append(resultado.descripcion).append("\n\n");
            sb.append("Ordenado: ").append(resultado.ordenado).append("\n\n");
            sb.append(String.format("Tiempo Array: %.3f ms\n", resultado.tiempoArray));
            sb.append(String.format("Tiempo List : %.3f ms\n\n", resultado.tiempoList));

            // Nota exclusiva para Shell
            sb.append("NOTA: iN se refiere a la posición, por ejemplo i5 = posición 5 del array/lista\n\n");

            sb.append("Procedimiento paso por paso:\n\n");

            for (String paso : pasos) {
                sb.append(paso).append("\n");
            }

            sb.append("Total de pasos: ").append(pasos.size());
        }
        
        /*-----Merge----*/
        else if (resultado.nombre.equals("Merge")) {
            sb.append("Descripción: ").append(resultado.descripcion).append("\n\n");
            sb.append("Ordenado: ").append(resultado.ordenado).append("\n\n");
            sb.append(String.format("Tiempo Array: %.3f ms\n", resultado.tiempoArray));
            sb.append(String.format("Tiempo List : %.3f ms\n\n", resultado.tiempoList));

            sb.append("Procedimiento paso por paso:\n\n");

            for (String pasoTexto : pasos) {
                sb.append(pasoTexto).append("\n");
            }
        }

        /*-----Quick----*/
        else if (resultado.nombre.equals("Quick")) {
            sb.append("Descripción: ").append(resultado.descripcion).append("\n\n");
            sb.append("Ordenado: ").append(resultado.ordenado).append("\n\n");
            sb.append(String.format("Tiempo Array: %.3f ms\n", resultado.tiempoArray));
            sb.append(String.format("Tiempo List : %.3f ms\n\n", resultado.tiempoList));

            sb.append("Procedimiento paso por paso:\n\n");

            for (String pasoTexto : pasos) {
                sb.append(pasoTexto).append("\n");
            }
        }

        // Asigna texto al área
        area.setText(sb.toString());
        panelPrincipal.add(new JScrollPane(area), BorderLayout.CENTER); // Área con scroll

        // Botón para volver
        JButton btnVolver = new JButton("Volver");
        btnVolver.setFont(new Font("Arial", Font.BOLD, 14));
        btnVolver.addActionListener(e -> this.dispose()); // Cierra ventana al presionar

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER)); // Panel para botón
        panelBoton.add(btnVolver);
        panelPrincipal.add(panelBoton, BorderLayout.SOUTH);

        add(panelPrincipal); // Añade panel principal a la ventana
    }
}
