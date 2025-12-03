/* 
   Esta clase Main es el punto de entrada del programa.
   Se encarga de:
   - Configurar tamaños de prueba y opciones de ejecución.
   - Ejecutar pruebas iniciales con los algoritmos de ordenamiento.
   - Mostrar resultados en consola y en ventanas gráficas.
   - Coordinar la ejecución concurrente de los 12 algoritmos usando hilos.
   - Contiene la colección de algoritmos (AlgorithmCollection) y sus implementaciones.
   En resumen: orquesta todo el flujo del proyecto de comparación de algoritmos.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

/*
 Roberto Naredo Medellin AL07149679
 Rodrigo Mejia Rocha AL03028726
 Areli Soraya Perdue Centeno AL03072223
 */

import java.util.ArrayList; // Importa la clase ArrayList para manejar listas dinámicas
import java.util.Arrays;    // Importa utilidades para trabajar con arreglos
import java.util.Scanner;   // Importa Scanner para leer entradas del usuario
import java.util.concurrent.CountDownLatch; // Importa CountDownLatch para sincronizar hilos
import javax.swing.*;       // Importa librerías de Swing para interfaces gráficas

public class MainC { // Clase principal del programa

    /* --------------------------- CONFIG --------------------------- */
    private static final int SIZE_A = 100;        // Tamaño opción A
    private static final int SIZE_B = 50000;      // Tamaño opción B
    private static final int SIZE_C = 100000;     // Tamaño opción C
    private static final int SIZE_D = 100000;     // Tamaño opción D (valores 1..5)
    private static final int PRUEBA = 10;         // Tamaño de prueba inicial (10 elementos)
        /* --------------------------- MAIN --------------------------- */
    public static void main(String[] args) throws InterruptedException { // Método principal
        Scanner sc = new Scanner(System.in); // Crea objeto para leer entrada del usuario
        AlgorithmCollection algos = new AlgorithmCollection(); // Instancia colección de algoritmos
        boolean keepRunning = true; // Controla si el programa sigue ejecutándose

        System.out.println("Proyecto: Comparacion concurrente de algoritmos de ordenamiento"); // Mensaje inicial
        System.out.println("Primero se ejecutaran pruebas iniciales con 10 elementos de 3 digitos para validar las 12 funciones."); // Explicación

        // Generar base de 10 elementos (prueba inicial)
        int[] base10Array = DataGeneratorC.generateRandomArray(PRUEBA); // Genera arreglo aleatorio de 10 elementos
        ArrayList<Integer> base10List = DataGeneratorC.arrayToArrayList(base10Array); // Convierte arreglo a lista

        // Ejecutar las 12 funciones una vez cada una (secuencialmente, no paralelo)
        System.out.println("\n--- Prueba inicial (10 elementos) - Ejecutando las 12 funciones una vez cada una ---\n");
        runInitialTests(algos, base10Array, base10List); // Llama método de prueba inicial
        
        // Abrir la ventana gráfica con los mismos datos
        SwingUtilities.invokeLater(() -> { // Ejecuta en hilo de interfaz gráfica
            new VentanaPruebaFuncionamientoC(algos, base10Array, base10List).setVisible(true); // Muestra ventana de prueba
        });

        // Bucle principal del menú
        do {
            try {
                // Pedir opción al usuario
                String opcion = ""; // Variable para guardar opción
                while (!opcion.matches("[ABCDabcd]")) { // Valida que sea A, B, C o D
                    System.out.print("Selecciona opción (A/B/C/D): "); // Pide opción
                    opcion = sc.nextLine().trim(); // Lee entrada
                }

                // Pedir tiempo al usuario
                int segundos = 0; // Variable para tiempo
                while (segundos <= 0) { // Valida que sea positivo
                    System.out.print("Ingresa tiempo total en segundos (ej. 180 para 3 minutos): "); // Pide tiempo
                    try {
                        segundos = Integer.parseInt(sc.nextLine().trim()); // Convierte entrada a número
                    } catch (Exception e) {
                        segundos = 0; // Si falla, reinicia
                    }
                }

                // Ejecutar prueba y capturar resultados
                StatsCollectorC stats = runComparison(opcion.charAt(0), segundos, algos); // Llama comparación concurrente

                // Variables finales para usar en lambda
                final int segundosFinal = segundos; // Guarda tiempo final
                final StatsCollectorC statsFinal = stats; // Guarda resultados

                // Mostrar ventana de finalización con resultados
                SwingUtilities.invokeLater(() -> {
                    new VentanasResultadosC.VentanaFinal(segundosFinal, statsFinal).setVisible(true); // Muestra ventana final
                });

            } catch (Exception e) {
                System.err.println("Ha ocurrido un error durante la ejecución: " + e.getMessage()); // Manejo de errores
            }

            // Preguntar si desea otra comparación
            String continueOption = ""; // Variable para respuesta
            while (!continueOption.matches("[SsNn]")) { // Valida S o N
                System.out.print("\n¿Deseas realizar otra comparación? (S/N): "); // Pide respuesta
                continueOption = sc.nextLine().trim(); // Lee entrada
            }
            keepRunning = continueOption.equalsIgnoreCase("S"); // Si es S, sigue ejecutando

        } while (keepRunning); // Repite mientras sea S

        System.out.println("\nFin del programa.."); // Mensaje final
        sc.close(); // Cierra scanner
    }
    /* --------------------------- Prueba inicial --------------------------- */
    public static void runInitialTests(AlgorithmCollection algos, int[] baseArray, ArrayList<Integer> baseList) { // Ejecuta prueba inicial con todos los algoritmos
        System.out.println("=== ARREGLO ORIGINAL ==="); // Muestra título
        System.out.println(Arrays.toString(baseArray)); // Imprime el arreglo original
        System.out.println(); // Línea en blanco

        for (String name : AlgorithmCollection.ALGO_NAMES) { // Recorre todos los algoritmos disponibles
            try {
                System.out.println(name + ": " + getDescription(name)); // Imprime nombre y descripción del algoritmo

                // Variante con arreglo
                int[] copyArr = Arrays.copyOf(baseArray, baseArray.length); // Copia el arreglo original
                long t0 = System.nanoTime(); // Marca tiempo inicial
                ArrayList<Integer> sortedFromArray = algos.sortArrayByName(name, copyArr); // Ordena usando el algoritmo
                long t1 = System.nanoTime(); // Marca tiempo final
                double elapsedMsArr = (t1 - t0) / 1_000_000.0; // Calcula tiempo en milisegundos
                System.out.println("Ordenado: " + sortedFromArray); // Imprime resultado ordenado
                System.out.printf("%sArray -> funcionando (%.3f ms)%n", name, elapsedMsArr); // Imprime tiempo de ejecución

                // Variante con lista
                ArrayList<Integer> copyList = new ArrayList<>(baseList); // Copia la lista original
                long l0 = System.nanoTime(); // Tiempo inicial
                ArrayList<Integer> sortedFromList = algos.sortListByName(name, copyList); // Ordena usando el algoritmo
                long l1 = System.nanoTime(); // Tiempo final
                double elapsedMsList = (l1 - l0) / 1_000_000.0; // Calcula tiempo en milisegundos
                System.out.printf("%sList  -> funcionando (%.3f ms)%n%n", name, elapsedMsList); // Imprime tiempo de ejecución

            } catch (Exception e) { // Manejo de errores
                System.out.println("Error en prueba inicial para " + name + ": " + e.getMessage()); // Mensaje de error
            }
        }

        System.out.println("===== FIN DE LA PRUEBA INICIAL ====="); // Mensaje final
    }

