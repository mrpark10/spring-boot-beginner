package com.example.demo.lesson13;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.lesson12.LibraryProperties;

/*
 * 내 컴퓨터 폴더에 저장 (기본)
 *
 * @Profile("!aws") : aws 프로필이 "아닐 때만" 이 빈을 만들어요.
 *   ⚠️ EC2 서버의 디스크에 저장하면 서버를 새로 만들 때 파일이 사라지고,
 *      서버가 2대면 파일이 한쪽에만 있어요. 그래서 운영에서는 S3 를 써요.
 */
@Component
@Profile("!aws")
public class LocalFileStorage implements FileStorage {

	private final Path root;

	public LocalFileStorage(LibraryProperties properties) {
		this.root = Path.of(properties.uploadDir()).toAbsolutePath().normalize();
	}

	@Override
	public String save(MultipartFile file) {
		String key = FileKeys.newKey(file.getOriginalFilename());
		try (InputStream in = file.getInputStream()) {
			Files.createDirectories(root);
			Files.copy(in, root.resolve(key), StandardCopyOption.REPLACE_EXISTING);
			return key;
		} catch (IOException e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "파일을 저장하지 못했어요", e);
		}
	}

	@Override
	public Resource load(String key) {
		FileKeys.check(key);
		Path path = root.resolve(key);
		if (!Files.exists(path)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "파일이 없어요");
		}
		return new FileSystemResource(path);
	}
}
