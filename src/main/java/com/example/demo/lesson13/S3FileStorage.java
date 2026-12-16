package com.example.demo.lesson13;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/*
 * ===== AWS 배포 11장: S3 에 저장 =====
 *
 * --spring.profiles.active=prod,aws 로 켜면 LocalFileStorage 대신 이게 들어가요.
 * Controller 코드는 한 줄도 안 바뀌어요! (인터페이스의 힘)
 *
 * 🔑 접근 키(Access Key)를 코드나 설정 파일에 쓰지 않아요.
 *   S3Client 는 "기본 자격 증명 체인" 으로 키를 스스로 찾아요:
 *     환경변수 → ~/.aws/credentials → ... → EC2 에 붙인 IAM 역할(Role) ⭐
 *   EC2 에 역할만 붙여 두면 키 없이 동작해요.
 */
@Component
@Profile("aws")
public class S3FileStorage implements FileStorage {

	private final S3Client s3;
	private final String bucket;

	public S3FileStorage(@Value("${library.s3.bucket}") String bucket,
			@Value("${library.s3.region}") String region) {
		this.bucket = bucket;
		this.s3 = S3Client.builder().region(Region.of(region)).build();
	}

	@Override
	public String save(MultipartFile file) {
		String key = FileKeys.newKey(file.getOriginalFilename());
		PutObjectRequest request = PutObjectRequest.builder()
				.bucket(bucket)
				.key("covers/" + key)
				.contentType(file.getContentType())
				.build();
		try (InputStream in = file.getInputStream()) {
			s3.putObject(request, RequestBody.fromInputStream(in, file.getSize()));
			return key;
		} catch (IOException e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "파일을 저장하지 못했어요", e);
		}
	}

	@Override
	public Resource load(String key) {
		FileKeys.check(key);
		GetObjectRequest request = GetObjectRequest.builder().bucket(bucket).key("covers/" + key).build();
		try {
			return new ByteArrayResource(s3.getObjectAsBytes(request).asByteArray());
		} catch (NoSuchKeyException e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "파일이 없어요");
		}
	}
}
