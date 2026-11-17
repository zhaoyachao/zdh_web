package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ConversationMapper;
import com.zyc.zdh.dao.primary.ConversationMessageMapper;
import com.zyc.zdh.dao.primary.KnowledgeBaseMapper;
import com.zyc.zdh.dao.primary.KnowledgeFileMapper;
import com.zyc.zdh.entity.ConversationInfo;
import com.zyc.zdh.entity.ConversationMessageInfo;
import com.zyc.zdh.entity.FileStorageInfo;
import com.zyc.zdh.entity.KnowledgeBaseInfo;
import com.zyc.zdh.entity.KnowledgeFileInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.RagResponse;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxKnowledgeService;
import com.zyc.zdh.pushx.entity.PushxBaseResponse;
import com.zyc.zdh.service.CloudConsoleService;
import com.zyc.zdh.service.FileStorageFactory;
import com.zyc.zdh.service.FileStorageService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.HttpUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 云控制台业务服务实现
 */
@Service
public class CloudConsoleServiceImpl implements CloudConsoleService {

    @Autowired
    private KnowledgeBaseMapper knowledgeBaseMapper;
    @Autowired
    private KnowledgeFileMapper knowledgeFileMapper;
    @Autowired
    private ConversationMapper conversationMapper;
    @Autowired
    private ConversationMessageMapper conversationMessageMapper;
    @Autowired
    private PushxKnowledgeService pushxKnowledgeService;
    @Autowired
    private FileStorageFactory fileStorageFactory;

