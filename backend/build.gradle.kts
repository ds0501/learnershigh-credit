plugins {
	java
	id("org.springframework.boot") version "4.1.2"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.learnershigh"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-flyway")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.flywaydb:flyway-mysql")
	// 세특 방향 추천(Claude API). 키는 환경변수 ANTHROPIC_API_KEY로만 읽는다
	implementation("com.anthropic:anthropic-java:3.3.0")
	// 성적 관리: 나이스 성적표 PDF 텍스트 추출
	implementation("org.apache.pdfbox:pdfbox:3.0.3")
	// 성적 관리: 성적표 이미지(JPEG·PNG) OCR 텍스트 추출은 시스템 tesseract 실행 파일을 직접 호출한다(ProcessBuilder).
	// Tess4J(JNA 바인딩)는 이 머신의 tesseract 5.5.5 Apple Silicon bottle과 조합에서 이미지를 깨뜨려 읽는 문제가 있어 쓰지 않는다(PROGRESS.md 참고)
	runtimeOnly("com.mysql:mysql-connector-j")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
