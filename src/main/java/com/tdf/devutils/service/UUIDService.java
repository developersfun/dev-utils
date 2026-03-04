package com.tdf.devutils.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.stream.Stream;

@Component
public class UUIDService {

    private static final SecureRandom random = new SecureRandom();

    public String generateUUID() {

        byte[] randomBytes = new byte[16];
        random.nextBytes(randomBytes);

        randomBytes[6] &= 0x0f;  // Clear the 4-bit version
        randomBytes[6] |= 0x40; // Set the 4-bit version to 0100 (version 4)\

        // 3. Set Variant (10xxxxxx for the 9th byte)
        randomBytes[8] &= 0x3f; // Clear the top two bits
        randomBytes[8] |= 0x80; // Set to 10 binary

        StringBuilder stringBuilder = new StringBuilder(36);

        int i=0;

        for (byte b : randomBytes){

            stringBuilder.append(String.format("%02x", b));

            if (i == 3 || i == 5 || i == 7 || i == 9) {
                stringBuilder.append("-");
            }

            i++;
        }

        return stringBuilder.toString();
    }

    public String random100sStream() {

        byte[] randomBytes = new byte[16];
        random.nextBytes(randomBytes);

        randomBytes[6] &= 0x0f;  // Clear the 4-bit version
        randomBytes[6] |= 0x40; // Set the 4-bit version to 0100 (version 4)\

        // 3. Set Variant (10xxxxxx for the 9th byte)
        randomBytes[8] &= 0x3f; // Clear the top two bits
        randomBytes[8] |= 0x80; // Set to 10 binary

        StringBuilder stringBuilder = new StringBuilder(36);

        int i=0;

        for (byte b : randomBytes){

            stringBuilder.append(String.format("%02x", b));

            if (i == 3 || i == 5 || i == 7 || i == 9) {
                stringBuilder.append("-");
            }

            i++;
        }

        return stringBuilder.toString();
    }

    // Sequential version: generates 100 UUIDs one at a time
    public java.util.List<String> random100sSequentialStream(int count) {
        System.out.println(count + " Sequential Start: " + Instant.now());

        var uuids = Stream.generate(() -> generateUUID())
                .limit(count)
                .collect(java.util.stream.Collectors.toList());

        System.out.println(count + " Sequential End: " + Instant.now());
        return uuids;
    }

    // Parallel version: generates 100 UUIDs in parallel threads
    public java.util.List<String> random100sParallelStream(int count) {
        System.out.println(count + " Parallel Start: " + Instant.now());

        var uuids = Stream.generate(() -> generateUUID())
                .limit(count)
                .parallel()
                .collect(java.util.stream.Collectors.toList());

        System.out.println(count + " Parallel End: " + Instant.now());
        return uuids;
    }


}
