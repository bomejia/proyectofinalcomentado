/* 
   Esta clase DataGenerator se encarga de generar y manipular datos de prueba 
   para los algoritmos de ordenamiento. 
   Proporciona métodos para crear arreglos de números aleatorios, 
   convertirlos en listas, y clonar tanto arreglos como listas. 
   Es útil para alimentar los algoritmos con datos reproducibles y variados.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

import java.util.ArrayList; // Importa la clase ArrayList para manejar listas dinámicas
import java.util.Arrays;    // Importa utilidades para trabajar con arreglos
import java.util.Random;    // Importa la clase Random para generar números aleatorios

public class DataGeneratorC { // Declara la clase pública DataGenerator
    private static final Random rnd = new Random(); // Crea un objeto Random compartido para generar números aleatorios

    // Genera n números aleatorios de 3 dígitos (100–999)
    public static int[] generateRandomArray(int n) { // Método estático que devuelve un arreglo de enteros aleatorios
        int[] a = new int[n]; // Crea un arreglo de tamaño n
        for (int i = 0; i < n; i++) a[i] = rnd.nextInt(900) + 100; // Llena cada posición con un número aleatorio entre 100 y 999
        return a; // Devuelve el arreglo generado
    }

    // Genera n números aleatorios en rango [minInclusive, maxInclusive]
    public static int[] generateRandomArrayRange(int n, int minInclusive, int maxInclusive) { // Método para generar números en un rango específico
        int[] a = new int[n]; // Crea un arreglo de tamaño n
        int range = maxInclusive - minInclusive + 1; // Calcula el tamaño del rango
        for (int i = 0; i < n; i++) a[i] = rnd.nextInt(range) + minInclusive; // Genera números dentro del rango y los asigna al arreglo
        return a; // Devuelve el arreglo generado
    }

    // Convierte arreglo a ArrayList<Integer>
    public static ArrayList<Integer> arrayToArrayList(int[] arr) { // Método que convierte un arreglo en una lista ArrayList
        ArrayList<Integer> list = new ArrayList<>(arr.length); // Crea una lista con capacidad inicial igual al tamaño del arreglo
        for (int v : arr) list.add(v); // Recorre el arreglo y agrega cada elemento a la lista
        return list; // Devuelve la lista creada
    }

    // Clonar arreglo
    public static int[] cloneArray(int[] src) { // Método que clona un arreglo
        return Arrays.copyOf(src, src.length); // Usa Arrays.copyOf para crear una copia exacta del arreglo
    }

    // Clonar lista
    public static ArrayList<Integer> cloneList(ArrayList<Integer> src) { // Método que clona una lista
        return new ArrayList<>(src); // Crea una nueva lista copiando todos los elementos de la lista original
    }
}
