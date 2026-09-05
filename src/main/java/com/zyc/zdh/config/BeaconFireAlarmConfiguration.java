package com.zyc.zdh.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeaconFireAlarmConfiguration {

    @Value("${beacon.fire.sms.template}")
    private String template;
    @Value("${beacon.fire.sms.sign}")
    private String sign;

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }
}