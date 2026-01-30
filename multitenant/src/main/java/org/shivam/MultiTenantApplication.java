package org.shivam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
@EnableJpaAuditing
public class MultiTenantApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiTenantApplication.class, args);

//        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//        String plainPassword1 = "pass1";
//        String encodedPassword1 = passwordEncoder.encode(plainPassword1);
//
//        String plainPassword2 = "pass2";
//        String encodedPassword2 = passwordEncoder.encode(plainPassword2);
//
//        String plainPassword3 = "pass3";
//        String encodedPassword3 = passwordEncoder.encode(plainPassword3);
//
//        System.out.println("Plain Password1: " + plainPassword1);
//        System.out.println("Encoded Password (bcrypt)1: " + encodedPassword1);
//
//        System.out.println("Plain Password2: " + plainPassword2);
//        System.out.println("Encoded Password (bcrypt)2: " + encodedPassword2);
//
//        System.out.println("Plain Password3: " + plainPassword3);
//        System.out.println("Encoded Password (bcrypt)3: " + encodedPassword3);
    }

}
