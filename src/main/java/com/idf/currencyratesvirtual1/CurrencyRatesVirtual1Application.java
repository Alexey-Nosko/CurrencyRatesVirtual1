package com.idf.currencyratesvirtual1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class CurrencyRatesVirtual1Application {

    public static void main(String[] args) {
        SpringApplication.run(CurrencyRatesVirtual1Application.class, args);
    }

}
