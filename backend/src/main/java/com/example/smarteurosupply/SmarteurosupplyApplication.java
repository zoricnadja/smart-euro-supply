package com.example.smarteurosupply;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
@EnableCaching
public class SmarteurosupplyApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmarteurosupplyApplication.class, args);
	}

}