    private static String getDescription(String name) { // Devuelve descripción textual de cada algoritmo
        switch (name) {
            case "Bubble": return "compara elementos adyacentes y los intercambia si estan en orden incorrecto.";
            case "Selection": return "busca el menor elemento y lo coloca al inicio, repitiendo el proceso.";
            case "Insertion": return "inserta cada elemento en su posicion correcta dentro de la parte ya ordenada.";
            case "Shell": return "mejora insertion sort usando saltos para mover elementos mas rapido.";
            case "Merge": return "divide el arreglo en mitades, las ordena y luego las combina.";
            case "Quick": return "elige un pivote y separa los menores y mayores, ordenando recursivamente.";
            default: return "algoritmo desconocido."; // Si no coincide, devuelve mensaje genérico
        }
    }

    public static ArrayList<ResultadoAlgoritmoC> runInitialTestsConDatos(AlgorithmCollection algos, int[] baseArray, ArrayList<Integer> baseList) { // Ejecuta pruebas iniciales y devuelve resultados detallados
        ArrayList<ResultadoAlgoritmoC> resultados = new ArrayList<>(); // Lista para almacenar resultados

        for (String name : AlgorithmCollection.ALGO_NAMES) { // Recorre todos los algoritmos
            try {
                String descripcion = getDescription(name); // Obtiene descripción del algoritmo

                // Caso especial: Bubble con 10 elementos → guardar pasos
                if (name.equals("Bubble") && baseArray.length == 10) { // Si es Bubble y el arreglo tiene 10 elementos
                    int[] copyArr = Arrays.copyOf(baseArray, baseArray.length); // Copia el arreglo original
                    ArrayList<int[]> pasos = new ArrayList<>(); // Lista para guardar estados intermedios

                    long t0 = System.nanoTime(); // Tiempo inicial
                    // Bubble instrumentado SOLO en prueba inicial
                    for (int i = 0; i < copyArr.length - 1; i++) { // Recorre el arreglo
                        for (int j = 0; j < copyArr.length - i - 1; j++) { // Compara elementos adyacentes
                            if (copyArr[j] > copyArr[j + 1]) { // Si están en orden incorrecto
                                int temp = copyArr[j]; // Guarda temporalmente
                                copyArr[j] = copyArr[j + 1]; // Intercambia
                                copyArr[j + 1] = temp; // Completa el swap
                                pasos.add(Arrays.copyOf(copyArr, copyArr.length)); // Guarda estado del arreglo
                            }
                        }
                    }
                    long t1 = System.nanoTime(); // Tiempo final
                    double tiempoArray = (t1 - t0) / 1_000_000.0; // Calcula tiempo en ms

                    // Variante con lista
                    ArrayList<Integer> copyList = new ArrayList<>(baseList); // Copia lista original
                    long l0 = System.nanoTime(); // Tiempo inicial
                    ArrayList<Integer> sortedFromList = algos.sortListByName(name, copyList); // Ordena lista
                    long l1 = System.nanoTime(); // Tiempo final
                    double tiempoList = (l1 - l0) / 1_000_000.0; // Calcula tiempo en ms

                    // Convertir arreglo final a lista
                    ArrayList<Integer> sortedFromArray = new ArrayList<>(); // Lista para resultado
                    for (int val : copyArr) { // Recorre arreglo ordenado
                        sortedFromArray.add(val); // Agrega cada valor
                    }

                    ResultadoAlgoritmoC r = new ResultadoAlgoritmoC(name, descripcion, sortedFromArray, tiempoArray, tiempoList); // Crea objeto resultado
                    r.pasos = pasos; // Guarda pasos intermedios
                    r.totalPasos = pasos.size(); // Guarda número de pasos
                    resultados.add(r); // Agrega resultado a lista

                } else { // Para los demás algoritmos
                    int[] copyArr = Arrays.copyOf(baseArray, baseArray.length); // Copia arreglo
                    long t0 = System.nanoTime(); // Tiempo inicial
                    ArrayList<Integer> sortedFromArray = algos.sortArrayByName(name, copyArr); // Ordena arreglo
                    long t1 = System.nanoTime(); // Tiempo final
                    double tiempoArray = (t1 - t0) / 1_000_000.0; // Calcula tiempo en ms

                    ArrayList<Integer> copyList = new ArrayList<>(baseList); // Copia lista
                    long l0 = System.nanoTime(); // Tiempo inicial
                    ArrayList<Integer> sortedFromList = algos.sortListByName(name, copyList); // Ordena lista
                    long l1 = System.nanoTime(); // Tiempo final
                    double tiempoList = (l1 - l0) / 1_000_000.0; // Calcula tiempo en ms

                    resultados.add(new ResultadoAlgoritmoC(name, descripcion, sortedFromArray, tiempoArray, tiempoList)); // Agrega resultado
                }

            } catch (Exception e) { // Manejo de errores
                System.out.println("Error en prueba inicial para " + name + ": " + e.getMessage()); // Mensaje de error
            }
        }

        return resultados; // Devuelve lista de resultados
    }
    /* --------------------------- Comparacion concurrente --------------------------- */
    public static StatsCollectorC runComparison(char option, int segundos, AlgorithmCollection algos) throws InterruptedException { // Método que ejecuta la comparación concurrente de algoritmos
        int chosenSize; // Variable para guardar el tamaño elegido
        int[] baseArray; // Arreglo base de datos
        ArrayList<Integer> baseList; // Lista base de datos

        // Selección del tamaño según la opción
        switch (Character.toUpperCase(option)) { // Convierte la opción a mayúscula y selecciona el caso
            case 'A': // Opción A
                chosenSize = SIZE_A; // Asigna tamaño A
                baseArray = DataGeneratorC.generateRandomArray(chosenSize); // Genera arreglo aleatorio de tamaño A
                break;
            case 'B': // Opción B
                chosenSize = SIZE_B; // Asigna tamaño B
                baseArray = DataGeneratorC.generateRandomArray(chosenSize); // Genera arreglo aleatorio de tamaño B
                break;
            case 'C': // Opción C
                chosenSize = SIZE_C; // Asigna tamaño C
                baseArray = DataGeneratorC.generateRandomArray(chosenSize); // Genera arreglo aleatorio de tamaño C
                break;
            case 'D': // Opción D
            default: // Caso por defecto
                chosenSize = SIZE_D; // Asigna tamaño D
                baseArray = DataGeneratorC.generateRandomArrayRange(chosenSize, 1, 5); // Genera arreglo aleatorio con valores entre 1 y 5
                break;
        }
        baseList = DataGeneratorC.arrayToArrayList(baseArray); // Convierte el arreglo generado en lista

        System.out.println("Colección seleccionada: " + option + " (" + chosenSize + " elementos)"); // Muestra opción y tamaño elegido
        System.out.println("Tiempo total (segundos): " + segundos); // Muestra tiempo total
        System.out.println("Iniciando ejecución concurrente con 12 hilos...\n"); // Mensaje de inicio

        // Crear StatsCollector y guardar el tamaño elegido
        StatsCollectorC stats = new StatsCollectorC(); // Instancia objeto para recolectar estadísticas
        stats.setChosenSize(chosenSize); // Guarda el tamaño elegido en el objeto de estadísticas

        CountDownLatch startLatch = new CountDownLatch(1); // Latch para sincronizar inicio de hilos
        Thread[] threads = new Thread[12]; // Arreglo para guardar los hilos (6 algoritmos × 2 variantes)
        int idx = 0; // Índice para recorrer el arreglo de hilos
        long endTimeMillis = System.currentTimeMillis() + segundos * 1000L; // Calcula tiempo límite de ejecución en milisegundos

        // Crear hilos para arrays
        for (String algoName : AlgorithmCollection.ALGO_NAMES) { // Recorre todos los algoritmos
            threads[idx++] = new Thread(new SortWorkerC(algoName, true, baseArray, baseList, endTimeMillis, startLatch, stats, algos)); // Crea hilo para versión array
        }
        // Crear hilos para listas
        for (String algoName : AlgorithmCollection.ALGO_NAMES) { // Recorre todos los algoritmos
            threads[idx++] = new Thread(new SortWorkerC(algoName, false, baseArray, baseList, endTimeMillis, startLatch, stats, algos)); // Crea hilo para versión lista
        }

        // Lanzar hilos
        for (Thread t : threads) t.start(); // Inicia todos los hilos
        Thread.sleep(50); // Espera breve para asegurar que todos estén listos
        long realStart = System.currentTimeMillis(); // Marca tiempo real de inicio
        startLatch.countDown(); // Libera el latch para que todos los hilos comiencen

        for (Thread t : threads) t.join(); // Espera a que todos los hilos terminen

        long realEnd = System.currentTimeMillis(); // Marca tiempo real de fin
        System.out.println("\nEjecución finalizada. Tiempo total real (ms): " + (realEnd - realStart)); // Muestra tiempo total real

        stats.printReport(); // Imprime reporte de estadísticas
        stats.printRanking(); // Imprime ranking de algoritmos
        return stats; // Devuelve objeto con resultados
    }

