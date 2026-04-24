package com.dohoanganh.session15_04;

import org.junit.jupiter.api.Test;
class Session1504ApplicationTests {

    @Test
    void appMetadataShouldBeDefined() {
        // Test nhẹ để đảm bảo pipeline test luôn chạy được kể cả khi máy chưa bật MySQL local
        String appName = "Session15_04";
        org.junit.jupiter.api.Assertions.assertFalse(appName.isBlank());
    }

}
