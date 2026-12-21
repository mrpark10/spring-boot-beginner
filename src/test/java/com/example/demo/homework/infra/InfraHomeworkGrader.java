package com.example.demo.homework.infra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

/**
 * ===== 도커·쿠버네티스 과제 채점기 =====
 *
 * homework/infra/ 의 Dockerfile 과 YAML 을 "읽어서" 모양을 검사해요.
 * (도커·쿠버네티스가 없어도 채점할 수 있게. 진짜로 돌려 보는 방법은 각 파일 맨 위에 있어요)
 *
 *   ./gradlew homework -Phw=docker   (또는 -Phw=k8s — 둘 다 이 채점기 전체를 돌려요)
 */
@Tag("homework")
@DisplayName("도커·쿠버네티스 과제")
class InfraHomeworkGrader {

	private static final Path BASE = Path.of("homework/infra");

	// ---------- 도우미 ----------

	private static String read(String file) throws IOException {
		Path path = BASE.resolve(file);
		if (!Files.exists(path)) {
			fail(path + " 파일이 없어요");
		}
		return Files.readString(path);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> yaml(String file) throws IOException {
		Object loaded;
		try {
			loaded = new Yaml().load(read(file));
		} catch (Exception e) {
			fail(file + " 이 YAML 모양이 아니에요 (들여쓰기를 확인하세요): " + e.getMessage().lines().findFirst().orElse(""));
			return Map.of();
		}
		if (!(loaded instanceof Map)) {
			fail(file + " 이 비어 있어요");
		}
		return (Map<String, Object>) loaded;
	}

	/** "spec.template.metadata.labels" 처럼 점으로 파고들기. 목록은 숫자로: "containers.0" */
	@SuppressWarnings("unchecked")
	private static Object at(Object node, String path) {
		Object current = node;
		for (String key : path.split("\\.")) {
			if (current instanceof Map<?, ?> map) {
				current = map.get(key);
			} else if (current instanceof List<?> list && key.matches("\\d+")) {
				int i = Integer.parseInt(key);
				current = i < list.size() ? list.get(i) : null;
			} else {
				return null;
			}
		}
		return current;
	}

	private static String str(Object node, String path) {
		Object value = at(node, path);
		return value == null ? null : String.valueOf(value);
	}

	/** Dockerfile 에서 주석과 빈 줄을 뺀 명령 줄들 */
	private static List<String> dockerLines() throws IOException {
		List<String> lines = new ArrayList<>();
		for (String line : read("Dockerfile").split("\n")) {
			String trimmed = line.strip();
			if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
				lines.add(trimmed);
			}
		}
		return lines;
	}

	private static int indexOfFirst(List<String> lines, String regex) {
		for (int i = 0; i < lines.size(); i++) {
			if (lines.get(i).matches("(?i)" + regex)) {
				return i;
			}
		}
		return -1;
	}

	// ---------- 1번: Dockerfile ----------

	@Test
	@DisplayName("1번-①: 멀티 스테이지 (JDK 로 빌드 AS 이름, JRE 로 실행)")
	void dockerMultiStage() throws IOException {
		List<String> froms = dockerLines().stream().filter(l -> l.toUpperCase().startsWith("FROM ")).toList();
		assertThat(froms).as("FROM 줄 (2개 이상이어야 멀티 스테이지)").hasSizeGreaterThanOrEqualTo(2);
		assertThat(froms.getFirst()).as("첫 FROM").doesNotContain("???").containsIgnoringCase("jdk").containsIgnoringCase(" AS ");
		assertThat(froms.getLast()).as("마지막 FROM (실행 단계)").doesNotContain("???").containsIgnoringCase("jre");
	}

	@Test
	@DisplayName("1번-②③: build.gradle 먼저, src 나중에 COPY + bootJar")
	void dockerCacheOrder() throws IOException {
		List<String> lines = dockerLines();
		int gradle = indexOfFirst(lines, "COPY .*build\\.gradle.*");
		int src = indexOfFirst(lines, "COPY +src.*");
		int bootJar = indexOfFirst(lines, "RUN .*bootJar.*");
		assertThat(gradle).as("build.gradle 을 COPY 하는 줄").isGreaterThanOrEqualTo(0);
		assertThat(src).as("src 를 COPY 하는 줄").isGreaterThanOrEqualTo(0);
		assertThat(gradle).as("build.gradle COPY 가 src COPY 보다 먼저 (그래야 의존성 캐시를 재사용해요)").isLessThan(src);
		assertThat(bootJar).as("RUN ./gradlew bootJar 줄 (src COPY 다음)").isGreaterThan(src);
	}