    /* --------------------------- Util de verificacion --------------------------- */
    private static boolean isSortedList(ArrayList<Integer> list) { // Método auxiliar que verifica si una lista está ordenada
        for (int i = 1; i < list.size(); i++) { // Recorre la lista desde el segundo elemento hasta el final
            if (list.get(i - 1) > list.get(i)) return false; // Si encuentra un elemento mayor que el siguiente, la lista no está ordenada
        }
        return true; // Si no encuentra problemas, devuelve true (lista ordenada)
    }
    /* --------------------------- AlgorithmCollection --------------------------- */
    public static class AlgorithmCollection { // Clase interna que agrupa todas las implementaciones de algoritmos
        public static final String[] ALGO_NAMES = {"Bubble", "Selection", "Insertion", "Shell", "Merge", "Quick"}; // Lista de nombres de algoritmos disponibles

        // Instancias de cada algoritmo
        private final BubbleSort bubble = new BubbleSort(); // Instancia de BubbleSort
        private final SelectionSort selection = new SelectionSort(); // Instancia de SelectionSort
        private final InsertionSort insertion = new InsertionSort(); // Instancia de InsertionSort
        private final ShellSort shell = new ShellSort(); // Instancia de ShellSort
        private final MergeSort merge = new MergeSort(); // Instancia de MergeSort
        private final QuickSort quick = new QuickSort(); // Instancia de QuickSort

