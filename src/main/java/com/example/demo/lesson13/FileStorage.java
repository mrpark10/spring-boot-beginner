package com.example.demo.lesson13;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/*
 * ===== 13강: 파일 저장소 "콘센트" =====
 *
 * 내 컴퓨터에서는 폴더(uploads/)에, AWS 에서는 S3 에 저장하고 싶어요.
 * Controller 는 "어디에" 저장되는지 몰라도 되게 인터페이스로 약속만 정해요. (6강 DI 복습!)
 *
 *   LocalFileStorage  — 프로필 aws 가 아닐 때 (기본)
 *   S3FileStorage     — 프로필 aws 일 때 (AWS 배포 11장)
 */
public interface FileStorage {

	/** 파일을 저장하고, 나중에 찾을 수 있는 이름(key)을 돌려줘요. 예) "3f2c...9a.png" */
	String save(MultipartFile file);

	/** 저장된 파일 꺼내기 */
	Resource load(String key);
}
