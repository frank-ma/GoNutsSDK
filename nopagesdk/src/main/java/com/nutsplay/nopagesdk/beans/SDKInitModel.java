package com.nutsplay.nopagesdk.beans;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;


/**
 * 初始化成功返回之对象
 *
 */
//@lombok.Data
public class SDKInitModel implements Serializable {


    /**
     * code : 1
     * message : success
     * data : {"payment_channels":[{"channel":"xsolla","regions":["RU"],"exclusive":false,"enabled":true}],"ID":"67fd2b2395b52694179f8ffb","code":"FamilyGo_AND","name":"Family Go!  Lifetime Sim game","icon":"","debug_mark":0,"story_mark":0,"policy_txt":"                          ","third_pay_area":"US","bundle_id":"com.familygo.simgame"}
     */

    private int code;
    private String message;
    private DataBean data;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public static class DataBean implements Serializable {
        /**
         * payment_channels : [{"channel":"xsolla","regions":["RU"],"exclusive":false,"enabled":true}]
         * ID : 67fd2b2395b52694179f8ffb
         * code : FamilyGo_AND
         * name : Family Go!  Lifetime Sim game
         * icon :
         * debug_mark : 0
         * story_mark : 0
         * policy_txt :
         * third_pay_area : US
         * bundle_id : com.familygo.simgame
         */

        @SerializedName("ID")
        private String id="";
        private String code="";
        private String name="";
        private String icon="";
        private int debug_mark=0;
        private int story_mark=0;
        private String policy_txt="";
        private String third_pay_area="";
        private String bundle_id="";
        private List<PaymentChannelsBean> payment_channels;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getIcon() {
            return icon;
        }

        public void setIcon(String icon) {
            this.icon = icon;
        }

        public int getDebug_mark() {
            return debug_mark;
        }

        public void setDebug_mark(int debug_mark) {
            this.debug_mark = debug_mark;
        }

        public int getStory_mark() {
            return story_mark;
        }

        public void setStory_mark(int story_mark) {
            this.story_mark = story_mark;
        }

        public String getPolicy_txt() {
            return policy_txt;
        }

        public void setPolicy_txt(String policy_txt) {
            this.policy_txt = policy_txt;
        }

        public String getThird_pay_area() {
            return third_pay_area;
        }

        public void setThird_pay_area(String third_pay_area) {
            this.third_pay_area = third_pay_area;
        }

        public String getBundle_id() {
            return bundle_id;
        }

        public void setBundle_id(String bundle_id) {
            this.bundle_id = bundle_id;
        }

        public List<PaymentChannelsBean> getPayment_channels() {
            return payment_channels;
        }

        public void setPayment_channels(List<PaymentChannelsBean> payment_channels) {
            this.payment_channels = payment_channels;
        }

        //        @lombok.Data
        public static class PaymentChannelsBean implements Serializable {
            /**
             * channel : xsolla
             * regions : ["RU"]
             * exclusive : false
             * enabled : true
             */

            private String channel="";
            private boolean exclusive = false;
            private boolean enabled = false;
            private List<String> regions;

            public String getChannel() {
                return channel;
            }

            public void setChannel(String channel) {
                this.channel = channel;
            }

            public boolean isExclusive() {
                return exclusive;
            }

            public void setExclusive(boolean exclusive) {
                this.exclusive = exclusive;
            }

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

            public List<String> getRegions() {
                return regions;
            }

            public void setRegions(List<String> regions) {
                this.regions = regions;
            }
        }
    }
}