        public ArrayList<Integer> sortArrayByName(String name, int[] arr) { // Método que ordena un arreglo según el nombre del algoritmo
            switch (name) { // Selecciona algoritmo según nombre
                case "Bubble": return bubble.sortArray(arr);
                case "Selection": return selection.sortArray(arr);
                case "Insertion": return insertion.sortArray(arr);
                case "Shell": return shell.sortArray(arr);
                case "Merge": return merge.sortArray(arr);
                case "Quick": return quick.sortArray(arr);
                default: throw new IllegalArgumentException("Algoritmo desconocido: " + name); // Si no coincide, lanza error
            }
        }

        public ArrayList<Integer> sortListByName(String name, ArrayList<Integer> list) { // Método que ordena una lista según el nombre del algoritmo
            switch (name) { // Selecciona algoritmo según nombre
                case "Bubble": return bubble.sortList(list);
                case "Selection": return selection.sortList(list);
                case "Insertion": return insertion.sortList(list);
                case "Shell": return shell.sortList(list);
                case "Merge": return merge.sortList(list);
                case "Quick": return quick.sortList(list);
                default: throw new IllegalArgumentException("Algoritmo desconocido: " + name); // Si no coincide, lanza error
            }
        }
    }

    /* --------------------------- Sorters (implementaciones) --------------------------- */
    interface Sorter { // Interfaz que define el contrato para los algoritmos de ordenamiento
        ArrayList<Integer> sortArray(int[] data); // Método para ordenar un arreglo
        ArrayList<Integer> sortList(ArrayList<Integer> data); // Método para ordenar una lista
    }

