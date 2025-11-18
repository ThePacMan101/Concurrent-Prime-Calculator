

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class Prime implements Callable<Long> {
    private final long number;

    Prime (long number) {
        this.number = number;
    }

    @Override
    public Long call() throws Exception {
        int squareRoot =(int)Math.sqrt(this.number);
        int divisors = 0;
        int currentDivisor = 1;

        while (currentDivisor <= squareRoot){
            boolean isDivisor = (number % currentDivisor) == 0;
            if(isDivisor) divisors++;
            currentDivisor++;
            if(divisors>1) break;
        }
        if(divisors == 1 && this.number != 1){
            return 1L;
        }else{
            return 0L;
        }
    }
}

public class FuturePool {

    private static final int N = 5_000_000;
    private static final int NTHREADS = 10;

    public static void main(String[] args) {

        ExecutorService executor = Executors.newFixedThreadPool(NTHREADS);
        List<Future<Long>> list = new ArrayList<Future<Long>>();

        for (int i = 0; i < N; i++) {
            Callable<Long> worker = new Prime(i);
            Future<Long> submit = executor.submit(worker);
            list.add(submit);
        }

        System.out.println(list.size());

        long sum = 0;
        for (Future<Long> future : list) {
            try {
                sum += future.get(); // bloqueia se ainda não acabou a execucao
            } catch (InterruptedException e) {
                e.printStackTrace();
            } catch (ExecutionException e) {
                e.printStackTrace();
            }
        }
        System.out.println(sum);
        executor.shutdown();
    }
}
