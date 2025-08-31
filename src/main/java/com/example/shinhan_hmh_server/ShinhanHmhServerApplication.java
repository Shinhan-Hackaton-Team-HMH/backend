package com.example.shinhan_hmh_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ShinhanHmhServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShinhanHmhServerApplication.class, args);
	}

}
