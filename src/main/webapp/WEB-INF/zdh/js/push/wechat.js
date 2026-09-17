
(function(document, window, $) {

  // Example Bootstrap Table Events
  // ------------------------------
  (function() {
      var height=400;
      if($(document.body).height()*0.8>height){
          height=$(document.body).height()*0.8
      }
      $('#exampleTableEvents').attr("data-height",height);
      $('#add').click(function () {
          parent.layer.open({
              type: 2,
              title: '微信信息表配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['100%', '100%'],//[宽度,高度]
              //area: ['450px', '500px'],
              content: server_context+"/wechat_add_index?id=-1", //iframe的url
              end : function () {
                  $('#exampleTableEvents-table').bootstrapTable('destroy');
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/wechat_list_by_page?"+$("#wechat_form").serialize()+"&tm="+new Date(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              }
          });
      });

      $('#remove').click(function () {

        var rows = $("#exampleTableEvents").bootstrapTable('getSelections');// 获得要删除的数据
        if (rows.length == 0) {// rows 主要是为了判断是否选中，下面的else内容才是主要
            layer.msg("请先选择要删除的记录!");
            return;
        } else {
            layer.confirm('是否删除规则', {
                btn: ['确定','取消'] //按钮
            }, function(index){
                var ids = new Array();// 声明一个数组
                $(rows).each(function() {// 通过获得别选中的来进行遍历
                    ids.push(this.id);// cid为获得到的整条数据中的一列
                });
                console.log(ids);
                deleteMs(ids);
                layer.close(layer.index);
            }, function(){

            });
        }

    });

      function deleteMs(ids) {
          $.ajax({
              url : server_context+"/wechat_delete",
              data : "ids=" + ids,
              type : "post",
              dataType : "json",
              success : function(data) {
                  if(data.code != '200'){
                      console.error(data.msg);
                      parent.layer.msg("执行失败");
                      return ;
                  }
                  parent.layer.msg("执行成功");
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/wechat_list_by_page?"+$("#wechat_form").serialize(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              },
              error: function (data) {
                  console.info("error: " + data.responseText);
              }

          });
      }

      window.operateEvents = {
          'click #edit': function (e, value, row, index) {
              $("#id").val(row.id);
              top.layer.open({
                  type: 2,
                  title: '微信信息表配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  //area: ['450px', '500px'],
                  content: server_context+"/wechat_add_index?id="+row.id, //iframe的url
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/wechat_list_by_page?"+$("#wechat_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });

          },
          'click #refresh': function (e, value, row, index) {
              layer.confirm('是否同步粉丝', {
                  btn: ['确定','取消'] //按钮
              }, function(index){
                  $.ajax({
                      url : server_context+"/wechat_refresh",
                      data : {"id": row.id},
                      type : "post",
                      dataType : "json",
                      success : function(data) {
                          if(data.code != '200'){
                              console.error(data.msg);
                              parent.layer.msg("执行失败");
                              return ;
                          }
                          parent.layer.msg("执行成功");
                          $('#exampleTableEvents').bootstrapTable('refresh', {
                              url: server_context+"/wechat_list_by_page?"+$("#wechat_form").serialize(),
                              contentType: "application/json;charset=utf-8",
                              dataType: "json"
                          });
                      },
                      error: function (data) {
                          console.info("error: " + data.responseText);
                      }

                  });
                  layer.close(layer.index)
              }, function(){

              });
          },
          'click #del': function (e, value, row, index) {
              layer.confirm('是否删除任务', {
                  btn: ['确定','取消'] //按钮
              }, function(index){
                  var ids = new Array();// 声明一个数组
                  ids.push(row.id);
                  deleteMs(ids);
                  layer.close(layer.index)
              }, function(){

              });
          },
          'click #auth_url': function (e, value, row, index) {
              var loadIndex = parent.layer.load(1, {shade: [0.3, '#000']});

              $.ajax({
                  url : server_context+"/wechat_gen_auth_url",
                  data : {"id": row.id},
                  type : "post",
                  dataType : "json",
                  timeout: 15000,
                  success : function(data) {
                      if(data.code != '200'){
                          console.error(data.msg);
                          parent.layer.close(loadIndex);
                          parent.layer.msg("生成授权链接失败");
                          return ;
                      }

                      var authUrl = data.result;

                      if(!authUrl || authUrl === ''){
                          parent.layer.close(loadIndex);
                          parent.layer.msg("未获取到有效的授权链接");
                          return;
                      }

                      parent.layer.close(loadIndex);

                      var targetUrl = server_context + '/wechat_auth_index?auth_url=' + encodeURIComponent(authUrl);
                      window.open(targetUrl, '_blank');

                  },
                  error: function (data) {
                      console.info("error: " + data.responseText);
                      parent.layer.close(loadIndex);
                      parent.layer.msg("请求失败，请重试");
                  },
                  complete: function() {
                      parent.layer.close(loadIndex);
                  }
              });
          },
          'click #callback_url': function (e, value, row, index) {
              var loadIndex = parent.layer.load(1, {shade: [0.3, '#000']});

              $.ajax({
                  url : server_context+"/wechat_gen_callback_url",
                  data : {"id": row.id},
                  type : "post",
                  dataType : "json",
                  timeout: 15000,
                  success : function(data) {
                      parent.layer.close(loadIndex);
                      if(data.code != '200'){
                          console.error(data.msg);
                          parent.layer.msg("生成回调链接失败: " + (data.msg || '未知错误'));
                          return ;
                      }

                      var callbackUrl = data.result;

                      parent.layer.open({
                          type: 1,
                          title: '服务号回调链接',
                          area: ['520px', '280px'],
                          shadeClose: true,
                          content: '<div style="padding: 20px;">' +
                              '<p style="margin-bottom: 10px; word-break: break-all; background: #f5f5f5; padding: 10px; border-radius: 4px;" id="callback_url_text">' + callbackUrl + '</p>' +
                              '<button type="button" id="copy_callback_btn" style="width: 100%; margin-bottom: 15px;" class="btn btn-primary">复制链接</button>' +
                              '<div style="font-size: 12px; color: #666; line-height: 1.8; border-top: 1px solid #eee; padding-top: 10px;">' +
                              '<p><b>配置指引：</b></p>' +
                              '<p>1. 登录 <a href="https://mp.weixin.qq.com/" target="_blank" style="color: #1E9FFF;">微信公众平台</a></p>' +
                              '<p>2. 进入服务号 → 设置与开发 → 开发接口管理(此处根据微信说明配置)</p>' +
                              '<p>3. 在「服务器配置」中将上方链接填入「服务器地址(URL)」</p>' +
                              '<p>4. 在「服务器配置」Token 填「123456」</p>' +
                              '<p>5. 在「EncodingAESKey」选择随机生成</p>' +
                              '<p>6. 在「消息加密方式」选择明文模式</p>' +
                              '</div>' +
                              '</div>',
                          success: function(layero, index){
                              $('#copy_callback_btn', layero).on('click', function(){
                                  var input = document.createElement('input');
                                  input.value = callbackUrl;
                                  document.body.appendChild(input);
                                  input.select();
                                  document.execCommand('copy');
                                  document.body.removeChild(input);
                                  parent.layer.msg('复制成功');
                              });
                          }
                      });
                  },
                  error: function (data) {
                      console.info("error: " + data.responseText);
                      parent.layer.close(loadIndex);
                      parent.layer.msg("请求失败，请重试");
                  },
                  complete: function() {
                      parent.layer.close(loadIndex);
                  }
              });
          },

      };

      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-primary btn-xs "+ get_edit_class(row);
          var copy_class = "btn btn-info btn-xs "+ get_edit_class(row);
          var del_class = "btn btn-danger btn-xs "+ get_del_class(row);
          var auth_class = "btn btn-outline btn-sm" + get_edit_class(row);
          var callback_class = "btn btn-outline btn-sm" + get_edit_class(row);
          return [
              ' <div class="btn-group" id="exampleTableEventsToolbar" role="group">' +
              ' <button id="edit" name="edit" type="button" class="'+edit_class+'" title="更新"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑\n' +
              '                                    </button>',
              ' <button id="refresh" name="refresh" type="button" class="'+copy_class+'" title="刷新粉丝"><i class="glyphicon glyphicon-refresh" aria-hidden="true"></i>\n' +
              '                                    </button>',
              ' <button id="auth_url" name="auth_url" type="button" class="'+auth_class+'" title="生成授权链接"><i class="glyphicon glyphicon-link" aria-hidden="true"></i>\n' +
              '                                    </button>',
              ' <button id="callback_url" name="callback_url" type="button" class="'+callback_class+'" title="生成回调链接"><i class="glyphicon glyphicon-share-alt" aria-hidden="true"></i>\n' +
              '                                    </button>',
              ' <button id="del" name="del" type="button" class="'+del_class+'" title="删除">\n' +
              '                                        <i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除\n' +
              '                                    </button>'
               +
              '</div>'

          ].join('');

      }

      //表格超出宽度鼠标悬停显示td内容
      function paramsMatter(value, row, index) {
          var span = document.createElement("span");
          span.setAttribute("title", value);
          span.innerHTML = value;
          return span.outerHTML;
      }
      //td宽度以及内容超过宽度隐藏
      function formatTableUnit(value, row, index) {
          return {
              css: {
                  "white-space": "nowrap",
                  "text-overflow": "ellipsis",
                  "overflow": "hidden",
                  "max-width": "40px"
              }
          }
      }

      function getMyDate(str){
          var oDate = new Date(str),
              oYear = oDate.getFullYear(),
              oMonth = oDate.getMonth()+1,
              oDay = oDate.getDate(),
              oHour = oDate.getHours(),
              oMin = oDate.getMinutes(),
              oSen = oDate.getSeconds(),
              oTime = oYear +'-'+ getzf(oMonth) +'-'+ getzf(oDay) +" "+getzf(oHour)+":"+getzf(oMin)+":"+getzf(oSen);//最后拼接时间
          return oTime;
      };
      //补0操作
      function getzf(num){
          if(parseInt(num) < 10){
              num = '0'+num;
          }
          return num;
      }


      $('#exampleTableEvents').bootstrapTable('destroy').bootstrapTable({
      method: "POST",
      dataType: 'json',
      url: server_context+"/wechat_list_by_page?"+$("#wechat_form").serialize(),
          search: true,
          pagination: true,
          showRefresh: true,
          showToggle: true,
          showColumns: true,
          sidePagination: "server",           //分页方式：client客户端分页，server服务端分页（*）
          pageNumber: 1,                       //初始化加载第一页，默认第一页
          pageSize: 10,                       //每页的记录行数（*）
          iconSize: 'outline',
          toolbar: '#exampleTableEventsToolbar',
          icons: {
              refresh: 'glyphicon-repeat',
              toggle: 'glyphicon-list-alt',
              columns: 'glyphicon-list'
          },
          queryParams: function (params) {
              // 此处使用了LayUi组件 是为加载层
              loadIndex = layer.load(1);
              let resRepor = {
                  //服务端分页所需要的参数
                  limit: params.limit,
                  offset: params.offset
              };
              return resRepor;
          },
          // 请求完成回调 可处理请求到的数据
          responseHandler: res => {
              // 关闭加载层
              layer.close(loadIndex);
              layer.msg(res.msg);
              return {
                  "total":res.result.total,
                  "rows": res.result.rows
              }
          },
        columns: [
            {
                checkbox: true,
                field:'state',
                sortable:false
            },
          {
              field: 'id',
              title: 'ID',
              sortable:false
          },
          {
              field: 'wechat_channel',
              title: '服务号',
              sortable:false
          },
          {
              field: 'wechat_id',
              title: '服务号ID',
              sortable:false
          },
          {
              field: 'owner',
              title: '拥有者',
              sortable:false
          },
            {
                field: 'product_code',
                title: '产品code',
                sortable:false
            },
          {
            field: 'create_time',
            title: '任 务 创 建 时 间',
            sortable:true,
            formatter: function (value, row, index) {
                return getMyDate(value);
            }
        },{
            field: 'operate',
            title: '常用操作按钮事件',
            events: operateEvents,//给按钮注册事件
            width:200,
            formatter: operateFormatter //表格中增加按钮
        }]
    });

  })();
})(document, window, jQuery);