    static class BubbleSort implements Sorter { // Implementación del algoritmo Bubble Sort
        @Override
        public ArrayList<Integer> sortArray(int[] data) {
            int n = data.length;
            int[] arr = Arrays.copyOf(data, n); // Copia del arreglo original
            for (int i = 0; i < n - 1; i++) {
                boolean swapped = false; // Bandera para saber si hubo intercambio
                for (int j = 0; j < n - 1 - i; j++) {
                    if (arr[j] > arr[j + 1]) { // Si están en orden incorrecto
                        int tmp = arr[j]; arr[j] = arr[j + 1]; arr[j + 1] = tmp; // Intercambia
                        swapped = true;
                    }
                }
                if (!swapped) break; // Si no hubo intercambios, el arreglo ya está ordenado
            }
            return DataGeneratorC.arrayToArrayList(arr); // Devuelve el arreglo ordenado como lista
        }

        @Override
        public ArrayList<Integer> sortList(ArrayList<Integer> data) {
            int[] arr = listToArray(data); // Convierte lista a arreglo
            return sortArray(arr); // Reutiliza el método de arreglo
        }
    }

    static class SelectionSort implements Sorter { // Implementación del algoritmo Selection Sort
        @Override
        public ArrayList<Integer> sortArray(int[] data) {
            int n = data.length;
            int[] arr = Arrays.copyOf(data, n);
            for (int i = 0; i < n - 1; i++) {
                int minIdx = i; // Supone que el mínimo está en la posición actual
                for (int j = i + 1; j < n; j++) {
                    if (arr[j] < arr[minIdx]) minIdx = j; // Actualiza índice del mínimo
                }
                int tmp = arr[minIdx]; arr[minIdx] = arr[i]; arr[i] = tmp; // Intercambia mínimo con posición actual
            }
            return DataGeneratorC.arrayToArrayList(arr);
        }