    @Override
    public RagResponse.RagData question(UserContext ctx, String question, String kb_id) throws Exception {
        // 选择知识库时, 用该知识库名称作为RAG检索集合(与pushx同步知识库时的集合规则一致)
        String collection = "rag_zdh";
        if (StringUtils.isNotBlank(kb_id)) {
            KnowledgeBaseInfo kb = getMyKb(ctx, kb_id);
            if (kb != null) {
                collection = kb_id;
            } else {
                // 知识库不存在或非当前用户所有, 回退默认集合
                LogUtil.warn(this.getClass(), "知识库不存在或无权限, kb_id=" + kb_id + ", 回退默认集合");
            }
        }

        Map<String, Object> params = new HashMap<>();
        params.put("query", question);
        params.put("collection", collection);
        params.put("user_id", ctx.getProductCode() + "_" + ctx.getOwner());
        params.put("top_k", 5);


        String ask = HttpUtil.builder()
                .retryCount(0)
                .socketTimeout(1000*60)
                .connectionTimeout(1000*60)
                .connectionRequestTimeout(1000*60)
                .postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_RAG_URL), JsonUtil.formatJsonString(params));

        return JsonUtil.toJavaBean(ask, RagResponse.class).getData();
    }

    @Override
    public ReturnInfo<String> addKb(UserContext ctx, String kb_name, String description) throws Exception {
        if (StringUtils.isBlank(kb_name)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "知识库名称不能为空", null);
        }
        KnowledgeBaseInfo kb = new KnowledgeBaseInfo();
        kb.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        kb.setKb_name(kb_name);
        kb.setDescription(description);
        kb.setOwner(ctx.getOwner());
        kb.setIs_delete(Const.NOT_DELETE);
        kb.setCreate_time(new Timestamp(System.currentTimeMillis()));
        kb.setUpdate_time(kb.getCreate_time());
        knowledgeBaseMapper.insertSelective(kb);
        return ReturnInfo.buildSuccess(kb.getId());
    }

    @Override
    public ReturnInfo<List<KnowledgeBaseInfo>> listKb(UserContext ctx) throws Exception {
        Example example = new Example(KnowledgeBaseInfo.class);
        example.createCriteria().andEqualTo("owner", ctx.getOwner())
                .andEqualTo("is_delete", Const.NOT_DELETE);
        example.setOrderByClause("create_time desc");
        return ReturnInfo.buildSuccess(knowledgeBaseMapper.selectByExample(example));
    }

    @Override
    public ReturnInfo<String> deleteKb(UserContext ctx, String id) throws Exception {
        KnowledgeBaseInfo kb = getMyKb(ctx, id);
        if (kb == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "知识库不存在", null);
        }
        Timestamp now = new Timestamp(System.currentTimeMillis());
        kb.setIs_delete(Const.DELETE);
        kb.setUpdate_time(now);
        knowledgeBaseMapper.updateByPrimaryKeySelective(kb);

        // 知识库删除后文件绑定关系一并软删
        KnowledgeFileInfo cond = new KnowledgeFileInfo();
        cond.setKb_id(id);
        List<KnowledgeFileInfo> files = knowledgeFileMapper.select(cond);
        for (KnowledgeFileInfo file : files) {
            file.setIs_delete(Const.DELETE);
            file.setUpdate_time(now);
            knowledgeFileMapper.updateByPrimaryKeySelective(file);
        }
        return ReturnInfo.buildSuccess("200");
    }

    @Override
    public ReturnInfo<String> addKbFile(UserContext ctx, String kb_id, String file_name, String file_token,
                                        Long file_size, String content_type) throws Exception {
        if (getMyKb(ctx, kb_id) == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "知识库不存在", null);
        }
        if (StringUtils.isBlank(file_token)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "file_token不能为空", null);
        }
        KnowledgeFileInfo file = new KnowledgeFileInfo();
        file.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        file.setKb_id(kb_id);
        file.setFile_name(file_name);
        file.setFile_token(file_token);
        file.setFile_size(file_size);
        file.setContent_type(content_type);
        file.setSync_status("0");
        file.setOwner(ctx.getOwner());
        file.setIs_delete(Const.NOT_DELETE);
        file.setCreate_time(new Timestamp(System.currentTimeMillis()));
        file.setUpdate_time(file.getCreate_time());
        knowledgeFileMapper.insertSelective(file);
        return ReturnInfo.buildSuccess(file.getId());
    }

    @Override
    public ReturnInfo<List<KnowledgeFileInfo>> listKbFile(UserContext ctx, String kb_id) throws Exception {
        Example example = new Example(KnowledgeFileInfo.class);
        example.createCriteria().andEqualTo("kb_id", kb_id)
                .andEqualTo("owner", ctx.getOwner())
                .andEqualTo("is_delete", Const.NOT_DELETE);
        example.setOrderByClause("create_time desc");
        return ReturnInfo.buildSuccess(knowledgeFileMapper.selectByExample(example));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<String> deleteKbFile(UserContext ctx, String id) throws Exception {
        KnowledgeFileInfo file = getMyFile(ctx, id);
        if (file == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文件不存在", null);
        }
        file.setIs_delete(Const.DELETE);
        file.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        knowledgeFileMapper.updateByPrimaryKeySelective(file);
        pushxKnowledgeService.deleteKnowledgeFile(file.getKb_id(), file.getFile_name());
        return ReturnInfo.buildSuccess("200");
    }

    @Override
    public ReturnInfo<String> syncKbFile(UserContext ctx, String id) throws Exception {
        KnowledgeFileInfo file = getMyFile(ctx, id);
        if (file == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文件不存在", null);
        }
        KnowledgeBaseInfo kb = getMyKb(ctx, file.getKb_id());
        if (kb == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "知识库不存在", null);
        }

        // 从通用文件存储取文件访问URL, pushx中台通过该URL回源下载文件内容
        FileStorageService fileStorageService = fileStorageFactory.getByType(
                ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE, FileStorageService.STORAGE_TYPE_LOCAL));
        FileStorageInfo storageInfo = fileStorageService.getByToken(file.getFile_token());
        String fileUrl = storageInfo != null && StringUtils.isNotBlank(storageInfo.getUrl())
                ? storageInfo.getUrl() : file.getFile_token();

        PushxBaseResponse response = pushxKnowledgeService.uploadKnowledgeFile(
                kb.getId(), file.getFile_name(), fileUrl, file.getFile_token());

        Timestamp now = new Timestamp(System.currentTimeMillis());
        file.setUpdate_time(now);
        if (response != null && response.isSuccess()) {
            file.setSync_status("1");
            file.setSync_msg("同步成功");
        } else {
            file.setSync_status("2");
            file.setSync_msg(response != null ? response.getMsg() : "pushx调用失败");
        }
        knowledgeFileMapper.updateByPrimaryKeySelective(file);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),
                "1".equals(file.getSync_status()) ? "同步成功" : "同步失败:" + file.getSync_msg(), file.getSync_status());
    }

    @Override
    public ReturnInfo<String> addConversation(UserContext ctx, String title) throws Exception {
        ConversationInfo conv = new ConversationInfo();
        conv.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        conv.setTitle(StringUtils.isBlank(title) ? "新对话" : title);
        conv.setOwner(ctx.getOwner());
        conv.setIs_delete(Const.NOT_DELETE);
        conv.setCreate_time(new Timestamp(System.currentTimeMillis()));
        conv.setUpdate_time(conv.getCreate_time());
        conversationMapper.insertSelective(conv);
        return ReturnInfo.buildSuccess(conv.getId());
    }

    @Override
    public ReturnInfo<List<ConversationInfo>> listConversations(UserContext ctx) throws Exception {
        Example example = new Example(ConversationInfo.class);
        example.createCriteria().andEqualTo("owner", ctx.getOwner())
                .andEqualTo("is_delete", Const.NOT_DELETE);
        example.setOrderByClause("update_time desc");
        return ReturnInfo.buildSuccess(conversationMapper.selectByExample(example));
    }

    @Override
    public ReturnInfo<String> deleteConversation(UserContext ctx, String id) throws Exception {
        ConversationInfo conv = getMyConv(ctx, id);
        if (conv == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "对话不存在", null);
        }
        Timestamp now = new Timestamp(System.currentTimeMillis());
        conv.setIs_delete(Const.DELETE);
        conv.setUpdate_time(now);
        conversationMapper.updateByPrimaryKeySelective(conv);
        softDeleteMessages(id, now);
        return ReturnInfo.buildSuccess("200");
    }

    @Override
    public ReturnInfo<String> clearConversation(UserContext ctx, String id) throws Exception {
        ConversationInfo conv = getMyConv(ctx, id);
        if (conv == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "对话不存在", null);
        }
        Timestamp now = new Timestamp(System.currentTimeMillis());
        softDeleteMessages(id, now);
        conv.setUpdate_time(now);
        conversationMapper.updateByPrimaryKeySelective(conv);
        return ReturnInfo.buildSuccess("200");
    }

    @Override
    public ReturnInfo<String> addConversationMessage(UserContext ctx, String conv_id, String role, String content) throws Exception {
        if (getMyConv(ctx, conv_id) == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "对话不存在", null);
        }
        if (!"user".equals(role) && !"assistant".equals(role)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "role不合法", null);
        }
        if (StringUtils.isBlank(content)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "content不能为空", null);
        }
        ConversationMessageInfo msg = new ConversationMessageInfo();
        msg.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        msg.setConv_id(conv_id);
        msg.setRole(role);
        msg.setContent(content);
        msg.setOwner(ctx.getOwner());
        msg.setIs_delete(Const.NOT_DELETE);
        msg.setCreate_time(new Timestamp(System.currentTimeMillis()));
        msg.setUpdate_time(msg.getCreate_time());
        conversationMessageMapper.insertSelective(msg);

        // 刷新对话更新时间, 用于列表排序
        ConversationInfo conv = new ConversationInfo();
        conv.setId(conv_id);
        conv.setUpdate_time(msg.getCreate_time());
        conversationMapper.updateByPrimaryKeySelective(conv);
        return ReturnInfo.buildSuccess(msg.getId());
    }

    @Override
    public ReturnInfo<List<ConversationMessageInfo>> listConversationMessages(UserContext ctx, String conv_id) throws Exception {
        if (getMyConv(ctx, conv_id) == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "对话不存在", null);
        }
        Example example = new Example(ConversationMessageInfo.class);
        example.createCriteria().andEqualTo("conv_id", conv_id)
                .andEqualTo("owner", ctx.getOwner())
                .andEqualTo("is_delete", Const.NOT_DELETE);
        example.setOrderByClause("create_time asc");
        return ReturnInfo.buildSuccess(conversationMessageMapper.selectByExample(example));
    }

    /**
     * 软删除对话下的全部消息
     */
    private void softDeleteMessages(String convId, Timestamp now) throws Exception {
        ConversationMessageInfo cond = new ConversationMessageInfo();
        cond.setConv_id(convId);
        List<ConversationMessageInfo> msgs = conversationMessageMapper.select(cond);
        for (ConversationMessageInfo msg : msgs) {
            msg.setIs_delete(Const.DELETE);
            msg.setUpdate_time(now);
            conversationMessageMapper.updateByPrimaryKeySelective(msg);
        }
    }

    /**
     * 查询当前用户名下的对话(越权防护)
     */
    private ConversationInfo getMyConv(UserContext ctx, String id) throws Exception {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        ConversationInfo cond = new ConversationInfo();
        cond.setId(id);
        cond.setOwner(ctx.getOwner());
        ConversationInfo conv = conversationMapper.selectOne(cond);
        return conv != null && Const.NOT_DELETE.equals(conv.getIs_delete()) ? conv : null;
    }

    /**
     * 查询当前用户名下的知识库(越权防护)
     */
    private KnowledgeBaseInfo getMyKb(UserContext ctx, String id) throws Exception {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        KnowledgeBaseInfo cond = new KnowledgeBaseInfo();
        cond.setId(id);
        cond.setOwner(ctx.getOwner());
        KnowledgeBaseInfo kb = knowledgeBaseMapper.selectOne(cond);
        return kb != null && Const.NOT_DELETE.equals(kb.getIs_delete()) ? kb : null;
    }

    /**
     * 查询当前用户名下的知识库文件(越权防护)
     */
    private KnowledgeFileInfo getMyFile(UserContext ctx, String id) throws Exception {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        KnowledgeFileInfo cond = new KnowledgeFileInfo();
        cond.setId(id);
        cond.setOwner(ctx.getOwner());
        KnowledgeFileInfo file = knowledgeFileMapper.selectOne(cond);
        return file != null && Const.NOT_DELETE.equals(file.getIs_delete()) ? file : null;
    }
}
