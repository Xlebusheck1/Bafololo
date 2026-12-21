package com.example.bafololo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.data.redis.database=1")
class BafololoApplicationTests {

	@Test
	void contextLoads() {
	}

}