	@Test
	@DisplayName("1번-④⑤⑥: COPY --from, root 아닌 USER, EXPOSE 8080, java -jar")
	void dockerRuntime() throws IOException {
		List<String> lines = dockerLines();
		int lastFrom = -1;
		for (int i = 0; i < lines.size(); i++) {
			if (lines.get(i).toUpperCase().startsWith("FROM ")) {
				lastFrom = i;
			}
		}
		List<String> runtime = lines.subList(Math.max(lastFrom, 0), lines.size());
		assertThat(runtime).as("실행 단계에 COPY --from=... 으로 jar 가져오기")
				.anyMatch(l -> l.matches("(?i)COPY +--from=\\S+ .*\\.jar.*"));
		List<String> users = runtime.stream().filter(l -> l.toUpperCase().startsWith("USER ")).toList();
		assertThat(users).as("실행 단계의 USER 줄").isNotEmpty();
		assertThat(users.getLast()).as("USER 는 root 가 아니어야 해요").doesNotContainIgnoringCase("root").doesNotContain(" 0");
		assertThat(runtime).as("EXPOSE 8080").anyMatch(l -> l.matches("(?i)EXPOSE +8080.*"));
		assertThat(runtime).as("ENTRYPOINT 로 java -jar").anyMatch(l -> l.matches("(?i)(ENTRYPOINT|CMD) .*java.*-jar.*"));
	}

	// ---------- 2번: compose ----------

	@Test
	@DisplayName("2번-①: db — mysql:8.4, healthcheck, 볼륨")
	void composeDb() throws IOException {
		Map<String, Object> compose = yaml("compose.yaml");
		assertThat(str(compose, "services.db.image")).as("db 이미지").isEqualTo("mysql:8.4");
		assertThat(at(compose, "services.db.healthcheck.test")).as("db healthcheck.test").isNotNull();
		Object volumes = at(compose, "services.db.volumes");
		assertThat(volumes).as("db volumes").isInstanceOf(List.class);
		assertThat((List<?>) volumes).as("db-data 를 /var/lib/mysql 에").anyMatch(v -> String.valueOf(v).equals("db-data:/var/lib/mysql"));
		assertThat(at(compose, "volumes")).as("맨 아래 volumes:").isInstanceOf(Map.class);
		assertThat(((Map<?, ?>) at(compose, "volumes")).containsKey("db-data")).as("volumes 에 db-data 선언").isTrue();
	}

	@Test
	@DisplayName("2번-②③④⑤: app — build ../.., depends_on healthy, 8089:8080, DB_URL 은 db")
	void composeApp() throws IOException {
		Map<String, Object> compose = yaml("compose.yaml");
		Object build = at(compose, "services.app.build");
		String context = build instanceof Map<?, ?> ? str(build, "context") : String.valueOf(build);
		assertThat(context).as("app build (context)").isIn("../..", "../../", "../../.");
		assertThat(str(compose, "services.app.depends_on.db.condition")).as("depends_on.db.condition").isEqualTo("service_healthy");
		Object ports = at(compose, "services.app.ports");
		assertThat(ports).as("app ports").isInstanceOf(List.class);
		assertThat((List<?>) ports).as("8089:8080").anyMatch(p -> String.valueOf(p).equals("8089:8080"));
		assertThat(str(compose, "services.app.environment.DB_URL")).as("DB_URL")
				.doesNotContain("???").startsWith("jdbc:mysql://db:3306/library");
	}

	// ---------- 3~6번: 쿠버네티스 ----------

	@Test
	@DisplayName("3번: ConfigMap library-config")
	void configMap() throws IOException {
		Map<String, Object> cm = yaml("k8s/configmap.yaml");
		assertThat(str(cm, "kind")).as("kind").isEqualTo("ConfigMap");
		assertThat(str(cm, "metadata.name")).as("이름").isEqualTo("library-config");
		assertThat(str(cm, "data.SPRING_PROFILES_ACTIVE")).as("SPRING_PROFILES_ACTIVE").isEqualTo("prod");
		assertThat(str(cm, "data.DB_URL")).as("DB_URL").isNotNull().startsWith("jdbc:mysql://mysql:3306/");
	}

