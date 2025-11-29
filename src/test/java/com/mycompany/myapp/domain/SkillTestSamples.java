package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SkillTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Skill getSkillSample1() {
        return new Skill().id(1L).title("title1").description("description1").icon("icon1").color("color1");
    }

    public static Skill getSkillSample2() {
        return new Skill().id(2L).title("title2").description("description2").icon("icon2").color("color2");
    }

    public static Skill getSkillRandomSampleGenerator() {
        return new Skill()
            .id(longCount.incrementAndGet())
            .title(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString())
            .icon(UUID.randomUUID().toString())
            .color(UUID.randomUUID().toString());
    }
}
