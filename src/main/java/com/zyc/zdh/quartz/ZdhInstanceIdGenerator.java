package com.zyc.zdh.quartz;

import com.zyc.zdh.util.LogUtil;
import org.quartz.SchedulerException;
import org.quartz.simpl.SimpleInstanceIdGenerator;
import org.quartz.spi.InstanceIdGenerator;
import org.springframework.core.env.StandardEnvironment;

import java.io.IOException;
import java.net.InetAddress;

public class ZdhInstanceIdGenerator implements InstanceIdGenerator {
    @Override
    public String generateInstanceId() throws SchedulerException {
        try {
            String myid=null;
            String instancename=null;

            // 2. 构造环境：包含 JVM系统属性 + OS环境变量
            StandardEnvironment standardEnv = new StandardEnvironment();
            // standardEnv 内部已经包含：System.getProperties()、System.getenv()

            myid = standardEnv.resolvePlaceholders("${ZDH_MYID:1}");

            instancename = InetAddress.getLocalHost().getHostName();

            LogUtil.info(ZdhInstanceIdGenerator.class, "ZDH_MYID:"+myid);
            return instancename+"_"+myid;

        } catch (IOException e) {
            e.printStackTrace();
        }

        return new SimpleInstanceIdGenerator().generateInstanceId();
    }
}
