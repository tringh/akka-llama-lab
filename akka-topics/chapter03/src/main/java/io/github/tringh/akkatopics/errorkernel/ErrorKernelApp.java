package io.github.tringh.akkatopics.errorkernel;

import akka.actor.typed.ActorSystem;

import java.util.List;
import java.util.stream.IntStream;

public class ErrorKernelApp {

    public static void main(String... args) {
        var guardian = ActorSystem.create(Guardian.create(), "guardian");

        System.out.println("---------- Batch processing ----------------");
        //guardian.tell(new Guardian.BatchStart(generateBatch(0, 10)));

        System.out.println("---------- Stream processing ----------------");
        guardian.tell(new Guardian.StreamStart(1, generateBatch(0, 5)));
    }

    private static List<String> generateBatch(int seed, int size) {
        return IntStream.iterate(seed, i -> i < seed + size, i -> i + 1)
                .mapToObj(i -> "xtext-" + i)
                .toList();
    }
}
