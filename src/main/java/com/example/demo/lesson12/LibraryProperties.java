package com.example.demo.lesson12;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * ===== 12강: 설정값을 객체로 받기 =====
 *
 * application.properties 의
 *   library.loan-days=14
 *   library.max-loans-per-member=3
 *   library.welcome-message=...
 *   library.upload-dir=uploads
 * 가 이 record 에 쏙 들어와요. (loan-days → loanDays 처럼 이름을 알아서 맞춰 줌)
 *
 * 숫자를 코드에 박아 두면(LOAN_DAYS = 14) 바꿀 때마다 다시 빌드해야 하지만,
 * 설정으로 빼 두면 서버를 켤 때 바꿀 수 있어요:
 *   java -jar app.jar --library.loan-days=7
 *   LIBRARY_LOAN_DAYS=7 java -jar app.jar        (환경변수도 OK)
 */
@ConfigurationProperties(prefix = "library")
public record LibraryProperties(int loanDays, int maxLoansPerMember, String welcomeMessage, String uploadDir) {
}
