package com.example.demo.lesson11;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.demo.lesson13.FileStorage;
import com.example.demo.lesson13.S3FileStorage;

/**
 * 프로필 aws 를 켜면 LocalFileStorage 대신 S3FileStorage 가 들어오는지 확인해요. (12강 · 13강 · AWS 11장)
 * 진짜 S3 에 접속하지는 않아요. (파일을 올릴 때 처음으로 접속해요)
 */
@SpringBootTest(properties = {"library.s3.bucket=test-bucket", "library.s3.region=ap-northeast-2"})
@ActiveProfiles("aws")
class AwsProfileTest {

	@Autowired
	FileStorage fileStorage;

	@Test
	void s3StorageIsUsed() {
		assertThat(fileStorage).isInstanceOf(S3FileStorage.class);
	}
}
