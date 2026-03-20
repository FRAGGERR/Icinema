package com.icinema;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class HashGen {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println("akshay_HASH=" + encoder.encode("pass123"));
        System.out.println("kalyani_HASH=" + encoder.encode("pass123"));
    }
}
