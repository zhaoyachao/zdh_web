package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatCommentInfo;
import com.zyc.zdh.service.WechatCommentService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信评论服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatCommentService
 */
@Controller
public class WechatCommentController extends BaseController {

    @Autowired
    private WechatCommentService wechatCommentService;

    /**
     * 微信评论列表
     * @return
     */
    @RequestMapping(value = "/wechat_comment_index", method = RequestMethod.GET)
    public String wechat_comment_index() {
        return "push/wechat_comment_index";
    }

    /**
     * 获取微信评论列表
     * @param context
     * @param wechat_channel
     * @param article_id
     * @param limit
     * @param offset
     * @return
     */
    @SentinelResource(value = "wechat_comment_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_comment_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatCommentInfo>>> wechat_comment_list_by_page(String context, String wechat_channel,
                                                                                        String article_id, int limit, int offset) {
        try {
            PageResult<List<WechatCommentInfo>> pageResult = wechatCommentService.selectByParamsByPage(userContext(), context, wechat_channel, article_id, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信评论分页查询失败", e);
        }
    }

    /**
     * 添加微信评论回复
     * @param id
     * @param content
     * @return
     */
    @SentinelResource(value = "wechat_comment_reply_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_comment_reply_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_comment_reply_add(String id, String content) {
        try {
            return wechatCommentService.replyAdd(userContext(), id, content);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "回复失败", e.getMessage());
        }
    }

    /**
     * 删除微信评论回复
     * @param id
     * @return
     */
    @SentinelResource(value = "wechat_comment_reply_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_comment_reply_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_comment_reply_delete(String id) {
        try {
            return wechatCommentService.replyDelete(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 删除微信评论
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_comment_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_comment_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_comment_delete(String[] ids) {
        try {
            return wechatCommentService.delete(userContext(), ids);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
