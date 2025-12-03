/* 
   La clase ResultadoAlgoritmo sirve para almacenar los resultados de la ejecución 
   de un algoritmo de ordenamiento. 
   Contiene:
   - Nombre y descripción del algoritmo.
   - El arreglo/lista ordenado.
   - Los tiempos de ejecución tanto en arreglo como en lista.
   - Campos opcionales para guardar el paso a paso (solo en algunos algoritmos como Bubble).
   Es una clase de datos que facilita mostrar y analizar los resultados en consola o interfaz gráfica.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

import java.util.ArrayList; // Importa ArrayList para manejar listas dinámicas

public class ResultadoAlgoritmoC { // Clase pública ResultadoAlgoritmo
    public String nombre; // Nombre del algoritmo
    public String descripcion; // Descripción breve del algoritmo
    public ArrayList<Integer> ordenado; // Lista con el resultado ordenado
    public double tiempoArray; // Tiempo de ejecución usando arreglo
    public double tiempoList; // Tiempo de ejecución usando lista

    // Campos opcionales para paso a paso
    public ArrayList<int[]> pasos; // Lista de estados intermedios del arreglo (solo en algunos algoritmos)
    public int totalPasos; // Número total de pasos registrados

    // Constructor de la clase
    public ResultadoAlgoritmoC(String nombre, String descripcion, ArrayList<Integer> ordenado,
                              double tiempoArray, double tiempoList) {
        this.nombre = nombre; // Inicializa el nombre del algoritmo
        this.descripcion = descripcion; // Inicializa la descripción
        this.ordenado = ordenado; // Inicializa la lista ordenada
        this.tiempoArray = tiempoArray; // Inicializa el tiempo de ejecución con arreglo
        this.tiempoList = tiempoList; // Inicializa el tiempo de ejecución con lista
        this.pasos = new ArrayList<>(); // Inicializa la lista de pasos como vacía
        this.totalPasos = 0; // Inicializa el contador de pasos en 0
    }
}
