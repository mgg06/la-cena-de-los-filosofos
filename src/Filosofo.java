// Runnable permite indicar qué hará el filósofo cuando se arranque su hilo
public class Filosofo implements Runnable {
    // Las pausas dejan que se mezclen las acciones de distintos hilos en la consola
    private static final int TIEMPO_PENSANDO_MS = 200;
    private static final int TIEMPO_COMIENDO_MS = 120;

    // El identificador distingue a cada filósofo en los mensajes de la cena
    private final int numero;

    // Estas referencias se comparten con los vecinos porque el palillo físico es el mismo
    private final Palillo izquierdo;
    private final Palillo derecho;

    // Cada filósofo lleva su propia cuenta de las raciones que ha terminado
    private final int totalRaciones;
    private int racionesComidas;

    // Recibe los palillos ya creados en la mesa y las raciones que debe completar
    public Filosofo(int numero, Palillo izquierdo, Palillo derecho, int totalRaciones) {
        this.numero = numero;
        this.izquierdo = izquierdo;
        this.derecho = derecho;
        this.totalRaciones = totalRaciones;
    }

    // El hilo principal consulta este contador después de esperar con join
    // En ese momento el filósofo ya ha terminado de cambiar su cuenta
    public int getRacionesComidas() {
        return racionesComidas;
    }

    // Este método se ejecuta en el hilo que se crea para el filósofo
    @Override
    public void run() {
        try {
            // En cada vuelta piensa, pide los palillos y completa una ración
            for (int racion = 1; racion <= totalRaciones; racion++) {
                System.out.println("Filósofo " + numero + " | Pensando | Ración " + racion);
                Thread.sleep(TIEMPO_PENSANDO_MS);
                comer(racion);
            }
        } catch (InterruptedException e) {
            // sleep y acquire limpian la señal al lanzar la excepción, así que la recupero
            // Al salir de run, este filósofo acaba su turno sin volver a pedir palillos
            Thread.currentThread().interrupt();
            System.out.println("Filósofo " + numero + " | Cena interrumpida");
        }
    }

    // Agrupa lo que ocurre desde que el filósofo tiene hambre hasta que devuelve sus palillos
    private void comer(int racion) throws InterruptedException {
        // Todos piden primero el número menor, incluso quien está sentado entre el 5 y el 1
        // Así, cuando un filósofo espera con un palillo cogido, solo puede esperar por uno mayor
        Palillo primero = izquierdo;
        Palillo segundo = derecho;
        if (izquierdo.getNumero() > derecho.getNumero()) {
            primero = derecho;
            segundo = izquierdo;
        }

        // El mensaje se escribe antes del primer acquire porque el hilo puede quedar esperando
        System.out.println("Filósofo " + numero + " | Hambriento, intentando comer | Palillos "
                + primero.getNumero() + " y " + segundo.getNumero());

        // El primer try empieza cuando el primer permiso ya está en manos del filósofo
        primero.coger();
        try {
            // Si se interrumpe esta espera, solo se ejecuta el finally que devuelve el primero
            segundo.coger();
            try {
                // En este punto tiene los dos palillos, así que ya puede comer sin compartirlos
                System.out.println("Filósofo " + numero + " | Comiendo | Palillos "
                        + primero.getNumero() + " y " + segundo.getNumero() + " | Ración " + racion);
                // sleep pausa este hilo pero los permisos siguen cogidos hasta llegar a los finally
                Thread.sleep(TIEMPO_COMIENDO_MS);

                // La ración se cuenta al terminar la pausa que representa el tiempo de comer
                racionesComidas++;
            } finally {
                // Devuelve el segundo permiso incluso si el hilo se interrumpe mientras come
                segundo.soltar();
            }
        } finally {
            // Devuelve el primero tanto si termina de comer como si se interrumpe antes
            primero.soltar();
        }
    }
}
