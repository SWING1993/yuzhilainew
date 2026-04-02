package com.sharker.bean.book;

import java.util.List;

public class Province {
    private String name;
    private List<City> cityList;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<City> getCityList() {
        return cityList;
    }

    public void setCityList(List<City> cityList) {
        this.cityList = cityList;
    }

    public static class City {
        /**
         * name : 北京市
         * areaList : ["东城区","西城区","朝阳区","丰台区","石景山区","海淀区","门头沟区","房山区","通州区","顺义区","昌平区","大兴区","怀柔区","平谷区","密云区","延庆区","其他"]
         */

        private String name;
        private List<String> areaList;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<String> getAreaList() {
            return areaList;
        }

        public void setAreaList(List<String> areaList) {
            this.areaList = areaList;
        }
    }
}
