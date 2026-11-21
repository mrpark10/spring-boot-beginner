package com.example.demo.javabasics.ch23;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 23장. 어노테이션과 스프링 코드 읽기
 * 아래의 MiniContainer 는 "스프링이 @Service 를 보고 객체를 만들어 주입하는 원리" 를 30줄로 흉내 낸 거예요.
 */
public class Ch23Annotations {

    public static void main(String[] args) throws Exception {

        // 1. 직접 만든 어노테이션을 리플렉션으로 읽기
        for (Method m : Calculator.class.getDeclaredMethods()) {
            if (m.isAnnotationPresent(Tested.class)) {
                Tested t = m.getAnnotation(Tested.class);
                System.out.println(m.getName() + " 은(는) " + t.by() + " 이(가) 테스트함");
            } else {
                System.out.println(m.getName() + " 은(는) 테스트 안 됨");
            }
        }

        // 2. 미니 스프링 — new 를 한 번도 안 쓰고 Controller → Service → Repository 가 연결돼요
        System.out.println("\n=== 미니 스프링 컨테이너 시작 ===");
        MiniContainer container = new MiniContainer();
        MiniController controller = container.getBean(MiniController.class);

        controller.create("자바의 정석");
        controller.create("클린 코드");
        System.out.println("전체 목록: " + controller.findAll());

        // 3. 싱글톤 — 두 번 달라고 해도 같은 객체
        MiniService s1 = container.getBean(MiniService.class);
        MiniService s2 = container.getBean(MiniService.class);
        System.out.println("같은 Service 객체인가? " + (s1 == s2));

        // 4. 스티커가 없는 클래스는 관리하지 않아요
        try {
            container.getBean(NotAComponent.class);
        } catch (IllegalStateException e) {
            System.out.println("거부: " + e.getMessage());
        }
    }
}

// ===== 1. 어노테이션 정의 =====
@Retention(RetentionPolicy.RUNTIME)    // 실행 중에도 읽을 수 있게
@Target(ElementType.METHOD)            // 메서드에만
@interface Tested {
    String by() default "익명";
}

class Calculator {
    @Tested(by = "철수")
    int add(int a, int b) {
        return a + b;
    }

    int minus(int a, int b) {
        return a - b;
    }
}

// ===== 2. 미니 스프링 =====
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)              // 클래스에 붙임
@interface MyComponent {               // 우리만의 @Component / @Service / @Repository
}

@MyComponent
class MiniRepository {                 // @Repository 역할
    private final List<String> store = new ArrayList<>();

    void save(String title) {
        store.add(title);
    }

    List<String> findAll() {
        return List.copyOf(store);
    }
}

@MyComponent
class MiniService {                    // @Service 역할
    private final MiniRepository repository;

    MiniService(MiniRepository repository) {      // @RequiredArgsConstructor 가 만들어주는 생성자와 같은 모양
        this.repository = repository;
    }

    void create(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("제목은 필수입니다.");
        }
        repository.save(title);
    }

    List<String> findAll() {
        return repository.findAll();
    }
}

@MyComponent
class MiniController {                 // @RestController 역할
    private final MiniService service;

    MiniController(MiniService service) {
        this.service = service;
    }

    void create(String title) {
        service.create(title);
        System.out.println("[Controller] 등록: " + title);
    }

    List<String> findAll() {
        return service.findAll();
    }
}

class NotAComponent {
}

class MiniContainer {                  // 스프링 컨테이너 역할
    private final Map<Class<?>, Object> beans = new HashMap<>();

    <T> T getBean(Class<T> type) throws Exception {
        if (beans.containsKey(type)) {                                   // 이미 만들었으면 재사용 (싱글톤)
            return type.cast(beans.get(type));
        }
        if (!type.isAnnotationPresent(MyComponent.class)) {              // 스티커가 없으면 관리 안 함
            throw new IllegalStateException(type.getSimpleName() + " 은(는) @MyComponent 가 아니에요");
        }
        Constructor<?> constructor = type.getDeclaredConstructors()[0];
        Class<?>[] paramTypes = constructor.getParameterTypes();
        Object[] params = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            params[i] = getBean(paramTypes[i]);                          // 필요한 것부터 먼저 만들기 (재귀)
        }
        Object bean = constructor.newInstance(params);                   // 생성자에 넣어주기 = 의존성 주입!
        beans.put(type, bean);
        System.out.println("[컨테이너] " + type.getSimpleName() + " 생성"
                + (paramTypes.length > 0 ? " (" + paramTypes[0].getSimpleName() + " 주입됨)" : ""));
        return type.cast(bean);
    }
}
