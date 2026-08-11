package com.zyc.zdh.api;

import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.util.CronTranslateUtil;
import com.zyc.zdh.util.LogUtil;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 描述: cron转换服务
 *
 * @author zyc-admin
 * @date 2018年2月5日
 */
@Controller("cronServiceApi")
@RequestMapping("api")
public class CronServiceApi {

    @RequestMapping("cron/translate")
    @ResponseBody
    public ReturnInfo cronTranslate(String cron_expr)  {
        try{
            return ReturnInfo.buildSuccess(CronTranslateUtil.translate(cron_expr));
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }
}
