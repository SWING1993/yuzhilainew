package com.sharker.bean.other;

import java.util.List;

public class KD {
    private String status;
    private String msg;
    private Trace result;

    public String getStatus() {
        return status;
    }

    public String getMsg() {
        return msg;
    }

    public Trace getResult() {
        return result;
    }

    public static class Trace {
        private List<KDItem> list;

        public List<KDItem> getList() {
            return list;
        }

        public void setList(List<KDItem> list) {
            this.list = list;
        }
    }

    public static class KDItem {
        private String time;
        private String status;

        public String getTime() {
            return time;
        }

        public void setTime(String time) {
            this.time = time;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
