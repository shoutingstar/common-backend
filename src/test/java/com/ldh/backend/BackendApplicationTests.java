package com.ldh.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** PostgreSQL 없이도 돌도록 인메모리 H2 프로파일로 컨텍스트를 올린다. */
@SpringBootTest
@ActiveProfiles("h2")
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
