package com.sharker.bean.user;

public class PushMessage {

        private String pushId;
        private String title;
        private String body;
        private String extParameters;
        private String pushTime;
        public void setPushId(String pushId) {
            this.pushId = pushId;
        }
        public String getPushId() {
            return pushId;
        }

        public void setTitle(String title) {
            this.title = title;
        }
        public String getTitle() {
            return title;
        }

        public void setBody(String body) {
            this.body = body;
        }
        public String getBody() {
            return body;
        }

        public void setExtParameters(String extParameters) {
            this.extParameters = extParameters;
        }
        public String getExtParameters() {
            return extParameters;
        }

        public void setPushTime(String pushTime) {
            this.pushTime = pushTime;
        }
        public String getPushTime() {
            return pushTime;
        }

    /**
     * Auto-generated: 2023-08-18 10:4:0
     *
     * @author json.cn (i@json.cn)
     * @website http://www.json.cn/java2pojo/
     */
    public class ExtParameters {

        private int redirectType;
        private String redirectId;
        public void setRedirectType(int redirectType) {
            this.redirectType = redirectType;
        }
        public int getRedirectType() {
            return redirectType;
        }

        public void setRedirectId(String redirectId) {
            this.redirectId = redirectId;
        }
        public String getRedirectId() {
            return redirectId;
        }

    }
}


