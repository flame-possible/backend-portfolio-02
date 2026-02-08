package com.pulse.housetrend.rtms.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RtmsAptTradeResponse {

    @JacksonXmlProperty(localName = "header")
    public Header header;

    @JacksonXmlProperty(localName = "body")
    public Body body;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Header {
        @JacksonXmlProperty(localName = "resultCode")
        public String resultCode;

        @JacksonXmlProperty(localName = "resultMsg")
        public String resultMsg;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Body {
        @JacksonXmlProperty(localName = "items")
        public Items items;

        @JacksonXmlProperty(localName = "totalCount")
        public Integer totalCount;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Items {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "item")
        public List<Item> item;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {

        @JacksonXmlProperty(localName = "dealAmount")
        public String dealAmount;

        // 나머지
        @JacksonXmlProperty(localName = "dealYear")
        public Integer year;
        @JacksonXmlProperty(localName = "dealMonth")
        public Integer month;
        @JacksonXmlProperty(localName = "dealDay")
        public Integer day;

        @JacksonXmlProperty(localName = "aptNm")
        public String aptName;

    }
}