        @Override
        public ArrayList<Integer> sortList(ArrayList<Integer> data) {
            int[] arr = listToArray(data);
            return sortArray(arr);
        }
    }

    static class InsertionSort implements Sorter { // Implementación del algoritmo Insertion Sort
        @Override
        public ArrayList<Integer> sortArray(int[] data) {
            int n = data.length;
            int[] arr = Arrays.copyOf(data, n);
            for (int i = 1; i < n; i++) {
                int key = arr[i]; // Elemento actual a insertar
                int j = i - 1;
                while (j >= 0 && arr[j] > key) { // Mientras haya elementos mayores
                    arr[j + 1] = arr[j]; // Desplaza hacia la derecha
                    j--;
                }
                arr[j + 1] = key; // Inserta el elemento en su posición correcta
            }
            return DataGeneratorC.arrayToArrayList(arr);
        }

        @Override
        public ArrayList<Integer> sortList(ArrayList<Integer> data) {
            int[] arr = listToArray(data);
            return sortArray(arr);
        }
    }

    static class ShellSort implements Sorter { // Implementación del algoritmo Shell Sort
        @Override
        public ArrayList<Integer> sortArray(int[] data) {
            int n = data.length;
            int[] arr = Arrays.copyOf(data, n);
            for (int gap = n / 2; gap > 0; gap /= 2) { // Define saltos decrecientes
                for (int i = gap; i < n; i++) {
                    int temp = arr[i];
                    int j = i;
                    while (j >= gap && arr[j - gap] > temp) { // Mientras haya elementos mayores
                        arr[j] = arr[j - gap];
                        j -= gap;
                    }
                    arr[j] = temp;
                }
            }
            return DataGeneratorC.arrayToArrayList(arr);
        }

        @Override
        public ArrayList<Integer> sortList(ArrayList<Integer> data) {
            int[] arr = listToArray(data);
            return sortArray(arr);
        }
    }

    static class MergeSort implements Sorter { // Implementación del algoritmo Merge Sort
        @Override
        public ArrayList<Integer> sortArray(int[] data) {
            int[] arr = Arrays.copyOf(data, data.length);
            mergeSort(arr, 0, arr.length - 1); // Llama recursivamente al método mergeSort
            return DataGeneratorC.arrayToArrayList(arr);
        }

        private void mergeSort(int[] a, int left, int right) {
            if (left >= right) return; // Caso base
            int mid = left + (right - left) / 2;
            mergeSort(a, left, mid); // Ordena mitad izquierda
            mergeSort(a, mid + 1, right); // Ordena mitad derecha
            merge(a, left, mid, right); // Fusiona ambas mitades
        }

