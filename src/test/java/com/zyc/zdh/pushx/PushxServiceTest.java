package com.zyc.zdh.pushx;

import com.google.common.collect.Lists;
import com.zyc.zdh.ZdhApplication;
import com.zyc.zdh.api.auth.PermissionApi;
import com.zyc.zdh.pushx.entity.PushxSendResponse;
import com.zyc.zdh.pushx.impl.PushxServiceImpl;
import com.zyc.zdh.util.JsonUtil;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.jupiter.api.Assertions.*;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ZdhApplication.class})
@ActiveProfiles(profiles = {"dev"})
class PushxServiceTest {

    @Autowired
    PushxService pushxService;
    @Test
    void send() {
        PushxSendResponse send = pushxService.send(Lists.newArrayList("sms"), "beacon_fire_alarm", "13700000000", "phone", null);
        System.out.println(JsonUtil.formatJsonString(send));
    }
}