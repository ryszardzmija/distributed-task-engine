package com.ryszardzmija.taskengine.task;

import com.ryszardzmija.taskengine.common.Result;
import com.ryszardzmija.taskengine.execution.Task;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GetPrimesTask implements Task<GetPrimesTaskResult, GetPrimesTaskFailure> {
    private final int n;

    /**
     * Creates a task to find primes up to and including n.
     * @param n largest number tested for primality
     */
    public GetPrimesTask(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be nonnegative, got " + n);
        }
        this.n = n;
    }

    @Override
    public Result<GetPrimesTaskResult, GetPrimesTaskFailure> execute() {
        boolean[] isPrime = new boolean[n + 1];

        Arrays.fill(isPrime, true);

        isPrime[0] = false;

        if (n >= 1) {
            isPrime[1] = false;
        }

        for (int i = 2; i <= n; i++) {
            if (isPrime[i]) {
                int j = i * i;

                while (j <= n) {
                    isPrime[j] = false;
                    j += i;
                }
            }
        }

        List<Integer> primes = new ArrayList<>();
        for (int i = 2; i <= n; i++) {
            if (isPrime[i]) {
                primes.add(i);
            }
        }

        return Result.Success.of(new GetPrimesTaskResult(primes));
    }
}