        private void merge(int[] a, int left, int mid, int right) {
            int n1 = mid - left + 1;
            int n2 = right - mid;
            int[] L = new int[n1];
            int[] R = new int[n2];
            System.arraycopy(a, left, L, 0, n1);
            System.arraycopy(a, mid + 1, R, 0, n2);
            int i = 0, j = 0, k = left;
            while (i < n1 && j < n2) {
                if (L[i] <= R[j]) a[k++] = L[i++];
                else a[k++] = R[j++];
            }
            while (i < n1) a[k++] = L[i++];
            while (j < n2) a[k++] = R[j++];
        }

        @Override
        public ArrayList<Integer> sortList(ArrayList<Integer> data) {
            int[] arr = listToArray(data);
            return sortArray(arr);
        }
    }

       static class QuickSort implements Sorter { // Implementación del algoritmo Quick Sort
        @Override
        public ArrayList<Integer> sortArray(int[] data) { // Ordena un arreglo usando Quick Sort
            int[] arr = Arrays.copyOf(data, data.length); // Copia del arreglo original
            quickSort(arr, 0, arr.length - 1); // Llama al método quickSort sobre todo el arreglo
            return DataGeneratorC.arrayToArrayList(arr); // Devuelve el arreglo ordenado como lista
        }

        private void quickSort(int[] a, int lo, int hi) { // Método recursivo de Quick Sort
            if (hi - lo > 10000) { // Si el segmento es muy grande, usa Insertion Sort como optimización
                insertionSort(a, lo, hi); // Llama a Insertion Sort para ese rango
                return; // Termina la ejecución en este caso
            }
            if (lo >= hi) return; // Caso base: subarreglo vacío o de un solo elemento

            int p = partition(a, lo, hi); // Particiona el arreglo y obtiene la posición del pivote
            quickSort(a, lo, p - 1); // Ordena recursivamente la parte izquierda
            quickSort(a, p + 1, hi); // Ordena recursivamente la parte derecha
        }

        private int partition(int[] a, int lo, int hi) { // Método para particionar el arreglo
            int pivot = a[hi]; // Selecciona el último elemento como pivote
            int i = lo - 1; // Índice para elementos menores al pivote
            for (int j = lo; j < hi; j++) { // Recorre el subarreglo
                if (a[j] <= pivot) { // Si el elemento es menor o igual al pivote
                    i++; // Avanza índice de menores
                    int t = a[i]; a[i] = a[j]; a[j] = t; // Intercambia elementos
                }
            }
            int t = a[i + 1]; a[i + 1] = a[hi]; a[hi] = t; // Coloca el pivote en su posición final
            return i + 1; // Devuelve índice del pivote
        }

        private void insertionSort(int[] a, int lo, int hi) { // Método auxiliar: Insertion Sort para rangos grandes
            for (int i = lo + 1; i <= hi; i++) { // Recorre desde el segundo elemento del rango
                int key = a[i]; // Elemento actual
                int j = i - 1; // Índice anterior
                while (j >= lo && a[j] > key) { // Mientras haya elementos mayores
                    a[j + 1] = a[j]; // Desplaza hacia la derecha
                    j--; // Retrocede
                }
                a[j + 1] = key; // Inserta el elemento en su posición correcta
            }
        }

        @Override
        public ArrayList<Integer> sortList(ArrayList<Integer> data) { // Ordena una lista usando Quick Sort
            int[] arr = listToArray(data); // Convierte lista a arreglo
            return sortArray(arr); // Reutiliza el método de arreglo
        }
    }

    /* --------------------------- Utilities --------------------------- */
    private static int[] listToArray(ArrayList<Integer> list) { // Convierte una lista en un arreglo
        int[] arr = new int[list.size()];// Crea un arreglo del mismo tamaño que la lista
        for (int i = 0; i < list.size(); i++) arr[i] = list.get(i); // Copia cada elemento de la lista al arreglo
        return arr; // Devuelve el arreglo resultante
    }
}
