package com.example.demo.javabasics.ch24;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 24장. 스레드와 동시성 기초
 * 실행할 때마다 결과(순서, 숫자)가 달라질 수 있어요. 여러 번 실행해보세요!
 */
public class Ch24Threads {

    public static void main(String[] args) throws InterruptedException {

        // 1. 스레드 만들기 — 실행 순서는 매번 달라요
        Runnable task = () -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println(Thread.currentThread().getName() + ": " + i);
            }
        };
        Thread t1 = new Thread(task, "일꾼A");
        Thread t2 = new Thread(task, "일꾼B");
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("main: 둘 다 끝났어요\n");

        // 2. 경쟁 상태 — 2만이 나와야 하는데...
        UnsafeCounter unsafe = new UnsafeCounter();
        runTwice(unsafe::increase);
        System.out.println("안전하지 않은 카운터: " + unsafe.getCount() + " (20000 이어야 함) 😱");

        // 3. synchronized
        SyncCounter sync = new SyncCounter();
        runTwice(sync::increase);
        System.out.println("synchronized 카운터: " + sync.getCount() + " ✅");

        // 4. AtomicInteger
        AtomicCounter atomic = new AtomicCounter();
        runTwice(atomic::increase);
        System.out.println("AtomicInteger 카운터: " + atomic.getCount() + " ✅");

        // 5. ArrayList vs ConcurrentHashMap 에 동시에 넣기
        List<Integer> unsafeList = new ArrayList<>();
        Map<Integer, Integer> safeMap = new ConcurrentHashMap<>();
        Runnable addTask = () -> {
            for (int i = 0; i < 10_000; i++) {
                try {
                    unsafeList.add(i);
                } catch (ArrayIndexOutOfBoundsException e) {
                    // ArrayList 는 동시에 add 하면 이런 예외가 날 수도 있어요
                }
                safeMap.merge(i % 10, 1, Integer::sum);
            }
        };
        Thread a = new Thread(addTask);
        Thread b = new Thread(addTask);
        a.start();
        b.start();
        a.join();
        b.join();
        int safeTotal = safeMap.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("ArrayList 크기: " + unsafeList.size() + " (20000 이어야 함)");
        System.out.println("ConcurrentHashMap 합계: " + safeTotal + " ✅\n");

        // 6. 동시 요청에 안전한 메모리 저장소 — lesson4/5 를 안전하게 만든다면
        SafeBookRepository repository = new SafeBookRepository();
        ExecutorService pool = Executors.newFixedThreadPool(8);   // 요청을 처리하는 일꾼 8명 (톰캣 흉내)
        for (int i = 1; i <= 1000; i++) {
            int n = i;
            pool.submit(() -> repository.save("책 " + n));
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("동시에 1000권 저장 → 저장된 수: " + repository.count() + ", 마지막 id: " + repository.lastId());

        // 7. 가상 스레드 (Java 21) — 1만 개도 가볍게
        AtomicInteger done = new AtomicInteger();
        long startTime = System.currentTimeMillis();
        try (ExecutorService virtual = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 10_000; i++) {
                virtual.submit(() -> {
                    Thread.sleep(100);           // DB 응답을 기다리는 척
                    done.incrementAndGet();
                    return null;
                });
            }
        }
        System.out.println("가상 스레드 1만 개 완료: " + done.get() + "개, "
                + (System.currentTimeMillis() - startTime) + "ms (100ms 짜리 작업 1만 개)");
    }

    // 같은 작업을 스레드 2개로 각각 1만 번씩 실행
    static void runTwice(Runnable action) throws InterruptedException {
        Runnable task = () -> {
            for (int i = 0; i < 10_000; i++) {
                action.run();
            }
        };
        Thread x = new Thread(task);
        Thread y = new Thread(task);
        x.start();
        y.start();
        x.join();
        y.join();
    }
}

class UnsafeCounter {
    private int count = 0;

    void increase() {
        count++;              // 읽기 → +1 → 저장 (3단계라 끼어들 수 있음)
    }

    int getCount() {
        return count;
    }
}

class SyncCounter {
    private int count = 0;

    synchronized void increase() {   // 한 번에 한 스레드만
        count++;
    }

    synchronized int getCount() {
        return count;
    }
}

class AtomicCounter {
    private final AtomicInteger count = new AtomicInteger();

    void increase() {
        count.incrementAndGet();     // 쪼갤 수 없는 한 번의 연산
    }

    int getCount() {
        return count.get();
    }
}

class SafeBookRepository {
    private final Map<Long, String> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    long save(String title) {
        long id = sequence.incrementAndGet();   // id 가 겹치지 않아요
        store.put(id, title);
        return id;
    }

    int count() {
        return store.size();
    }

    long lastId() {
        return sequence.get();
    }
}
