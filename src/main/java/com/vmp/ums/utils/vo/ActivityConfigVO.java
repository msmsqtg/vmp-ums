package com.vmp.ums.utils.vo;

import lombok.Data;
import java.util.List;

@Data
public class ActivityConfigVO {

    private String id;
    private String title;

    // 活动起止时间
    private String start_time;
    private String end_time;

    // 首页背景图（JSON里是数组）
    private List<String> home_bg_pic;

    private String share_bg_url;

    // 分享设置
    private ShareBgSetting share_bg_setting;

    private Integer carrier_type;
    private CarrierSetting carrier_setting;

    // 登录相关开关
    private Integer login_switch;
    private Integer login_whitelist_switch;
    private Object login_setting; // 对应 JSON 中的 {}

    // 登录表单配置
    private List<FormField> login_form;

    // 数据收集相关
    private Integer data_switch;
    private List<DataFormField> data_form;

    // C端数据设置
    private Integer c_data_switch;
    private CDataSetting c_data_setting;
    private List<DataFormField> c_data_form;

    // 客服与白名单类型
    private Integer customer_switch;
    private CustomerSetting customer_setting;

    private Integer status;
    private Boolean if_visit;
    private Boolean if_login;
    private Boolean if_data;
    private Boolean if_share;
    private String user_name;
    private Integer activity_type;
    private Boolean generate_invite_poster;

    private Long current_time;
    private Integer activity_id;

    // --- 内部类定义 ---

    @Data
    public static class ShareBgSetting {
        private String share_bg_pic;
        private String share_btn_pic;
        private Integer share_style;
        private Integer share_id_type;
        private String wx_share_pic;
        private String wx_share_title;
        private String wx_share_desc;
    }

    @Data
    public static class CarrierSetting {
        private String wxmini_appid;
        private String wxmini_secret;
    }

    @Data
    public static class FormField {
        private String form_type;
        private String params_name;
        private String form_name;
        private Integer choose_switch;
        private Integer required_switch;
        private Integer only_switch;
        private Integer check_switch;
    }

    @Data
    public static class DataFormField {
        private String form_name;
        private String form_type;
        private String params_name;
        private Integer max_draw_num;
        private Integer choose_switch;
        private Integer is_max_draw_num;
        private Integer required_switch;
    }

    @Data
    public static class CDataSetting {
        private List<String> bg_pic;
        private String btn_pic;
        private String complete_btn_pic;
        private String complete_style_pic;
    }

    @Data
    public static class CustomerSetting {
        private String customer_top_pic;
        private String customer_icon_pic;
        private Integer wx_qr_code_switch;
        private String customer_top_color;
        private Integer customer_lucky_kind_switch;
        private Integer customer_xbox_whitelist_type;
        private Integer customer_xbox_whitelist_switch;
        private Integer customer_lucky_fictitious_switch;
    }
}
