package com.tdf.devutils.controller;

import com.tdf.devutils.service.UUIDService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController(value = "/api/v1/uuid")
@RequestMapping("/api/v1/uuid")
@AllArgsConstructor
public class UUIDController {

    private final UUIDService uuidService;

    @GetMapping
    public String getUUID(){
        return uuidService.generateUUID();
    }

    @GetMapping("/bulk")
    public String getUUID(
            @RequestParam(value = "count", defaultValue = "100") int count,
            @RequestParam(value = "strategy", defaultValue = "s") char strategy){
        if (strategy!='s' && strategy!='p') throw new RuntimeException("Invalid strategy: " + strategy);
        switch (strategy){
            case 's': return uuidService.randomBulkSequentialStream(count).toString();
            case 'p': return uuidService.randomBulkParallelStream(count).toString();
        }
        return null;
    }

}
