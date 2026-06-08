package com.development.splitbill;

import io.github.cdimascio.dotenv.Dotenv;

public class DotenvLoader {
    public static void loadEnv(){
        Dotenv dotenv = Dotenv.configure()
                .directory("./splitbill")  // relative to working dir
                .ignoreIfMissing()
                .load();
        dotenv.entries().forEach(entry -> {
            System.setProperty(entry.getKey(), entry.getValue());
        });
    }
}
