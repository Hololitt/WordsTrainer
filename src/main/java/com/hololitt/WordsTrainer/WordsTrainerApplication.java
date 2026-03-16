package com.hololitt.WordsTrainer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.SpringVersion;

@SpringBootApplication
@ComponentScan("com.hololitt.WordsTrainer")
@EnableCaching
public class WordsTrainerApplication {

	public static void main(String[] args) {
		System.out.println("java version: " + System.getProperty("java.version"));
        System.out.println("Spring version: " + SpringVersion.getVersion());
		SpringApplication.run(WordsTrainerApplication.class, args);

	}
}
