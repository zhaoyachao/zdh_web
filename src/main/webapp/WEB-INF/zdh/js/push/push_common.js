function initWechatChannel(product_code,selectId) {

    var wechatChanenlSelect = selectId || 'wechat_channel'

    $.ajax({
        url: server_context + "/wechat_list_by_page",
        type: "post",
        async: false,
        data: {limit: 1000, offset: 0 , product_code: product_code},
        dataType: "json",
        success: function(data) {
            var $sel = $('#'+wechatChanenlSelect);
            $sel.empty().append('<option value="">请选择服务号</option>');
            if (data.code == '200' && data.result && data.result.rows) {
                for (var i = 0; i < data.result.rows.length; i++) {
                    var item = data.result.rows[i];
                    var channel = item.wechat_channel || '';
                    if (!channel) continue;
                    var displayText = item.wechat_name || item.wechat_alias || channel;
                    if (displayText !== channel) {
                        displayText += ' (' + channel + ')';
                    }
                    $sel.append('<option value="' + channel + '">' + displayText + '</option>');
                }
            }
            $sel.trigger('chosen:updated');
            $sel.chosen().on("change", function (evt, params) {
                wechat_channel_callback($sel.val());
            });
        },
        error: function() {

        }
    });
}

function wechat_channel_callback(){

}


function initWechatTag(wechat_channel, selectId) {
    var wechatTagSelect = selectId || 'tag_id'
    $.ajax({
        url: server_context + "/wechat_tag_list_by_page",
        type: "post",
        async: false,
        data: { wechat_channel: wechat_channel, limit: 10000, offset: 0 },
        dataType: "json",
        success: function(data) {
            var $sel = $('#'+wechatTagSelect);
            $sel.empty().append('<option value="">请选择标签</option>');
            if (data.code == '200' && data.result && data.result.rows) {
                for (var i = 0; i < data.result.rows.length; i++) {
                    var item = data.result.rows[i];
                    var channel = item.tid;
                    var displayText = item.tname ;
                    $sel.append('<option value="' + channel + '">' + displayText + '</option>');
                }
            }
            $sel.trigger('chosen:updated');
            $sel.chosen();
        },
        error: function() {

        }
    });
}

function initPushChannel(product_code, selectId) {
    var pushChannelSelect = selectId || 'channel_code'
    $.ajax({
        url: server_context + "/push_channel_list",
        type: "post",
        async: false,
        data: { product_code: product_code, limit: 10000, offset: 0 },
        dataType: "json",
        success: function(data) {
            var $sel = $('#'+pushChannelSelect);
            $sel.empty().append('<option value="">请选择标签</option>');
            if (data.code == '200' && data.result && data.result) {
                for (var i = 0; i < data.result.length; i++) {
                    var item = data.result[i];
                    var channel = item.channel_code;
                    var displayText = item.channel_name ;
                    $sel.append('<option value="' + channel + '">' + displayText + '</option>');
                }
            }
            $sel.trigger('chosen:updated');
            $sel.chosen().on("change", function (evt, params) {
                push_channel_callback();
            });
        },
        error: function() {

        }
    });
}

function push_channel_callback(){

}