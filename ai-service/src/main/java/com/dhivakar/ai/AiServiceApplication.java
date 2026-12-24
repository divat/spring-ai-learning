package com.dhivakar.ai;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AiServiceApplication {

	public static void main(String[] args) {

		 TimeZone.setDefault(
                TimeZone.getTimeZone("Asia/Kolkata")
        );

		 System.out.println("Timezone :: " +
			java.util.TimeZone.getDefault().getID()
		);

		SpringApplication.run(AiServiceApplication.class, args);
	}

}