	@Test
	@DisplayName("4번-①②③: Deployment 3개, 라벨 일치, 이미지·포트")
	void deploymentBasics() throws IOException {
		Map<String, Object> d = yaml("k8s/deployment.yaml");
		assertThat(at(d, "spec.replicas")).as("replicas").isEqualTo(3);
		Object selector = at(d, "spec.selector.matchLabels");
		Object labels = at(d, "spec.template.metadata.labels");
		assertThat(selector).as("selector.matchLabels").isInstanceOf(Map.class);
		assertThat(selector).as("selector.matchLabels 와 template.metadata.labels 가 같아야 해요").isEqualTo(labels);
		assertThat(str(d, "spec.selector.matchLabels.app")).as("app 라벨").isEqualTo("library-api");
		assertThat(str(d, "spec.template.spec.containers.0.image")).as("이미지").isEqualTo("library-api:1.0");
		assertThat(at(d, "spec.template.spec.containers.0.ports.0.containerPort")).as("containerPort").isEqualTo(8080);
	}

	@Test
	@DisplayName("4번-④: envFrom 으로 ConfigMap · Secret")
	void deploymentEnv() throws IOException {
		Map<String, Object> d = yaml("k8s/deployment.yaml");
		Object envFrom = at(d, "spec.template.spec.containers.0.envFrom");
		assertThat(envFrom).as("envFrom").isInstanceOf(List.class);
		List<?> list = (List<?>) envFrom;
		assertThat(list).as("configMapRef: library-config").anyMatch(e -> "library-config".equals(str(e, "configMapRef.name")));
		assertThat(list).as("secretRef: library-secret").anyMatch(e -> "library-secret".equals(str(e, "secretRef.name")));
	}

	@Test
	@DisplayName("4번-⑤⑥: 프로브 두 개와 resources")
	void deploymentProbesAndResources() throws IOException {
		Object c = at(yaml("k8s/deployment.yaml"), "spec.template.spec.containers.0");
		assertThat(str(c, "readinessProbe.httpGet.path")).as("readinessProbe 경로").isEqualTo("/actuator/health/readiness");
		assertThat(at(c, "readinessProbe.httpGet.port")).as("readinessProbe 포트").isEqualTo(8080);
		assertThat(str(c, "livenessProbe.httpGet.path")).as("livenessProbe 경로").isEqualTo("/actuator/health/liveness");
		assertThat(at(c, "livenessProbe.httpGet.port")).as("livenessProbe 포트").isEqualTo(8080);
		assertThat(at(c, "resources.requests.cpu")).as("requests.cpu").isNotNull();
		assertThat(at(c, "resources.requests.memory")).as("requests.memory").isNotNull();
		assertThat(at(c, "resources.limits.memory")).as("limits.memory").isNotNull();
	}

	@Test
	@DisplayName("5번: Service — Pod 라벨 선택, 80 → 8080")
	void service() throws IOException {
		Map<String, Object> s = yaml("k8s/service.yaml");
		assertThat(str(s, "metadata.name")).as("이름").isEqualTo("library-api");
		String type = str(s, "spec.type");
		assertThat(type == null ? "ClusterIP" : type).as("type").isEqualTo("ClusterIP");
		Object podLabels = at(yaml("k8s/deployment.yaml"), "spec.template.metadata.labels");
		assertThat(at(s, "spec.selector")).as("selector 가 deployment 의 Pod 라벨과 같아야 Pod 를 찾아요").isNotNull().isEqualTo(podLabels);
		assertThat(at(s, "spec.ports.0.port")).as("port").isEqualTo(80);
		assertThat(at(s, "spec.ports.0.targetPort")).as("targetPort").isEqualTo(8080);
	}

	@Test
	@DisplayName("6번: HPA — 2~6개, CPU 60%")
	void hpa() throws IOException {
		Map<String, Object> h = yaml("k8s/hpa.yaml");
		assertThat(str(h, "spec.scaleTargetRef.kind")).as("scaleTargetRef.kind").isEqualTo("Deployment");
		assertThat(str(h, "spec.scaleTargetRef.name")).as("scaleTargetRef.name").isEqualTo("library-api");
		assertThat(at(h, "spec.minReplicas")).as("minReplicas").isEqualTo(2);
		assertThat(at(h, "spec.maxReplicas")).as("maxReplicas").isEqualTo(6);
		assertThat(str(h, "spec.metrics.0.resource.name")).as("metrics 자원 이름").isEqualTo("cpu");
		assertThat(at(h, "spec.metrics.0.resource.target.averageUtilization")).as("averageUtilization").isEqualTo(60);
	}
}
