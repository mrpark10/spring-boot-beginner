package com.example.demo.lesson12;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/*
 * @Configuration : "설정을 담당하는 클래스" 스티커
 * @EnableConfigurationProperties : LibraryProperties 를 빈으로 등록해서 어디서든 주입받게 해 줘요
 */
@Configuration
@EnableConfigurationProperties(LibraryProperties.class)
public class LibraryConfig {
}
