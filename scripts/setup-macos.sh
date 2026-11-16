#!/usr/bin/env bash
#
# macOS (Apple Silicon / Intel) 스프링 부트 개발 환경 설치 스크립트
#
# 하는 일
#   1. Homebrew 로 JDK 21 (openjdk@21) 설치
#   2. Homebrew 로 Spring Boot CLI 설치 (Spring 공식 tap)
#   3. ~/.zshrc 에 JAVA_HOME, PATH 추가
#   4. IntelliJ IDEA 에 JDK 21 을 "21" 이라는 이름으로 등록
#
# 사용법
#   chmod +x scripts/setup-macos.sh
#   ./scripts/setup-macos.sh
#
# 여러 번 실행해도 안전합니다. (이미 된 단계는 건너뜀)

set -euo pipefail

say()  { printf "\n\033[1;32m==> %s\033[0m\n" "$*"; }
warn() { printf "\033[1;33m[주의] %s\033[0m\n" "$*"; }

# ---------------------------------------------------------------
# 0. Homebrew 확인
# ---------------------------------------------------------------
if ! command -v brew >/dev/null 2>&1; then
  echo "Homebrew 가 없습니다. 먼저 https://brew.sh 의 설치 명령을 실행하세요."
  exit 1
fi
BREW_PREFIX="$(brew --prefix)"   # Apple Silicon: /opt/homebrew, Intel: /usr/local

# ---------------------------------------------------------------
# 1. JDK 21 설치
# ---------------------------------------------------------------
say "1/4 JDK 21 설치"
if brew list openjdk@21 >/dev/null 2>&1; then
  echo "이미 설치되어 있습니다."
else
  brew install openjdk@21
fi
JDK_HOME="$BREW_PREFIX/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
# 이 스크립트 안에서도 바로 쓸 수 있게 지정 (spring 명령이 JAVA_HOME 을 필요로 함)
export JAVA_HOME="$JDK_HOME"
export PATH="$JAVA_HOME/bin:$PATH"
java -version

# ---------------------------------------------------------------
# 2. Spring Boot CLI 설치
#    spring-io/tap 은 Spring 공식 저장소지만 brew 가 기본으로 막아두기 때문에
#    spring-boot formula 하나만 신뢰(trust) 등록합니다.
# ---------------------------------------------------------------
say "2/4 Spring Boot CLI 설치"
if brew list spring-boot >/dev/null 2>&1; then
  echo "이미 설치되어 있습니다."
else
  brew tap spring-io/tap
  brew trust --formula spring-io/tap/spring-boot 2>/dev/null || true
  brew install spring-io/tap/spring-boot
fi
spring --version

# ---------------------------------------------------------------
# 3. ~/.zshrc 에 JAVA_HOME / PATH 추가
# ---------------------------------------------------------------
say "3/4 JAVA_HOME 설정 (~/.zshrc)"
MARKER="# Java 21 (Homebrew openjdk@21) for Spring Boot"
if grep -qF "$MARKER" "$HOME/.zshrc" 2>/dev/null; then
  echo "이미 설정되어 있습니다."
else
  cat >> "$HOME/.zshrc" <<EOF

$MARKER
export JAVA_HOME=$JDK_HOME
export PATH="\$JAVA_HOME/bin:\$PATH"
EOF
  echo "추가했습니다. 새 터미널부터 적용됩니다."
fi

# ---------------------------------------------------------------
# 4. IntelliJ IDEA 에 JDK 등록
#    IntelliJ 설정 폴더의 options/jdk.table.xml 에 JDK 정보를 씁니다.
#    - IntelliJ 가 켜져 있으면 꺼질 때 덮어쓰므로 건너뜁니다.
#    - 이미 jdk.table.xml 이 있으면(다른 JDK 가 등록됨) 건드리지 않습니다.
# ---------------------------------------------------------------
say "4/4 IntelliJ 에 JDK 21 등록"
IDEA_CONFIG="$(ls -d "$HOME/Library/Application Support/JetBrains"/IntelliJIdea* "$HOME/Library/Application Support/JetBrains"/IdeaIC* 2>/dev/null | sort -V | tail -1 || true)"

JDK_TABLE="$IDEA_CONFIG/options/jdk.table.xml"

if [[ -z "$IDEA_CONFIG" ]]; then
  warn "IntelliJ 설정 폴더를 찾지 못했습니다. IntelliJ 를 한 번 실행한 뒤 다시 시도하세요."
elif [[ -f "$JDK_TABLE" ]] && grep -qF "$JDK_HOME" "$JDK_TABLE"; then
  echo "이미 등록되어 있습니다."
elif [[ -f "$JDK_TABLE" ]]; then
  warn "다른 JDK 가 이미 등록되어 있어서 자동 등록을 건너뜁니다."
  warn "IntelliJ → File → Project Structure → SDKs → + → JDK 추가 → 아래 경로 선택"
  warn "  $JDK_HOME"
elif pgrep -f "IntelliJ IDEA" >/dev/null 2>&1; then
  warn "IntelliJ 가 실행 중입니다. 완전히 종료(⌘Q)한 뒤 이 스크립트를 다시 실행하세요."
else
  mkdir -p "$IDEA_CONFIG/options"
  VERSION_LINE="$("$JDK_HOME/bin/java" -version 2>&1 | head -1 | sed 's/"/\&quot;/g')"
  MODULE_ROOTS="$("$JDK_HOME/bin/java" --list-modules | sed 's/@.*//' | while read -r m; do
    echo "              <root url=\"jrt://$JDK_HOME!/$m\" type=\"simple\" />"
  done)"

  cat > "$JDK_TABLE" <<EOF
<application>
  <component name="ProjectJdkTable">
    <jdk version="2">
      <name value="21" />
      <type value="JavaSDK" />
      <version value="$VERSION_LINE" />
      <homePath value="$JDK_HOME" />
      <roots>
        <annotationsPath>
          <root type="composite">
            <root url="jar://\$APPLICATION_HOME_DIR\$/plugins/java/lib/resources/jdkAnnotations.jar!/" type="simple" />
          </root>
        </annotationsPath>
        <classPath>
          <root type="composite">
$MODULE_ROOTS
          </root>
        </classPath>
        <javadocPath>
          <root type="composite" />
        </javadocPath>
        <sourcePath>
          <root type="composite">
            <root url="jar://$JDK_HOME/lib/src.zip!/java.base" type="simple" />
          </root>
        </sourcePath>
      </roots>
      <additional />
    </jdk>
  </component>
</application>
EOF
  echo "등록했습니다: $JDK_TABLE"
fi

say "설치 완료!"
echo "새 터미널을 열고 'java -version', 'spring --version' 으로 확인하세요."
