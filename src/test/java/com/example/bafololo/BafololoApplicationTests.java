package com.example.bafololo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"spring.data.redis.database=1", "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false", "app.kafka.outbox.enabled=false"})
class BafololoApplicationTests {

	@Test
	void contextLoads() {
	}

}
