
import java.util.LinkedList;


class FilaTarefas {

    private final int nThreads;
    private final MyPoolThreads[] threads;
    private final LinkedList<Runnable> queue;
    private boolean shutdown;

    public FilaTarefas(int nThreads) {
        this.shutdown = false;
        this.nThreads = nThreads;
        queue = new LinkedList<Runnable>();
        threads = new MyPoolThreads[nThreads];
        for (int i = 0; i < nThreads; i++) {
            threads[i] = new MyPoolThreads();
            threads[i].start();
        }
    }

    public void execute(Runnable r) {
        synchronized (queue) {
            if (this.shutdown) {
                return;
            }
            queue.addLast(r);
            queue.notify();
        }
    }

    public void shutdown() {
        synchronized (queue) {
            this.shutdown = true;
            queue.notifyAll();
        }
        for (int i = 0; i < nThreads; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    private class MyPoolThreads extends Thread {

        public void run() {
            Runnable r;
            while (true) {
                synchronized (queue) {
                    while (queue.isEmpty() && (!shutdown)) {
                        try {
                            queue.wait();
                        } catch (InterruptedException ignored) {
                        }
                    }
                    if (queue.isEmpty()) {
                        return;
                    }
                    r = (Runnable) queue.removeFirst();
                }
                try {
                    r.run();
                } catch (RuntimeException e) {
                }
            }
        }
    }
}

class Primo implements Runnable {
    private final int numero;
    private boolean ehPrimo;

    public Primo(int numero) {
        this.numero  = numero;
    }

    public void run() {
        int raizQuadrada =(int)Math.sqrt(numero);
        int divisores = 0;
        int divisorAtual = 1;

        while (divisorAtual <= raizQuadrada){
            boolean ehDivisor = (numero % divisorAtual) == 0;
            if(ehDivisor) divisores++;
            divisorAtual++;
            if(divisores>1) break;
        }
        if(divisores == 1 && this.numero != 1){
            System.out.println(this.numero+" eh primo");
            this.ehPrimo = true;
        }else{
            System.out.println(this.numero+" nao eh primo");
            this.ehPrimo = false;
        }
    }

    public boolean ehPrimo(){
        return this.ehPrimo;
    }
}

class MyPool {
    private static final int NTHREADS = 10;

    public static void main(String[] args) {

        FilaTarefas pool = new FilaTarefas(NTHREADS);

        for (int i = 0; i < 25; i++) {
            Runnable primo = new Primo(i);
            pool.execute(primo);
        }

        pool.shutdown();

        System.out.println("Terminou");
    }
}
