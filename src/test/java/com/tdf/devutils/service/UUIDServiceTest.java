package com.tdf.devutils.service;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;


class UUIDServiceTest {

    private static UUIDService service;

    @BeforeAll
    public static void setUp(){
        service = new UUIDService();
    }

    @Test
    public void generateUUID(){
        String uuid = service.generateUUID();
        System.out.println(uuid);
        assertNotNull(uuid);
    }


}