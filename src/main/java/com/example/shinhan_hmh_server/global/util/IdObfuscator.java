package com.example.shinhan_hmh_server.global.util;

import org.hashids.Hashids;
import org.springframework.stereotype.Component;

@Component
public class IdObfuscator {
    private final Hashids hashids;

    public IdObfuscator() {
        this.hashids = new Hashids("hmh_hash_salt_value", 10);
    }

    public String encode(long id) {
        return hashids.encode(id);
    }

    public long decode(String value) {
        long[] r = hashids.decode(value);
        if (r.length == 0) throw new IllegalArgumentException("Invalid id");
        return r[0];
    }
}
