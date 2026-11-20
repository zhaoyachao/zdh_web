package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ServerTaskInstanceMappeer;
import com.zyc.zdh.dao.primary.ServerTaskMappeer;
import com.zyc.zdh.dao.primary.ZdhHaInfoMapper;
import com.zyc.zdh.entity.ServerTaskInfo;
import com.zyc.zdh.entity.ServerTaskInstance;
import com.zyc.zdh.entity.ZdhHaInfo;
import com.zyc.zdh.job.SetUpJob;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.NodeService;
import com.zyc.zdh.util.DateUtil;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.MapStructMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

/**
 * 升级扩容server业务服务实现
 */
@Deprecated
@Service
public class NodeServiceImpl implements NodeService {

    @Autowired
    private ZdhHaInfoMapper zdhHaInfoMapper;
    @Autowired
    private ServerTaskMappeer serverTaskMappeer;
    @Autowired
    private ServerTaskInstanceMappeer serverTaskInstanceMappeer;

    @Override
    public List<ServerTaskInfo> serverList(String id, String context) {
        if(!StringUtils.isEmpty(context)){
            context = getLikeCondition(context);
        }
        List<ServerTaskInfo> serverTaskInfos = serverTaskMappeer.selectServer(id,context);

        return serverTaskInfos;
    }

    @Override
    public List<ZdhHaInfo> onlineList(String online, String context) {
        if(!StringUtils.isEmpty(context)){
            context = getLikeCondition(context);
        }
        List<ZdhHaInfo> zdhHaInfos = zdhHaInfoMapper.selectServer(online,context);

        return zdhHaInfos;
    }

    @Override
    public void onlineUpdate(String id, String online) throws Exception {
        zdhHaInfoMapper.updateOnline(online,id);
    }

    @Override
    public void add(UserContext ctx, ServerTaskInfo serverTaskInfo) throws Exception {
        serverTaskInfo.setOwner(ctx.getOwner());
        serverTaskInfo.setCreate_time(new Date());
        serverTaskInfo.setUpdate_time(new Date());
        serverTaskMappeer.insertSelective(serverTaskInfo);
    }

    @Override
    public void update(UserContext ctx, ServerTaskInfo serverTaskInfo) throws Exception {
        serverTaskInfo.setOwner(ctx.getOwner());
        serverTaskInfo.setCreate_time(new Date());
        serverTaskInfo.setUpdate_time(new Date());
        serverTaskMappeer.updateByPrimaryKeySelective(serverTaskInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ServerTaskInstance setup(String id, String build_branch) throws Exception {

        //第一步：登陆构建服务器
        //第二步：拉取git
        //第三步：执行构建命令
        //第四步：scp 远程服务器
        ServerTaskInfo serverTaskInfo=serverTaskMappeer.selectByPrimaryKey(id);
        ServerTaskInstance sti=new ServerTaskInstance();
        String id2=SnowflakeIdWorker.getInstance().nextId()+"";
        try {
            //BeanUtils.copyProperties(sti, serverTaskInfo);
            sti = MapStructMapper.INSTANCE.serverTaskInfoToServerTaskInstance(serverTaskInfo);
            sti.setVersion_type("branch");
            sti.setVersion(DateUtil.formatNodash(new Date()));
            sti.setId(id2);
            sti.setTemplete_id(serverTaskInfo.getId().toString());
            sti.setStatus("0");
            sti.setCreate_time(new Timestamp(System.currentTimeMillis()));
            sti.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            if(StringUtils.isEmpty(sti.getBuild_branch())){
                sti.setBuild_branch("master");
            }
            if(!StringUtils.isEmpty(build_branch)){
                sti.setBuild_branch(build_branch);
            }

            serverTaskInstanceMappeer.insertSelective(sti);

            new Thread(new Runnable() {
                @Override
                public void run() {
                    ServerTaskInstance sti2=serverTaskInstanceMappeer.selectByPrimaryKey(id2);
                    SetUpJob.run(sti2);
                }
            }).start();

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            throw e;
        }

        return sti;
    }

    @Override
    public List<ServerTaskInstance> buildLog(String templete_id) {
        List<ServerTaskInstance> serverTaskInstances = serverTaskInstanceMappeer.selectByTempleteId(templete_id);

        return serverTaskInstances;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteLogs(String[] ids) throws Exception {
        serverTaskInstanceMappeer.deleteById(ids);
    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
