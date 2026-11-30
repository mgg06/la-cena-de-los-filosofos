import java.util.concurrent.Semaphore;

// Representa un palillo de la mesa con su número y su permiso de uso
public class Palillo {
    // El número sirve para reconocer el palillo en consola y decidir en qué orden se coge
    private final int numero;

    // Un permiso significa que solo un filósofo puede tener este palillo a la vez
    // Con true, los hilos que esperan en acquire se atienden por orden de llegada a la cola
    private final Semaphore permiso = new Semaphore(1, true);

    // Guarda el número que le da la clase principal al colocar el palillo en la mesa
    public Palillo(int numero) {
        this.numero = numero;
    }

    // Devuelve el número del palillo y deja el semáforo dentro de esta clase
    public int getNumero() {
        return numero;
    }

    // Intenta conseguir el permiso y espera si otro filósofo ya tiene el palillo
    public void coger() throws InterruptedException {
        permiso.acquire();
    }

    // Devuelve el permiso para que pueda avanzar el siguiente hilo de la cola
    public void soltar() {
        permiso.release();
    }
}
