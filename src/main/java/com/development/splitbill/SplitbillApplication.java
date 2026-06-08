package com.development.splitbill;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SplitbillApplication {

	public static void main(String[] args) {
        DotenvLoader.loadEnv();
		SpringApplication.run(SplitbillApplication.class, args);
	}

}
