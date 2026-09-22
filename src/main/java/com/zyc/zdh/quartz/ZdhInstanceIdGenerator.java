package com.zyc.zdh.quartz;

import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.quartz.SchedulerException;
import org.quartz.simpl.SimpleInstanceIdGenerator;
import org.quartz.spi.InstanceIdGenerator;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.util.PropertyPlaceholderHelper;

import java.io.IOException;
import java.util.Properties;

public class ZdhInstanceIdGenerator implements InstanceIdGenerator {
    @Override
    public String generateInstanceId() throws SchedulerException {
        try {
            String myid=null;
            String instancename=null;
            String run_mode = System.getenv("ZDH_RUN_MODE");

            if(StringUtils.isEmpty(run_mode)){
                return new SimpleInstanceIdGenerator().generateInstanceId();
            }

            Resource app = new ClassPathResource("application-"+run_mode+".properties");
            Properties props = PropertiesLoaderUtils.loadProperties(app);

            // 2. 构造环境：包含 JVM系统属性 + OS环境变量
            StandardEnvironment standardEnv = new StandardEnvironment();
            // standardEnv 内部已经包含：System.getProperties()、System.getenv()

            // 3. 占位符解析器，就是Spring处理${xxx:default}同一个实现
            PropertyPlaceholderHelper helper = new PropertyPlaceholderHelper("${", "}", ":", true);

            myid = standardEnv.resolvePlaceholders("${ZDH_MYID:1}");

            instancename = standardEnv.resolvePlaceholders("zdh.schedule.quartz.scheduler.instanceName");

            LogUtil.info(ZdhInstanceIdGenerator.class, "ZDH_MYID:"+myid);
            return instancename+"_"+myid;

        } catch (IOException e) {
            e.printStackTrace();
        }

        return new SimpleInstanceIdGenerator().generateInstanceId();
    }
}
